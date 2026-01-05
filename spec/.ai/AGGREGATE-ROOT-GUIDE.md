# AggregateRoot 繼承與使用指南

本文件說明繼承 ezddd 框架的 `AggregateRoot` 或 `EsAggregateRoot` 時需要注意的關鍵事項。

## 目錄
1. [核心概念](#核心概念)
2. [使用 apply() 發布事件](#使用-apply-發布事件)
3. [State-based vs Event Sourcing 架構](#state-based-vs-event-sourcing-架構)
4. [關鍵注意事項](#關鍵注意事項)
5. [完整範例](#完整範例)

---

## 核心概念

### 為什麼要使用 apply() 而非 addDomainEvent()?

**關鍵差異**：
- `apply(event)`: 具有 **null 檢查**，如果傳入的 event 為 null，會拋出異常
- `addDomainEvent(event)`: **沒有 null 檢查**，可能導致 NullPointerException

**最佳實踐**：
```java
// ✅ 正確：使用 apply()
apply(new PlanEvents.PlanCreated(
    planId,
    name,
    userId,
    new HashMap<>(),  // metadata
    UUID.randomUUID(),
    DateProvider.now()
));

// ❌ 錯誤：使用 addDomainEvent()（缺乏 null 檢查）
addDomainEvent(new PlanEvents.PlanCreated(...));
```

---

## 使用 apply() 發布事件

### 1. State-based Aggregate（繼承 AggregateRoot）

當繼承 `AggregateRoot<ID>` 時，使用以下模式：

```java
public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    private PlanId planId;
    private String name;

    public void rename(String newName) {
        requireNotNull("New name", newName);

        // 1. 先修改狀態
        this.name = newName;

        // 2. 使用 apply() 發布事件
        apply(new PlanEvents.PlanRenamed(
            planId,
            newName,
            new HashMap<>(),
            UUID.randomUUID(),
            DateProvider.now()
        ));

        // 3. 後置條件檢查
        ensure("Name is updated", () -> getName().equals(newName));
    }
}
```

**執行順序**：
1. **修改狀態** - 直接更新 aggregate 的欄位
2. **apply() 發布事件** - 記錄發生的事實
3. **ensure 檢查** - 驗證狀態正確性

---

### 2. Event Sourcing Aggregate（繼承 EsAggregateRoot）

當繼承 `EsAggregateRoot<ID, Event>` 時，使用以下模式：

```java
public class Plan extends EsAggregateRoot<PlanId, PlanEvents> {
    private PlanId planId;
    private String name;

    // 必須提供 Event Sourcing 重建構造函數
    public Plan(List<PlanEvents> domainEvents) {
        super(domainEvents);
    }

    public void rename(String newName) {
        requireNotNull("New name", newName);

        // 1. 使用 apply() 發布事件
        apply(new PlanEvents.PlanRenamed(
            planId,
            newName,
            new HashMap<>(),
            UUID.randomUUID(),
            DateProvider.now()
        ));

        // 2. 後置條件檢查
        ensure("Name is updated", () -> getName().equals(newName));
    }

    // 3. 在 when() 中修改狀態
    @Override
    protected void when(PlanEvents event) {
        switch (event) {
            case PlanEvents.PlanRenamed e -> {
                this.name = e.newName();
            }
            // 其他事件處理...
        }
    }
}
```

**執行順序**：
1. **apply() 發布事件** - 先記錄事件
2. **框架自動呼叫 when()** - 根據事件修改狀態
3. **ensure 檢查** - 驗證狀態正確性

---

## State-based vs Event Sourcing 架構

| 特性 | State-based (AggregateRoot) | Event Sourcing (EsAggregateRoot) |
|------|----------------------------|-----------------------------------|
| **繼承** | `AggregateRoot<ID>` | `EsAggregateRoot<ID, Event>` |
| **狀態修改時機** | apply() **之前** | apply() **之後**（在 when() 中） |
| **需要 when() 方法** | ❌ 不需要 | ✅ 必須實作 |
| **需要 Event Sourcing 構造函數** | ❌ 不需要 | ✅ 必須提供 |
| **事件重播** | ❌ 不支援 | ✅ 支援 |

---

## 關鍵注意事項

### 1. ⚠️ 永遠使用 apply() 而非 addDomainEvent()

```java
// ✅ 正確
apply(new PlanEvents.TaskCreated(...));

// ❌ 錯誤（沒有 null 檢查）
addDomainEvent(new PlanEvents.TaskCreated(...));
```

### 2. ⚠️ metadata 必須使用可變的 HashMap

```java
// ✅ 正確
apply(new PlanEvents.PlanCreated(
    planId,
    name,
    new HashMap<>(),  // 可變的 HashMap
    UUID.randomUUID(),
    DateProvider.now()
));

// ❌ 錯誤（不可變的 Map）
apply(new PlanEvents.PlanCreated(
    planId,
    name,
    Map.of(),  // 不可變！
    UUID.randomUUID(),
    DateProvider.now()
));
```

**原因**：Use Case 可能需要在 metadata 中添加額外資訊（如 requestId、userId）。

### 3. ⚠️ 使用 DateProvider.now() 而非 Instant.now()

```java
// ✅ 正確
DateProvider.now()

// ❌ 錯誤
Instant.now()
```

**原因**：`DateProvider` 可以在測試時控制時間，`Instant.now()` 無法測試。

### 4. ⚠️ Command Method 模式

完整的 command method 應包含：

```java
public void createProject(ProjectId projectId, ProjectName projectName) {
    // 1. 前置條件檢查
    requireNotNull("Project id", projectId);
    requireNotNull("Project name", projectName);
    require("Project id must be unique", () -> !hasProject(projectId));

    // 2. 發布事件（State-based: 先改狀態；ES: 直接 apply）
    apply(new PlanEvents.ProjectCreated(
        planId,
        projectId,
        projectName,
        new HashMap<>(),
        UUID.randomUUID(),
        DateProvider.now()
    ));

    // 3. 後置條件檢查
    ensure("Project exists", () -> hasProject(projectId));
    ensure("Project name is correct", () ->
        getProject(projectId).getName().equals(projectName));
    ensure("Event is generated correctly", () ->
        getLastDomainEvent() instanceof PlanEvents.ProjectCreated created &&
        created.projectId().equals(projectId) &&
        created.projectName().equals(projectName)
    );
}
```

### 5. ⚠️ 使用 reject() 避免不必要的事件

```java
public void rename(String newName) {
    requireNotNull("New name", newName);

    // 使用 reject 避免產生不必要的事件
    if (reject("Name unchanged", () -> this.name.equals(newName))) {
        return;  // 不產生事件，直接返回
    }

    apply(new PlanEvents.PlanRenamed(...));

    ensure("Name is updated", () -> getName().equals(newName));
}
```

### 6. ⚠️ 必須實作的方法

**State-based Aggregate** (AggregateRoot) 必須實作：
```java
@Override
public PlanId getId() { return planId; }

@Override
public String getCategory() { return CATEGORY; }

@Override
public boolean isDeleted() { return isDeleted; }

@Override
public void ensureInvariant() {
    invariant("Category is correct", () -> getCategory().equals(CATEGORY));
    invariantNotNull("Plan Id", planId);
    if (!isDeleted) {
        invariantNotNull("Plan name", name);
    }
}
```

**Event Sourcing Aggregate** (EsAggregateRoot) 額外需要實作：
```java
@Override
protected void when(PlanEvents event) {
    switch (event) {
        case PlanEvents.PlanCreated e -> {
            this.planId = e.planId();
            this.name = e.name();
            this.isDeleted = false;
        }
        case PlanEvents.PlanRenamed e -> {
            this.name = e.newName();
        }
        // 處理所有事件類型...
    }
}
```

---

## 完整範例

### State-based Aggregate 範例

以下範例展示 `AggregateRoot` 的完整使用模式：

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.ezddd.entity.AggregateRoot;
import tw.teddysoft.example.common.DateProvider;

import java.util.HashMap;
import java.util.UUID;

import static tw.teddysoft.ucontract.Contract.*;

public class SimplePlan extends AggregateRoot<PlanId, PlanEvents> {
    public static final String CATEGORY = "Plan";

    private PlanId planId;
    private String name;
    private boolean isDeleted;

    /**
     * Public constructor for creating new instances
     */
    public SimplePlan(PlanId planId, String name) {
        super();

        requireNotNull("Plan id", planId);
        requireNotNull("Plan name", name);

        // 1. 先修改狀態
        this.planId = planId;
        this.name = name;
        this.isDeleted = false;

        // 2. 使用 apply() 發布事件
        apply(new PlanEvents.PlanCreated(
            planId,
            name,
            new HashMap<>(),
            UUID.randomUUID(),
            DateProvider.now()
        ));

        // 3. 後置條件檢查
        ensure("Plan id is set", () -> getId().equals(planId));
        ensure("Plan name is set", () -> getName().equals(name));
        ensure("Event is generated", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanCreated);
    }

    public void rename(String newName) {
        requireNotNull("New name", newName);

        // 避免不必要的事件
        if (reject("Name unchanged", () -> this.name.equals(newName))) {
            return;
        }

        // 1. 修改狀態
        this.name = newName;

        // 2. 發布事件
        apply(new PlanEvents.PlanRenamed(
            planId,
            newName,
            new HashMap<>(),
            UUID.randomUUID(),
            DateProvider.now()
        ));

        // 3. 檢查
        ensure("Name is updated", () -> getName().equals(newName));
    }

    @Override
    public PlanId getId() { return planId; }

    @Override
    public String getCategory() { return CATEGORY; }

    @Override
    public boolean isDeleted() { return isDeleted; }

    @Override
    public void ensureInvariant() {
        invariant("Category is correct", () -> getCategory().equals(CATEGORY));
        invariantNotNull("Plan Id", planId);
        if (!isDeleted) {
            invariantNotNull("Plan name", name);
        }
    }

    public String getName() { return name; }
}
```

### Event Sourcing Aggregate 範例

以下範例展示 `EsAggregateRoot` 的完整使用模式：

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.ezddd.entity.EsAggregateRoot;
import tw.teddysoft.example.common.DateProvider;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static tw.teddysoft.ucontract.Contract.*;

public class Plan extends EsAggregateRoot<PlanId, PlanEvents> {
    public static final String CATEGORY = "Plan";

    private PlanId planId;
    private String name;
    private boolean isDeleted;

    /**
     * Constructor for Event Sourcing framework to rebuild aggregate
     */
    public Plan(List<PlanEvents> domainEvents) {
        super(domainEvents);
    }

    /**
     * Public constructor for creating new instances
     */
    public Plan(PlanId planId, String name) {
        super();

        requireNotNull("Plan id", planId);
        requireNotNull("Plan name", name);

        // 1. 使用 apply() 發布事件
        apply(new PlanEvents.PlanCreated(
            planId,
            name,
            new HashMap<>(),
            UUID.randomUUID(),
            DateProvider.now()
        ));

        // 2. 後置條件檢查（狀態已在 when() 中設定）
        ensure("Plan id is set", () -> getId().equals(planId));
        ensure("Plan name is set", () -> getName().equals(name));
        ensure("Event is generated", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanCreated);
    }

    public void rename(String newName) {
        requireNotNull("New name", newName);

        // 避免不必要的事件
        if (reject("Name unchanged", () -> this.name.equals(newName))) {
            return;
        }

        // 1. 發布事件
        apply(new PlanEvents.PlanRenamed(
            planId,
            newName,
            new HashMap<>(),
            UUID.randomUUID(),
            DateProvider.now()
        ));

        // 2. 檢查（狀態已在 when() 中修改）
        ensure("Name is updated", () -> getName().equals(newName));
    }

    /**
     * Event handler - 根據事件修改狀態
     */
    @Override
    protected void when(PlanEvents event) {
        switch (event) {
            case PlanEvents.PlanCreated e -> {
                this.planId = e.planId();
                this.name = e.name();
                this.isDeleted = false;
            }
            case PlanEvents.PlanRenamed e -> {
                this.name = e.newName();
            }
            case PlanEvents.PlanDeleted e -> {
                this.isDeleted = true;
            }
            // 處理其他事件...
        }
    }

    @Override
    public PlanId getId() { return planId; }

    @Override
    public String getCategory() { return CATEGORY; }

    @Override
    public boolean isDeleted() { return isDeleted; }

    @Override
    public void ensureInvariant() {
        invariant("Category is correct", () -> getCategory().equals(CATEGORY));
        invariantNotNull("Plan Id", planId);
        if (!isDeleted) {
            invariantNotNull("Plan name", name);
        }
    }

    public String getName() { return name; }
}
```

---

## 總結檢查清單

在實作 Aggregate 時，請確認：

### 基本要求
- [ ] 使用 `apply()` 發布事件（不要用 `addDomainEvent()`）
- [ ] metadata 使用可變的 `new HashMap<>()`
- [ ] 使用 `DateProvider.now()` 而非 `Instant.now()`
- [ ] 實作所有必須的方法：`getId()`, `getCategory()`, `isDeleted()`, `ensureInvariant()`

### Command Method 檢查
- [ ] 前置條件檢查（`requireNotNull`, `require`）
- [ ] 使用 `reject()` 避免不必要的事件
- [ ] 正確使用 `apply()` 發布事件
- [ ] 後置條件檢查（`ensure`）
- [ ] 檢查業務狀態正確性
- [ ] 檢查 Domain Event 產生正確性

### State-based 特定檢查
- [ ] 在 `apply()` **之前**修改狀態
- [ ] 不需要實作 `when()` 方法

### Event Sourcing 特定檢查
- [ ] 提供 Event Sourcing 重建構造函數：`Aggregate(List<Events> events)`
- [ ] 實作 `when(Event event)` 方法處理所有事件類型
- [ ] 在 `when()` 中修改狀態，不在 command method 中直接修改
- [ ] 在 `apply()` **之後**狀態會被 `when()` 自動更新

---

## 參考資料

- [Aggregate 編碼規範](../spec/.ai/aggregate-standards.md)
- [Contract 最佳實踐](../spec/.ai/contract-best-practices.md)
- ezddd 框架文件
