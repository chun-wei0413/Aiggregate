# ezapp-starter API 參考指南 - Aggregate 實作專用

本指南專注於 Aggregate 實作時需要的 ezapp-starter 框架功能。

## Maven 依賴配置

ezapp-starter 是整合框架，包含了所有 Aggregate 實作所需的類別。

```xml
<dependency>
    <groupId>tw.teddysoft.ezapp</groupId>
    <artifactId>ezapp-starter</artifactId>
    <version>2.0.0</version>
</dependency>
```

**重要提醒：**
- ✅ ezapp-starter 已經包含所有必要的類別
- ❌ 不需要再單獨引入 ezddd-core、ezcqrs、ucontract 等依賴

---

## 核心類別與用途

### 1. Aggregate Root

#### State-based Aggregate

```java
import tw.teddysoft.ezddd.entity.AggregateRoot;

public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    private PlanId planId;
    private String name;
    // ... 其他欄位

    public Plan(PlanId planId, String name, ...) {
        super();

        // 前置條件檢查
        requireNotNull("Plan id", planId);

        // 直接設定狀態
        this.planId = planId;
        this.name = name;

        // 發布領域事件
        apply(new PlanEvents.PlanCreated(...));

        // 後置條件檢查
        ensure("Plan id is set", () -> getId().equals(planId));
    }

    @Override
    public PlanId getId() {
        return planId;
    }

    @Override
    public String getCategory() {
        return "Plan";
    }
}
```

**特點：**
- 直接修改內部狀態
- 修改後發出事件
- 適合不需要 Event Sourcing 的場景

#### Event Sourcing Aggregate

```java
import tw.teddysoft.ezddd.entity.EsAggregateRoot;

public class Plan extends EsAggregateRoot<PlanId, PlanEvents> {
    private PlanId planId;
    private String name;
    // ... 其他欄位

    // Event Sourcing 重建用建構子
    public Plan(List<PlanEvents> domainEvents) {
        super(domainEvents);
    }

    // 業務邏輯建構子
    public Plan(PlanId planId, String name, String userId) {
        super();

        requireNotNull("Plan id", planId);

        // 發出事件（不直接修改狀態）
        apply(new PlanEvents.PlanCreated(
                planId,
                name,
                userId,
                new HashMap<>(),
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure("Plan id is set", () -> getId().equals(planId));
    }

    @Override
    protected void when(PlanEvents event) {
        switch (event) {
            case PlanEvents.PlanCreated e -> {
                this.planId = e.planId();
                this.name = e.name();
                this.userId = e.userId();
            }
            case PlanEvents.PlanRenamed e -> {
                this.name = e.newName();
            }
            // ... 其他事件處理
        }
    }

    @Override
    public PlanId getId() {
        return planId;
    }

    @Override
    public String getCategory() {
        return "Plan";
    }
}
```

**特點：**
- 不直接修改狀態，透過 `apply()` 發出事件
- 實作 `when()` 方法處理事件並修改狀態
- 支援從事件重建聚合狀態
- 適合需要 Event Sourcing 的場景

---

### 2. Value Object

```java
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

    public static PlanId create() {
        return new PlanId(UUID.randomUUID().toString());
    }

    public static PlanId valueOf(String value) {
        return new PlanId(value);
    }

    // 🔴 重要：必須覆寫 toString() 返回純值
    @Override
    public String toString() {
        return value;
    }
}
```

**重點：**
- 使用 `record` 並 `implements ValueObject`
- 使用 `Objects.requireNonNull()` 驗證（不用 Contract）
- 必須覆寫 `toString()` 返回純值

---

### 3. Entity

```java
import tw.teddysoft.ezddd.entity.Entity;
import java.util.Objects;

public class Task implements Entity<TaskId> {
    private final TaskId id;
    private String name;
    private boolean isDone;

    public Task(TaskId id, String name) {
        this.id = Objects.requireNonNull(id, "Task id cannot be null");
        this.name = Objects.requireNonNull(name, "Task name cannot be null");
        this.isDone = false;
    }

    @Override
    public TaskId getId() {
        return id;
    }

    public void markAsDone() {
        if (isDone) {
            throw new IllegalStateException("Task is already done");
        }
        this.isDone = true;
    }

    public boolean isDone() {
        return isDone;
    }
}
```

**重點：**
- `implements Entity<ID>`，泛型參數為識別碼類型
- 使用 `Objects.requireNonNull()` 驗證（不用 Contract）
- 用於 Aggregate 內部的實體（如 Project, Task）

---

### 4. Domain Events

