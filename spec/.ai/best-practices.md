# Aggregate 最佳實踐

## 概述

本文件總結了實作 Aggregate 時的最佳實踐，這些經驗來自實際專案的成功應用。

## 領域建模最佳實踐

### 1. ✅ 小而聚焦的 Aggregate
```java
// 好的設計：Plan Aggregate 只包含核心數據
public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    private PlanId id;
    private String name;
    private String userId;
    private List<Project> projects;  // 少量的嵌套實體

    // 業務行為集中在 Aggregate 中
    public void createProject(ProjectId projectId, ProjectName projectName) {
        requireNotNull("Project id", projectId);
        requireNotNull("Project name", projectName);

        apply(new PlanEvents.ProjectCreated(
            id,
            projectId,
            projectName,
            new HashMap<>(),
            UUID.randomUUID(),
            DateProvider.now()
        ));

        ensure("Project exists", () -> hasProject(projectId));
    }
}
```

### 2. ✅ 豐富的 Value Object
```java
// 不只是數據容器，包含驗證和行為
public class Email {
    private final String value;

    public Email(String value) {
        Contract.requireNotNull(value, "Email");
        if (!isValid(value)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.value = value.toLowerCase();
    }

    private static boolean isValid(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public String getDomain() {
        return value.substring(value.indexOf('@') + 1);
    }
}
```

### 3. ✅ 明確的領域事件
```java
// 使用內部類別組織相關事件
public interface PlanEvents {

    // 事件名稱清晰表達業務含義
    record TaskMovedToProject(
        PlanId planId,
        TaskId taskId,
        ProjectId fromProjectId,
        ProjectId toProjectId,
        Map<String, String> metadata,
        UUID id,
        Instant occurredOn
    ) implements DomainEvent {

        @Override
        public String aggregateId() {
            return planId.value();
        }
    }
}
```

### 4. ✅ 使用 apply() 發布事件
```java
public void rename(String newName) {
    requireNotNull("New name", newName);

    // 避免不必要的事件
    if (reject("Name unchanged", () -> this.name.equals(newName))) {
        return;
    }

    // 1. 修改狀態（State-based）
    this.name = newName;

    // 2. 使用 apply() 發布事件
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
```

### 5. ✅ 使用 DateProvider 產生時間戳記

**所有 Domain Events 和需要時間戳記的地方都必須使用 `DateProvider.now()`**：

```java
// ✅ 正確：Domain Event 使用 DateProvider
apply(new PlanCreated(
    planId,
    name,
    userId,
    new HashMap<>(),
    UUID.randomUUID(),
    DateProvider.now()  // 必須使用 DateProvider
));

// ✅ 正確：測試中設定固定時間
@Test
void should_create_plan_with_specific_time() {
    // Given
    DateProvider.setDate("2024-01-01T10:00:00Z");

    // When
    var plan = new Plan(PlanId.create(), "Test Plan", userId);

    // Then
    assertThat(plan.getCreatedAt()).isEqualTo("2024-01-01T10:00:00Z");

    // Cleanup
    DateProvider.resetDate();
}

// ❌ 錯誤：直接使用時間 API
Instant.now()              // 不可測試
LocalDateTime.now()        // 不可測試
System.currentTimeMillis() // 不可測試
```

**為什麼這很重要**：
- **可測試性**：固定時間讓測試結果可預測
- **一致性**：整個系統使用相同的時間來源
- **除錯容易**：可以重現特定時間點的行為

### 6. ✅ Command Method 模式

```java
public void updateName(String newName) {
    // 1. 前置條件檢查（使用 require）
    requireNotNull("New name", newName);
    require("Name must not be empty", () -> !newName.isBlank());

    // 2. 避免不必要的 event（使用 reject）
    if (reject("Name unchanged", () -> this.name.equals(newName))) {
        return; // 無需更新，不產生 event
    }

    // 3. 發布事件
    apply(new ProductNameUpdated(this.id, newName, ...));

    // 4. 後置條件檢查
    ensure("Name is updated", () -> this.name.equals(newName));
    ensure("Event is generated", () ->
        getLastDomainEvent() instanceof ProductNameUpdated);
}
```

### 7. ✅ reject vs require 的正確使用

**🔴 重要觀念**：
- `reject()` - 用於避免產生不必要的 domain event（例如：新值與舊值相同）
- `require()` - 用於檢查前置條件，條件不滿足時拋出異常

