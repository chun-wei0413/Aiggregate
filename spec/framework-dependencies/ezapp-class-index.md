# ezapp-starter 類別索引 - Aggregate 實作專用

這是 Aggregate 實作時需要的核心類別索引，用於快速查找和確認 import 路徑。

## Domain Layer 核心類別

### Aggregate Root

```java
// State-based Aggregate (直接修改狀態後發出事件)
import tw.teddysoft.ezddd.entity.AggregateRoot;

// Event Sourcing Aggregate (從事件重建狀態)
import tw.teddysoft.ezddd.entity.EsAggregateRoot;
```

**使用說明：**
- `AggregateRoot<ID, Events>` - 不使用 Event Sourcing 的聚合根，泛型參數為 ID 類型和 Events 類型
- `EsAggregateRoot<ID, Events>` - 使用 Event Sourcing 的聚合根，需實作 `when(Events event)` 方法

### Value Object 與 Entity

```java
// Value Object - 不可變的值物件
import tw.teddysoft.ezddd.entity.ValueObject;

// Entity - 聚合內的實體
import tw.teddysoft.ezddd.entity.Entity;
```

**使用說明：**
- `ValueObject` - 用於識別碼（如 PlanId, TaskId）和值物件（如 ProjectName, Money）
- `Entity<ID>` - 用於聚合內的實體（如 Project, Task）

### Domain Events

```java
// 內部領域事件基礎介面
import tw.teddysoft.ezddd.entity.InternalDomainEvent;

// 建構事件標記介面（聚合創建事件需實作）
import tw.teddysoft.ezddd.entity.InternalDomainEvent.ConstructionEvent;

// 解構事件標記介面（聚合刪除事件需實作）
import tw.teddysoft.ezddd.entity.InternalDomainEvent.DestructionEvent;

// 事件類型映射器
import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;
```

**使用說明：**
- `InternalDomainEvent` - 所有領域事件的基礎介面，使用 `sealed interface` 定義
- `ConstructionEvent` - 聚合創建事件（如 UserRegistered）必須額外實作此介面
- `DestructionEvent` - 聚合刪除事件（如 UserDeleted）必須額外實作此介面
- `DomainEventTypeMapper` - 用於 Event Sourcing 的事件類型映射

---

## Design by Contract (uContract)

```java
// Contract 靜態方法（建議使用 static import）
import static tw.teddysoft.ucontract.Contract.*;

// 例外類別（需要時才引入）
import tw.teddysoft.ucontract.PreconditionViolationException;
import tw.teddysoft.ucontract.PostconditionViolationException;
```

**主要方法：**
- `requireNotNull(String name, Object obj)` - 前置條件：檢查非空
- `require(String message, Supplier<Boolean> condition)` - 前置條件：檢查條件
- `ensureNotNull(String name, Object obj)` - 後置條件：檢查非空
- `ensure(String message, Supplier<Boolean> condition)` - 後置條件：檢查條件
- `invariantNotNull(String name, Object obj)` - 不變式：檢查非空
- `invariant(String message, Supplier<Boolean> condition)` - 不變式：檢查條件
- `reject(String message, Supplier<Boolean> condition)` - 提前退出檢查（v1.x 使用）
- `ignore(String message, Supplier<Boolean> condition)` - 提前退出檢查（v2.0.0+ 使用）

**使用規則：**
- ✅ **AggregateRoot 及子類別**：使用 `Contract.requireNotNull()` 等方法
- ✅ **ValueObject (record)**：使用 `Objects.requireNonNull()`
- ✅ **Entity**：使用 `Objects.requireNonNull()`
- ✅ **Domain Events (record)**：使用 `Objects.requireNonNull()`

---

## 完整 Import 範例

### State-based Aggregate 範例

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.example.common.DateProvider;  // 專案自訂
import tw.teddysoft.ezddd.entity.AggregateRoot;

import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

import static java.lang.String.format;
import static tw.teddysoft.ucontract.Contract.*;

public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    // Aggregate implementation
}
```

### Event Sourcing Aggregate 範例

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.example.common.DateProvider;  // 專案自訂
import tw.teddysoft.ezddd.entity.EsAggregateRoot;

import java.util.List;
import java.util.UUID;

import static tw.teddysoft.ucontract.Contract.*;

public class Plan extends EsAggregateRoot<PlanId, PlanEvents> {
    // Event Sourcing implementation
}
```

### Value Object 範例

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.ezddd.entity.ValueObject;

import java.util.Objects;
import java.util.UUID;

public record PlanId(String value) implements ValueObject {
    public PlanId {
        Objects.requireNonNull(value, "PlanId value cannot be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("PlanId value cannot be empty");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
```

### Domain Events 範例

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.ezddd.entity.InternalDomainEvent;
import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public sealed interface PlanEvents extends InternalDomainEvent permits
        PlanEvents.PlanCreated,
        PlanEvents.PlanDeleted {

    PlanId planId();

    @Override
    default String source() {
        return planId().value();
    }

    record PlanCreated(
            PlanId planId,
            String name,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents, ConstructionEvent {
        public PlanCreated {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(name);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record PlanDeleted(
            PlanId planId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents, DestructionEvent {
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

## 重要注意事項

### Maven 依賴配置

所有這些類別都包含在 ezapp-starter 中：

```xml
<dependency>
    <groupId>tw.teddysoft.ezapp</groupId>
    <artifactId>ezapp-starter</artifactId>
    <version>2.0.0</version>
</dependency>
```

- ✅ ezapp-starter 已包含所有 Aggregate 實作所需的類別
- ❌ 不需要單獨引入 ezddd-core、ezcqrs、ucontract 等依賴

### 常見錯誤路徑

- ❌ `tw.teddysoft.ezddd.domain.model.*` → ✅ `tw.teddysoft.ezddd.entity.*`
- ❌ `tw.teddysoft.ezddd.core.entity.*` → ✅ `tw.teddysoft.ezddd.entity.*`
- ❌ `EventSourcingAggregate` → ✅ `EsAggregateRoot`
- ❌ `tw.teddysoft.ezddd.domain.event.*` → ✅ `tw.teddysoft.ezddd.entity.InternalDomainEvent`