```java
import tw.teddysoft.ezddd.entity.InternalDomainEvent;
import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public sealed interface PlanEvents extends InternalDomainEvent permits
        PlanEvents.PlanCreated,
        PlanEvents.PlanRenamed,
        PlanEvents.PlanDeleted {

    PlanId planId();

    @Override
    default String source() {
        return planId().value();
    }

    // 🔴 建構事件必須額外實作 ConstructionEvent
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

    record PlanRenamed(
            PlanId planId,
            String newName,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {

        public PlanRenamed {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(newName);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    // 🔴 解構事件必須額外實作 DestructionEvent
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

    // Event Sourcing: 事件類型映射
    class TypeMapper {
        private static final String MAPPING_TYPE_PREFIX = "PlanEvents$";
        public static final String PLAN_CREATED = MAPPING_TYPE_PREFIX + "PlanCreated";
        public static final String PLAN_RENAMED = MAPPING_TYPE_PREFIX + "PlanRenamed";
        public static final String PLAN_DELETED = MAPPING_TYPE_PREFIX + "PlanDeleted";

        private static final DomainEventTypeMapper mapper;

        static {
            mapper = DomainEventTypeMapper.create();
            mapper.put(PLAN_CREATED, PlanEvents.PlanCreated.class);
            mapper.put(PLAN_RENAMED, PlanEvents.PlanRenamed.class);
            mapper.put(PLAN_DELETED, PlanEvents.PlanDeleted.class);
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

**重點：**
- 使用 `sealed interface` 定義所有事件
- 建構事件（如 PlanCreated）必須額外實作 `ConstructionEvent`
- 解構事件（如 PlanDeleted）必須額外實作 `DestructionEvent`
- 使用 `Objects.requireNonNull()` 驗證（不用 Contract）
- 每個事件都必須實作 `metadata()` 方法
- Event Sourcing 需要 `TypeMapper` 進行事件類型映射

---

## Design by Contract (uContract)

### 基本使用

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

    public void rename(String newName) {
        requireNotNull("New name", newName);
        require("Name not empty", () -> !newName.trim().isEmpty());

        // 提前退出檢查（避免產生不必要的事件）
        if (reject("Name unchanged", () -> name.equals(newName))) {
            return;
        }

        apply(new PlanEvents.PlanRenamed(...));

        ensure("Name changed", () -> getName().equals(newName));
    }
}
```

### 主要方法

- `requireNotNull(String name, Object obj)` - 前置條件：檢查非空
- `require(String message, Supplier<Boolean> condition)` - 前置條件：檢查條件
- `ensureNotNull(String name, Object obj)` - 後置條件：檢查非空
- `ensure(String message, Supplier<Boolean> condition)` - 後置條件：檢查條件
- `invariantNotNull(String name, Object obj)` - 不變式：檢查非空
- `invariant(String message, Supplier<Boolean> condition)` - 不變式：檢查條件
- `reject(String message, Supplier<Boolean> condition)` - 提前退出（v1.x）
- `ignore(String message, Supplier<Boolean> condition)` - 提前退出（v2.0.0+）

### 使用規則

- ✅ **AggregateRoot 及子類別**：使用 `Contract.requireNotNull()` 等方法
- ✅ **ValueObject (record)**：使用 `Objects.requireNonNull()`
- ✅ **Entity**：使用 `Objects.requireNonNull()`
- ✅ **Domain Events (record)**：使用 `Objects.requireNonNull()`

---

## 常見模式

### Invariant 實作

```java
@Override
public void ensureInvariant() {
    invariant("Category is 'Plan'", () -> getCategory().equals("Plan"));
    invariantNotNull("Plan Id", planId);
    if (!isDeleted) {
        invariantNotNull("Plan name", name);
        invariantNotNull("User Id", userId);
    }
}
```

### DateProvider 使用

```java
// 專案自訂的 DateProvider（不是框架提供）
import tw.teddysoft.example.common.DateProvider;

apply(new PlanEvents.PlanCreated(
        planId,
        name,
        userId,
        new HashMap<>(),
        UUID.randomUUID(),
        DateProvider.now()  // 使用 DateProvider.now() 而非 Instant.now()
));
```

**注意：** `DateProvider` 是專案自訂的工具類別，不是 ezapp-starter 提供的。

---

## 版本變更提醒

### v2.0.0 重要變更
- ⚠️ uContract 的 `reject()` 改名為 `ignore()`
- ✅ 如果使用 v1.x，繼續使用 `reject()`
- ✅ 如果使用 v2.0.0+，使用 `ignore()`

---
