# EZDDD Framework Import Mapping Guide - Aggregate 實作專用

本指南提供 Aggregate 實作時的正確 import 路徑對照和常見錯誤修正。

## 重要提醒

### 不存在的 Package 路徑
**絕對沒有 `tw.teddysoft.ezddd.core.*` 這樣的套件路徑！**

ezddd 的核心類別都在 `tw.teddysoft.ezddd.entity.*` 底下。

---

## Entity Layer Imports

### AggregateRoot

```java
// ✅ 正確：State-based Aggregate
import tw.teddysoft.ezddd.entity.AggregateRoot;

// ✅ 正確：Event Sourcing Aggregate
import tw.teddysoft.ezddd.entity.EsAggregateRoot;
```

**常見錯誤：**
- ❌ `import tw.teddysoft.ezddd.domain.aggregate.AggregateRoot;`
- ❌ `import tw.teddysoft.ezddd.core.entity.AggregateRoot;`
- ❌ `import tw.teddysoft.ezddd.domain.model.AggregateRoot;`

---

### ValueObject

```java
// ✅ 正確
import tw.teddysoft.ezddd.entity.ValueObject;
```

**用途：** ValueObject 是不可變的值物件，必須實作 `ValueObject` 介面。

**常見錯誤：**
- ❌ `import tw.teddysoft.ezddd.domain.ValueObject;`
- ❌ `import tw.teddysoft.ezddd.core.entity.ValueObject;`

**實作範例：**
```java
import tw.teddysoft.ezddd.entity.ValueObject;
import java.util.Objects;

public record PlanId(String value) implements ValueObject {
    public PlanId {
        Objects.requireNonNull(value, "PlanId value cannot be null");
    }

    @Override
    public String toString() {
        return value;
    }
}
```

---

### Entity

```java
// ✅ 正確
import tw.teddysoft.ezddd.entity.Entity;
```

**用途：** Entity 是具有身份識別的領域物件，用於 Aggregate 內部的實體（如 Task, Project）。

**常見錯誤：**
- ❌ `import tw.teddysoft.ezddd.domain.Entity;`
- ❌ `import tw.teddysoft.ezddd.core.entity.Entity;`

---

### Domain Events

```java
// ✅ 正確：InternalDomainEvent
import tw.teddysoft.ezddd.entity.InternalDomainEvent;

// ✅ 正確：ConstructionEvent 和 DestructionEvent 是 InternalDomainEvent 的內部介面
// 使用時不需要額外 import，直接用 InternalDomainEvent.ConstructionEvent
```

**常見錯誤：**
- ❌ `import tw.teddysoft.ezddd.domain.event.DomainEvent;`
- ❌ `import tw.teddysoft.ezddd.core.entity.DomainEvent;`
- ❌ `import tw.teddysoft.ezddd.domain.event.ConstructionEvent;`

**實作範例：**
```java
import tw.teddysoft.ezddd.entity.InternalDomainEvent;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public sealed interface PlanEvents extends InternalDomainEvent {

    PlanId planId();

    @Override
    default String source() {
        return planId().value();
    }

    // ConstructionEvent 不需要 import，直接使用
    record PlanCreated(
            PlanId planId,
            String name,
            String userId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents, InternalDomainEvent.ConstructionEvent {
        public PlanCreated {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(name);
            Objects.requireNonNull(userId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    // DestructionEvent 不需要 import，直接使用
    record PlanDeleted(
            PlanId planId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents, InternalDomainEvent.DestructionEvent {
        public PlanDeleted {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }
}
```

---

### Domain Event Type Mapper

```java
// ✅ 正確
import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;
```

**用途：** 用於 Event Sourcing 的事件類型映射。

**常見錯誤：**
- ❌ `import tw.teddysoft.ezddd.utils.TypeMapper;`
- ❌ `import tw.teddysoft.ezddd.domain.DomainEventTypeMapper;`

**實作範例：**
```java
import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;

public sealed interface PlanEvents extends InternalDomainEvent {

    class TypeMapper {
        private static final String MAPPING_TYPE_PREFIX = "PlanEvents$";
        public static final String PLAN_CREATED = MAPPING_TYPE_PREFIX + "PlanCreated";

        private static final DomainEventTypeMapper mapper;

        static {
            mapper = DomainEventTypeMapper.create();
            mapper.put(PLAN_CREATED, PlanEvents.PlanCreated.class);
        }

        public static DomainEventTypeMapper getInstance() {
            return mapper;
        }
    }

    static DomainEventTypeMapper mapper() {
        return TypeMapper.getInstance();
    }
}
```

---

## Design by Contract Imports

### Contract

```java
// ✅ 正確：使用 static import
import static tw.teddysoft.ucontract.Contract.*;

// ✅ 正確：例外類別（需要時才引入）
import tw.teddysoft.ucontract.PreconditionViolationException;
import tw.teddysoft.ucontract.PostconditionViolationException;
```

**使用範例：**
```java
import static tw.teddysoft.ucontract.Contract.*;

public class Plan extends EsAggregateRoot<PlanId, PlanEvents> {

    public Plan(PlanId planId, String name, String userId) {
        super();

        // 前置條件
        requireNotNull("Plan id", planId);
        requireNotNull("Plan name", name);
        require("Name not empty", () -> !name.trim().isEmpty());

        // 業務邏輯
        apply(new PlanEvents.PlanCreated(...));

        // 後置條件
        ensure("Plan id is set", () -> getId().equals(planId));
        ensure("Plan name is set", () -> getName().equals(name));
    }
}
```

---

## 使用規則摘要

### 依賴配置
ezapp-starter 已包含所有必要的類別：

```xml
<dependency>
    <groupId>tw.teddysoft.ezapp</groupId>
    <artifactId>ezapp-starter</artifactId>
    <version>2.0.0</version>
</dependency>
```

### Import 路徑規則
- ✅ 所有 Entity Layer 類別使用 `tw.teddysoft.ezddd.entity.*`
- ✅ uContract 使用 `tw.teddysoft.ucontract.*`
- ❌ 絕對沒有 `tw.teddysoft.ezddd.core.*` 或 `tw.teddysoft.ezddd.domain.*`

### Contract 使用規則
- ✅ **AggregateRoot 及子類別**：使用 `Contract.requireNotNull()` 等方法
- ✅ **ValueObject (record)**：使用 `Objects.requireNonNull()`
- ✅ **Entity**：使用 `Objects.requireNonNull()`
- ✅ **Domain Events (record)**：使用 `Objects.requireNonNull()`

---

## 快速檢查表

建立 Aggregate 時需要的 imports：

```java
// Aggregate Root
import tw.teddysoft.ezddd.entity.AggregateRoot;        // State-based
import tw.teddysoft.ezddd.entity.EsAggregateRoot;      // Event Sourcing

// Domain Events
import tw.teddysoft.ezddd.entity.InternalDomainEvent;
import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;

// Value Objects
import tw.teddysoft.ezddd.entity.ValueObject;

// Entities (如果需要)
import tw.teddysoft.ezddd.entity.Entity;

// Contract
import static tw.teddysoft.ucontract.Contract.*;

// Java 標準
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
```