```java
// ✅ 正確使用 reject - 避免不必要的 domain event
public void rename(String newName) {
    requireNotNull("New name", newName);
    require("Name must not be empty", () -> !newName.isBlank());

    // 使用 reject 避免產生不必要的 Renamed event
    if (reject("New name is the same as current name",
                () -> this.name.equals(newName))) {
        return; // 不產生 event，直接返回
    }

    apply(new ProductRenamed(this.id, newName, ...));

    ensure("Name is updated", () -> this.name.equals(newName));
}

// ✅ 正確使用 require - 前置條件檢查
public void deleteTask(TaskId taskId, String reason, String userId) {
    requireNotNull("taskId", taskId);
    requireNotNull("userId", userId);

    // 使用 require 檢查前置條件，不滿足時拋出異常
    require("Task not found", () -> getTask(taskId).isPresent());

    apply(new TaskDeleted(this.id, taskId, reason, userId, ...));

    ensure("Task is deleted", () -> !getTask(taskId).isPresent());
}

// ❌ 錯誤：混淆 reject 和 require 的用途
public void deleteTask(TaskId taskId, String reason, String userId) {
    // 錯誤：task 不存在應該是異常，不是「避免產生 event」
    if (reject("Task not found", () -> !getTask(taskId).isPresent())) {
        return; // 這會默默地什麼都不做，不是預期行為
    }
    // ...
}
```

### 8. ✅ 確保 Invariant 實作

```java
@Override
public void ensureInvariant() {
    invariant(format("Category is '%s'.", getCategory()), () -> getCategory().equals(CATEGORY));
    invariantNotNull("Plan Id", planId);
    if (!isDeleted) {
        invariantNotNull("Plan name", name);
        invariantNotNull("User Id", userId);
    }
}
```

### 9. ✅ 正確使用 Objects.equals() 處理 nullable fields

```java
// ✅ 最佳實踐：使用 Objects.equals() 進行 null-safe 比較
ensure("Sprint goal matches input", () -> Objects.equals(goal, getGoal()));
ensure("PBI description is set", () -> Objects.equals(description, this.getDescription()));

// ✅ 可接受：明確的 null 檢查（當需要更清楚的邏輯時）
ensure("Sprint goal matches input", () ->
    (goal == null && getGoal() == null) ||
    (goal != null && goal.equals(getGoal())));

// ❌ 錯誤：冗餘的 if-else 檢查
if (goal != null) {
    ensure("Sprint goal is set", () -> getGoal() != null && getGoal().equals(goal));
} else {
    ensure("Sprint goal is null", () -> getGoal() == null);
}
```

### 10. ✅ Lambda 重構為 Private Method 規則

**強制規定**: 在 Aggregate 中，所有多行的 `ensure` 或 `require` lambda 必須重構為 private method：

```java
// ❌ 錯誤：多行 lambda 直接寫在 ensure 中
ensure("A SprintCreated event is generated correctly", () -> {
    var lastEvent = getLastDomainEvent().orElse(null);
    return lastEvent instanceof SprintEvents.SprintCreated created &&
        created.sprintId().equals(sprintId) &&
        created.name().equals(name) &&
        created.productId().equals(productId) &&
        Objects.equals(goal, created.goal());
});

// ✅ 正確：重構為 private _verify method
ensure("A SprintCreated event is generated correctly",
    () -> _verifySprintCreatedEvent(sprintId, name, productId, goal));

// Private verify method 定義
private boolean _verifySprintCreatedEvent(SprintId sprintId, SprintName name,
                                        ProductId productId, SprintGoal goal) {
    var lastEvent = getLastDomainEvent().orElse(null);
    return lastEvent instanceof SprintEvents.SprintCreated created &&
        created.sprintId().equals(sprintId) &&
        created.name().equals(name) &&
        created.productId().equals(productId) &&
        Objects.equals(goal, created.goal());
}
```

## 總結

這些最佳實踐的核心原則：
1. **領域優先**：業務邏輯集中在 Aggregate 中
2. **簡單明確**：代碼意圖清晰，避免過度設計
3. **使用 apply()**：確保事件發布的安全性
4. **使用 DateProvider**：確保時間的可測試性
5. **正確使用 reject/require**：區分避免事件和前置條件檢查
6. **重構複雜 lambda**：提升程式碼可讀性和可維護性
