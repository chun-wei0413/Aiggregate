# Aggregate 反模式

## 概述

這份文件記錄了在實作 Aggregate 時應該避免的常見錯誤和反模式。

## Aggregate 反模式

### 1. ❌ Anemic Domain Model（貧血領域模型）
```java
// 錯誤：只有 getter/setter 的實體
public class Plan {
    private String id;
    private String name;
    private String userId;

    // 只有 getter/setter...
}

// 業務邏輯散落在 Service 中
public class PlanService {
    public void renamePlan(Plan plan, String newName) {
        if (!isValidName(newName)) {
            throw new IllegalArgumentException();
        }
        plan.setName(newName);
    }
}
```

✅ **正確做法**：
```java
public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    private PlanId planId;
    private String name;

    public void rename(String newName) {
        requireNotNull("New name", newName);
        require("Name is not empty", () -> !newName.isEmpty());

        this.name = newName;
        apply(new PlanEvents.PlanRenamed(planId, newName, ...));

        ensure("Name changed", () -> getName().equals(newName));
    }
}
```

### 2. ❌ 過大的 Aggregate
```java
// 錯誤：Company 包含所有員工、部門、專案
public class Company {
    private List<Employee> employees;      // 可能有數千個
    private List<Department> departments;
    private List<Project> projects;
    private List<Customer> customers;
    // ...
}
```

✅ **正確做法**：
```java
// 拆分為多個 Aggregate
public class Company {
    private CompanyId id;
    private CompanyName name;
    // 只保留核心屬性
}

public class Employee {
    private EmployeeId id;
    private CompanyId companyId;  // 通過 ID 引用
    // ...
}
```

### 3. ❌ 使用 addDomainEvent() 而非 apply()
```java
// 錯誤：直接使用 addDomainEvent()（沒有 null 檢查）
public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    public void rename(String newName) {
        this.name = newName;
        addDomainEvent(new PlanEvents.PlanRenamed(...));  // 危險！沒有 null 檢查
    }
}
```

✅ **正確做法**：
```java
public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    public void rename(String newName) {
        this.name = newName;
        apply(new PlanEvents.PlanRenamed(...));  // 安全！有 null 檢查
    }
}
```

**原因**：`addDomainEvent()` 沒有對 event 參數做 null 檢查，可能導致 NullPointerException。

### 4. ❌ 不使用 DateProvider 產生時間戳記

在 Domain Events 或任何需要時間戳記的地方直接使用 Java 時間 API。

#### 錯誤範例：
```java
// ❌ 錯誤：直接使用 Instant.now()
apply(new PlanCreated(
    planId,
    name,
    userId,
    new HashMap<>(),
    UUID.randomUUID(),
    Instant.now()  // 錯誤！不可測試
));

// ❌ 錯誤：使用 LocalDateTime.now()
public class TaskEvent {
    private final LocalDateTime occurredOn = LocalDateTime.now();  // 錯誤！
}

// ❌ 錯誤：使用 System.currentTimeMillis()
long timestamp = System.currentTimeMillis();  // 錯誤！
```

#### 為什麼這是反模式：
1. **不可測試**：無法在測試中控制時間，導致測試結果不穩定
2. **時間不一致**：系統不同部分可能使用不同的時間
3. **除錯困難**：無法重現特定時間點的行為

#### ✅ 正確做法：
```java
// ✅ 正確：使用 DateProvider.now()
apply(new PlanCreated(
    planId,
    name,
    userId,
    new HashMap<>(),
    UUID.randomUUID(),
    DateProvider.now()  // 正確！可測試
));

// ✅ 正確：在測試中控制時間
@Test
void should_create_event_with_specific_time() {
    // Given
    DateProvider.setDate("2024-01-01T10:00:00Z");

    // When
    var event = createEvent();

    // Then
    assertThat(event.getOccurredOn()).isEqualTo("2024-01-01T10:00:00Z");

    // Cleanup
    DateProvider.resetDate();
}
```

### 5. ❌ 測試失敗時直接修改 Aggregate 測試規格

當測試執行失敗時，直接修改 Given-When-Then 的內容而不與人類確認。

#### 錯誤範例：
```java
// ❌ 錯誤：測試失敗後直接修改 Given-When-Then
@Test
public void create_plan_successfully() {
    // 原本：預期某個業務規則
    // 錯誤：因為測試失敗就改成別的規則
    var plan = new Plan(planId, "Plan");  // 改了！原本可能有長度限制

    // 錯誤：降低了期望值來通過測試
    assertThat(plan.getName()).isNotNull();  // 移除了其他驗證
}
```

#### 為什麼這是反模式：
1. **破壞業務規格**：Aggregate 測試代表業務需求和規格，不是實現細節
2. **掩蓋真實問題**：測試失敗可能代表業務邏輯有問題
3. **降低品質標準**：為了通過測試而降低期望值
4. **規格失真**：Given-When-Then 不再反映真實的業務場景

#### ✅ 正確做法：
```java
// ✅ 正確：測試失敗時先分析原因
@Test
public void when_test_fails() {
    // 1. 停止並分析測試失敗的原因
    // 2. 與人類確認：是業務規格錯誤？還是實現錯誤？
    // 3. 如果是規格錯誤，與產品負責人確認修改
    // 4. 如果是實現錯誤，修改 Aggregate production code
}
```

#### 🛑 必須遵循的流程：
1. **測試失敗時暫停**：不要立即修改測試內容
2. **分析失敗原因**：記錄具體的失敗資訊
3. **尋求人類確認**：
   ```
   測試失敗了，失敗原因是：[具體說明]

   請確認：
   - 是測試的 Given-When-Then 規格有誤？
   - 還是 Aggregate 實現有問題？

   我應該修改測試規格還是修改實現代碼？
   ```
4. **等待明確指示**：不得自行決定修改測試規格

## 總結

避免這些反模式的關鍵：
1. **保持領域模型的豐富性** - 業務邏輯集中在 Aggregate 中
2. **小而聚焦的 Aggregate** - 避免過大的 Aggregate
3. **使用 apply() 發布事件** - 確保 null 安全
4. **使用 DateProvider** - 確保時間的可測試性
5. **尊重測試規格** - 失敗時先確認再修改
