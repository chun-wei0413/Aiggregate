# Plan Aggregate 完整實作範例

本文件提供完整的 Event Sourcing Aggregate Root 實作範例，展示如何使用 ezddd 框架建立 Plan 聚合根。

## 概述

Plan Aggregate 是一個**學習計畫管理系統**的聚合根，負責管理學習計畫、專案（Project）和任務（Task）。

### 設計意圖

1. **Event Sourcing 架構**：使用事件溯源模式，所有狀態變更都通過事件記錄
2. **一致性邊界**：Plan 作為聚合根，確保內部 Project 和 Task 的一致性
3. **完整的生命週期管理**：從創建、修改到刪除，所有操作都產生對應的領域事件
4. **Contract-based Design**：使用 Design by Contract 確保前置條件、後置條件和不變式

### 聚合結構

```
Plan (Aggregate Root)
├── PlanId (Value Object)
├── Projects (Entity Collection)
│   ├── Project (Entity)
│   │   ├── ProjectId (Value Object)
│   │   ├── ProjectName (Value Object)
│   │   └── Tasks (Entity Collection)
│   │       └── Task (Entity)
│   │           ├── TaskId (Value Object)
│   │           └── Tags (Value Object Collection)
│   │               └── TagId (Value Object)
└── Domain Events (PlanEvents)
```

---

## 一、PlanId - Value Object 識別碼

### 設計意圖

**PlanId** 是 Plan 聚合根的唯一識別碼，使用 Value Object 模式封裝：

1. **類型安全**：避免使用原始 String 類型，防止參數混淆
2. **不可變性**：使用 Java `record` 確保識別碼不可變
3. **驗證規則**：確保識別碼不為 null 且不為空字串
4. **工廠方法**：提供便利的創建方法（create(), valueOf()）
5. **toString() 覆寫**：返回純值，用於序列化和顯示

### 核心實作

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

    public static PlanId create(){
        return new PlanId(UUID.randomUUID().toString());
    }

    public static PlanId valueOf(String value) {
        return new PlanId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
```

### 使用方式

```java
// 創建新的 PlanId
PlanId newId = PlanId.create();

// 從現有值創建
PlanId existingId = PlanId.valueOf("existing-uuid-string");

// 在 Aggregate 中使用
Plan plan = new Plan(PlanId.create(), "My Study Plan", "user123");
```

---

## 二、PlanEvents - Domain Events

### 設計意圖

**PlanEvents** 使用 `sealed interface` 定義所有 Plan 相關的領域事件：

1. **語意完整性**：每個事件都包含完整的變更資訊
2. **類型安全**：使用 sealed interface 確保所有事件都在此定義
3. **事件溯源支援**：包含 TypeMapper 用於事件序列化/反序列化
4. **ConstructionEvent / DestructionEvent**：標記聚合的創建和刪除事件
5. **Metadata 支援**：每個事件都包含 metadata 用於擴展資訊（如操作者、原因等）

### 核心實作

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.example.tag.entity.TagId;
import tw.teddysoft.ezddd.entity.DomainEvent;
import tw.teddysoft.ezddd.entity.DomainEventTypeMapper;
import tw.teddysoft.ezddd.entity.InternalDomainEvent;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public sealed interface PlanEvents extends InternalDomainEvent permits
        PlanEvents.PlanCreated,
        PlanEvents.PlanRenamed,
        PlanEvents.PlanDeleted,
        PlanEvents.ProjectCreated,
        PlanEvents.ProjectDeleted,
        PlanEvents.TaskCreated,
        PlanEvents.TaskChecked,
        PlanEvents.TaskUnchecked,
        PlanEvents.TaskDeleted,
        PlanEvents.TaskDeadlineSet,
        PlanEvents.TaskRenamed,
        PlanEvents.TagAssigned,
        PlanEvents.TagUnassigned {

    PlanId planId();

    @Override
    default String source() {
        return planId().value();  // 新版 API: source() 回傳聚合的 ID
    }

    record PlanCreated(
            PlanId planId,
            String name,
            String userId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents, ConstructionEvent {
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

    record PlanDeleted(
            PlanId planId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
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

    record ProjectCreated(
            PlanId planId,
            ProjectId projectId,
            ProjectName projectName,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public ProjectCreated {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(projectName);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record ProjectDeleted(
            PlanId planId,
            ProjectId projectId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public ProjectDeleted {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record TaskCreated(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            String taskName,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TaskCreated {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(taskName);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record TaskChecked(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TaskChecked {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record TaskUnchecked(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TaskUnchecked {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record TaskDeleted(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TaskDeleted {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record TaskDeadlineSet(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            String deadline,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TaskDeadlineSet {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
            // deadline can be null (to remove deadline)
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record TaskRenamed(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            String newName,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TaskRenamed {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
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

    class TypeMapper extends DomainEventTypeMapper.DefaultMapper {
        public static final String MAPPING_TYPE_PREFIX = "PlanEvents$";

        public static final String PLAN_CREATED = MAPPING_TYPE_PREFIX + "PlanCreated";
        public static final String PLAN_RENAMED = MAPPING_TYPE_PREFIX + "PlanRenamed";
        public static final String PLAN_DELETED = MAPPING_TYPE_PREFIX + "PlanDeleted";
        public static final String PROJECT_CREATED = MAPPING_TYPE_PREFIX + "ProjectCreated";
        public static final String PROJECT_DELETED = MAPPING_TYPE_PREFIX + "ProjectDeleted";
        public static final String TASK_CREATED = MAPPING_TYPE_PREFIX + "TaskCreated";
        public static final String TASK_CHECKED = MAPPING_TYPE_PREFIX + "TaskChecked";
        public static final String TASK_UNCHECKED = MAPPING_TYPE_PREFIX + "TaskUnchecked";
        public static final String TASK_DELETED = MAPPING_TYPE_PREFIX + "TaskDeleted";
        public static final String TASK_DEADLINE_SET = MAPPING_TYPE_PREFIX + "TaskDeadlineSet";
        public static final String TASK_RENAMED = MAPPING_TYPE_PREFIX + "TaskRenamed";
        public static final String TAG_ASSIGNED = MAPPING_TYPE_PREFIX + "TagAssigned";
        public static final String TAG_UNASSIGNED = MAPPING_TYPE_PREFIX + "TagUnassigned";

        private static final DomainEventTypeMapper mapper;

        static {
            mapper = DomainEventTypeMapper.create();
            mapper.put(PLAN_CREATED, PlanEvents.PlanCreated.class);
            mapper.put(PLAN_RENAMED, PlanEvents.PlanRenamed.class);
            mapper.put(PLAN_DELETED, PlanEvents.PlanDeleted.class);
            mapper.put(PROJECT_CREATED, PlanEvents.ProjectCreated.class);
            mapper.put(PROJECT_DELETED, PlanEvents.ProjectDeleted.class);
            mapper.put(TASK_CREATED, PlanEvents.TaskCreated.class);
            mapper.put(TASK_CHECKED, PlanEvents.TaskChecked.class);
            mapper.put(TASK_UNCHECKED, PlanEvents.TaskUnchecked.class);
            mapper.put(TASK_DELETED, PlanEvents.TaskDeleted.class);
            mapper.put(TASK_DEADLINE_SET, PlanEvents.TaskDeadlineSet.class);
            mapper.put(TASK_RENAMED, PlanEvents.TaskRenamed.class);
            mapper.put(TAG_ASSIGNED, PlanEvents.TagAssigned.class);
            mapper.put(TAG_UNASSIGNED, PlanEvents.TagUnassigned.class);
        }

        public static DomainEventTypeMapper getInstance() {
            return mapper;
        }
    }

    record TagAssigned(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            TagId tagId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TagAssigned {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(tagId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    record TagUnassigned(
            PlanId planId,
            ProjectId projectId,
            TaskId taskId,
            TagId tagId,
            Map<String, String> metadata,
            UUID id,
            Instant occurredOn
    ) implements PlanEvents {
        public TagUnassigned {
            Objects.requireNonNull(planId);
            Objects.requireNonNull(projectId);
            Objects.requireNonNull(taskId);
            Objects.requireNonNull(tagId);
            Objects.requireNonNull(metadata);
            Objects.requireNonNull(id);
            Objects.requireNonNull(occurredOn);
        }

        @Override
        public Map<String, String> metadata() {
            return metadata;
        }
    }

    static DomainEventTypeMapper mapper() {
        return TypeMapper.getInstance();
    }
}
```

### 事件設計要點

1. **所有事件都在 sealed interface 內部定義**：不要為每個事件創建獨立檔案
2. **使用 record 定義事件**：確保不可變性和簡潔性
3. **必須包含的欄位**：
   - `planId` - 聚合根識別碼
   - `metadata` - 擴展資訊（Map<String, String>）
   - `id` - 事件唯一識別碼（UUID）
   - `occurredOn` - 事件發生時間（Instant）
4. **ConstructionEvent**：PlanCreated 必須實作此介面
5. **Objects.requireNonNull**：在 compact constructor 中驗證所有非 null 欄位

---

## 三、Plan - Event Sourcing Aggregate Root

### 設計意圖

**Plan** 是完整的 Event Sourcing Aggregate Root 實作，展示：

1. **雙建構子模式**：
   - 業務邏輯建構子：用於創建新聚合
   - Event Sourcing 重建構子：用於從事件重建聚合狀態

2. **apply() vs addDomainEvent()**：
   - 使用 `apply()` 發布事件（具有 null 檢查）
   - 避免使用 `addDomainEvent()`（缺乏 null 檢查）

3. **when() 事件處理器**：
   - 所有狀態變更都在 `when()` 方法中進行
   - 使用 pattern matching 處理不同事件類型

4. **Contract-based Design**：
   - `requireNotNull` / `require` - 前置條件
   - `ensure` - 後置條件
   - `invariant` / `invariantNotNull` - 不變式

5. **封裝性**：
   - 不提供直接的 setter
   - 所有操作都通過業務方法進行
   - 返回集合時使用防禦性複製

### 核心實作

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.example.common.DateProvider;
import tw.teddysoft.example.tag.entity.TagId;
import tw.teddysoft.ezddd.entity.EsAggregateRoot;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static java.lang.String.format;
import static tw.teddysoft.ucontract.Contract.*;

public class Plan extends EsAggregateRoot<PlanId, PlanEvents> {
    public final static String CATEGORY = "Plan";
    private PlanId planId;
    private String name;
    private String userId;
    private Map<ProjectId, Project> projects;
    private int nextTaskId;
    private boolean isDeleted;

    // Constructor for event sourcing framework to rebuild aggregate from events
    public Plan(List<PlanEvents> domainEvents) {
        super(domainEvents);
    }

    // Public constructor for creating new instances
    public Plan(PlanId planId, String name, String userId) {
        super();

        requireNotNull("Plan id", planId);
        requireNotNull("Plan name", name);
        requireNotNull("User id", userId);

        apply(new PlanEvents.PlanCreated(
                planId,
                name,
                userId,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure(format("Plan id is '%s'", planId), () -> getId().equals(planId));
        ensure(format("Plan name is '%s'", name), () -> getName().equals(name));
        ensure(format("User id is '%s'", userId), () -> getUserId().equals(userId));
        ensure("A PlanCreated event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanCreated created &&
            created.planId().equals(planId) &&
            created.name().equals(name) &&
            created.userId().equals(userId)
        );
    }

    public String getName() {
        return name;
    }

    public String getUserId() {
        return userId;
    }

    public void rename(String newName) {
        requireNotNull("New name", newName);
        require("New name not empty", () -> !newName.trim().isEmpty());
        require("New name is different", () -> !name.equals(newName));

        String oldName = this.name;

        apply(new PlanEvents.PlanRenamed(
                planId,
                newName,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure(format("Plan name is changed to '%s'", newName), () -> getName().equals(newName));
        ensure("A PlanRenamed event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanRenamed renamed &&
            renamed.planId().equals(planId) &&
            renamed.newName().equals(newName)
        );
    }

    public void createProject(ProjectId projectId, ProjectName projectName) {
        requireNotNull("Project id", projectId);
        requireNotNull("Project name", projectName);
        require("Project id must be unique", () -> !hasProject(projectId));

        apply(new PlanEvents.ProjectCreated(
                planId,
                projectId,
                projectName,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure(format("Project with id '%s' exists", projectId), () -> hasProject(projectId));
        ensure(format("Project name is '%s'", projectName), () -> getProject(projectId).getName().equals(projectName));
        ensure("A ProjectCreated event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.ProjectCreated created &&
            created.planId().equals(planId) &&
            created.projectId().equals(projectId) &&
            created.projectName().equals(projectName)
        );
    }

    public boolean hasProject(ProjectId projectId) {
        return projects.containsKey(projectId);
    }

    public Project getProject(ProjectId projectId) {
        return projects.get(projectId);
    }

    public boolean hasProject(ProjectName projectName) {
        return projects.values().stream()
                .anyMatch(project -> project.getName().equals(projectName));
    }

    public Project getProject(ProjectName projectName) {
        return projects.values().stream()
                .filter(project -> project.getName().equals(projectName))
                .findFirst()
                .orElse(null);
    }

    public Map<ProjectId, Project> getProjects() {
        return new HashMap<>(projects);
    }

    public void delete() {
        require("Plan must not already be deleted", () -> !isDeleted);

        apply(new PlanEvents.PlanDeleted(
                planId,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure("Plan is marked as deleted", () -> isDeleted());
        ensure("A PlanDeleted event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanDeleted deleted &&
            deleted.planId().equals(planId)
        );
    }

    @Override
    public boolean isDeleted() {
        return isDeleted;
    }

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public PlanId getId() {
        return planId;
    }

    @Override
    public void ensureInvariant() {
        invariant(format("Category is '%s'.", getCategory()), () -> getCategory().equals(CATEGORY));
        invariantNotNull("Plan Id", planId);
        if (!isDeleted) {
            invariantNotNull("Plan name", name);
            invariantNotNull("User Id", userId);
        }
    }

    @Override
    protected void when(PlanEvents event) {
        switch (event) {
            case PlanEvents.PlanCreated e -> {
                this.planId = e.planId();
                this.name = e.name();
                this.userId = e.userId();
                this.projects = new HashMap<>();
                this.nextTaskId = 0;
                this.isDeleted = false;
            }
            case PlanEvents.PlanRenamed e -> {
                this.name = e.newName();
            }
            case PlanEvents.ProjectCreated e -> {
                Project project = new Project(e.projectId(), e.projectName(), this.planId);
                this.projects.put(e.projectId(), project);
            }
            case PlanEvents.ProjectDeleted e -> {
                this.projects.remove(e.projectId());
            }
            case PlanEvents.PlanDeleted e -> {
                this.isDeleted = true;
            }
            // ... 其他事件處理
            default -> {
                // Handle unknown event types
            }
        }
    }
}
```

### 關鍵實作要點

#### 1. 雙建構子模式

```java
// Event Sourcing 重建用
public Plan(List<PlanEvents> domainEvents) {
    super(domainEvents);
}

// 業務邏輯用
public Plan(PlanId planId, String name, String userId) {
    super();
    // ... 發布 PlanCreated 事件
}
```

#### 2. 業務方法模式

```java
public void rename(String newName) {
    // 1. 前置條件檢查
    requireNotNull("New name", newName);
    require("New name not empty", () -> !newName.trim().isEmpty());

    // 2. 發布事件（狀態變更在 when() 中進行）
    apply(new PlanEvents.PlanRenamed(...));

    // 3. 後置條件確保
    ensure("Plan name is changed", () -> getName().equals(newName));
}
```

#### 3. when() 事件處理器

```java
@Override
protected void when(PlanEvents event) {
    switch (event) {
        case PlanEvents.PlanCreated e -> {
            // 初始化所有狀態
            this.planId = e.planId();
            this.name = e.name();
            this.projects = new HashMap<>();
        }
        case PlanEvents.PlanRenamed e -> {
            // 只修改相關狀態
            this.name = e.newName();
        }
        // ... 其他事件
    }
}
```

#### 4. 不變式檢查

```java
@Override
public void ensureInvariant() {
    invariant("Category is 'Plan'", () -> getCategory().equals(CATEGORY));
    invariantNotNull("Plan Id", planId);
    if (!isDeleted) {
        invariantNotNull("Plan name", name);
        invariantNotNull("User Id", userId);
    }
}
```

---

## 使用範例

### 創建新的 Plan

```java
// 創建新 Plan
Plan plan = new Plan(
    PlanId.create(),
    "2024 Learning Plan",
    "user123"
);

// 重新命名
plan.rename("2024 Tech Learning Plan");

// 創建專案
plan.createProject(
    ProjectId.create(),
    ProjectName.valueOf("Java Mastery")
);

// 刪除 Plan
plan.delete();
```

### 從事件重建 Plan

```java
// 從 Event Store 載入事件
List<PlanEvents> events = eventStore.loadEvents(planId);

// 重建 Aggregate 狀態
Plan plan = new Plan(events);

// 狀態已完整重建
String name = plan.getName();
Map<ProjectId, Project> projects = plan.getProjects();
```

---

## 四、Plan - State-based Aggregate Root

### 設計意圖

與 Event Sourcing 模式不同，**State-based Aggregate** 直接修改內部狀態，然後發布領域事件。這種模式適合：

1. **簡單的狀態管理**：不需要完整的事件溯源歷史
2. **傳統資料庫持久化**：使用 ORM 或傳統 Repository 儲存當前狀態
3. **直覺的程式邏輯**：先改狀態，再發事件，更符合一般開發者的思維模式

### 核心差異對比

| 特性 | State-based (AggregateRoot) | Event Sourcing (EsAggregateRoot) |
|------|----------------------------|----------------------------------|
| 繼承類別 | `AggregateRoot<ID>` | `EsAggregateRoot<ID, Events>` |
| 建構子數量 | 單一建構子 | 雙建構子（業務 + 重建） |
| 狀態修改方式 | 直接修改 `this.field = value` | 透過 `when()` 方法 |
| when() 方法 | ❌ 不需要實作 | ✅ 必須實作 |
| 事件發布 | 狀態修改後使用 `apply()` | 業務方法中使用 `apply()` |
| 持久化策略 | 儲存當前狀態 | 儲存事件流 |
| 狀態重建 | 從資料庫讀取 | 重播事件 |

### 核心實作

```java
package tw.teddysoft.example.plan.entity;

import tw.teddysoft.example.common.DateProvider;
import tw.teddysoft.ezddd.entity.AggregateRoot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static java.lang.String.format;
import static tw.teddysoft.ucontract.Contract.*;

/**
 * Plan Aggregate Root - State-based 實作
 *
 * 使用傳統的狀態修改模式，適合使用 ORM 或傳統資料庫持久化
 */
public class Plan extends AggregateRoot<PlanId, PlanEvents> {
    public final static String CATEGORY = "Plan";

    private PlanId planId;
    private String name;
    private String userId;
    private Map<ProjectId, Project> projects;
    private boolean isDeleted;

    /**
     * Public constructor for creating new Plan instances
     *
     * @param planId Plan 的唯一識別碼
     * @param name Plan 名稱
     * @param userId 創建者的使用者 ID
     */
    public Plan(PlanId planId, String name, String userId) {
        super();

        requireNotNull("Plan id", planId);
        requireNotNull("Plan name", name);
        requireNotNull("User id", userId);

        // 直接設定狀態
        this.planId = planId;
        this.name = name;
        this.userId = userId;
        this.projects = new HashMap<>();
        this.isDeleted = false;

        // 發布領域事件
        apply(new PlanEvents.PlanCreated(
                planId,
                name,
                userId,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure(format("Plan id is '%s'", planId), () -> getId().equals(planId));
        ensure(format("Plan name is '%s'", name), () -> getName().equals(name));
        ensure(format("User id is '%s'", userId), () -> getUserId().equals(userId));
        ensure("A PlanCreated event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanCreated created &&
            created.planId().equals(planId) &&
            created.name().equals(name) &&
            created.userId().equals(userId)
        );
    }

    /**
     * 重新命名 Plan
     *
     * @param newName 新的 Plan 名稱
     */
    public void rename(String newName) {
        requireNotNull("New name", newName);
        require("New name not empty", () -> !newName.trim().isEmpty());
        require("New name is different", () -> !name.equals(newName));

        // 直接修改狀態
        this.name = newName;

        // 發布領域事件
        apply(new PlanEvents.PlanRenamed(
                planId,
                newName,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure(format("Plan name is changed to '%s'", newName), () -> getName().equals(newName));
        ensure("A PlanRenamed event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanRenamed renamed &&
            renamed.planId().equals(planId) &&
            renamed.newName().equals(newName)
        );
    }

    /**
     * 創建新的 Project
     *
     * @param projectId Project 的唯一識別碼
     * @param projectName Project 名稱
     */
    public void createProject(ProjectId projectId, ProjectName projectName) {
        requireNotNull("Project id", projectId);
        requireNotNull("Project name", projectName);
        require("Project id must be unique", () -> !hasProject(projectId));

        // 直接修改狀態
        Project project = new Project(projectId, projectName, this.planId);
        this.projects.put(projectId, project);

        // 發布領域事件
        apply(new PlanEvents.ProjectCreated(
                planId,
                projectId,
                projectName,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure(format("Project with id '%s' exists", projectId), () -> hasProject(projectId));
        ensure(format("Project name is '%s'", projectName), () -> getProject(projectId).getName().equals(projectName));
        ensure("A ProjectCreated event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.ProjectCreated created &&
            created.planId().equals(planId) &&
            created.projectId().equals(projectId) &&
            created.projectName().equals(projectName)
        );
    }

    /**
     * 刪除 Project
     *
     * @param projectId 要刪除的 Project ID
     */
    public void deleteProject(ProjectId projectId) {
        requireNotNull("Project id", projectId);
        require("Project must exist", () -> hasProject(projectId));

        // 直接修改狀態
        this.projects.remove(projectId);

        // 發布領域事件
        apply(new PlanEvents.ProjectDeleted(
                planId,
                projectId,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure(format("Project with id '%s' is deleted", projectId), () -> !hasProject(projectId));
        ensure("A ProjectDeleted event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.ProjectDeleted deleted &&
            deleted.planId().equals(planId) &&
            deleted.projectId().equals(projectId)
        );
    }

    /**
     * 標記 Plan 為已刪除
     */
    public void delete() {
        require("Plan must not already be deleted", () -> !isDeleted);

        // 直接修改狀態
        this.isDeleted = true;

        // 發布領域事件
        apply(new PlanEvents.PlanDeleted(
                planId,
                new HashMap<>(),  // metadata
                UUID.randomUUID(),
                DateProvider.now()
        ));

        ensure("Plan is marked as deleted", () -> isDeleted());
        ensure("A PlanDeleted event is generated correctly", () ->
            getLastDomainEvent() instanceof PlanEvents.PlanDeleted deleted &&
            deleted.planId().equals(planId)
        );
    }

    @Override
    public boolean isDeleted() {
        return isDeleted;
    }

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public PlanId getId() {
        return planId;
    }

    @Override
    public void ensureInvariant() {
        invariant(format("Category is '%s'.", getCategory()), () -> getCategory().equals(CATEGORY));
        invariantNotNull("Plan Id", planId);
        if (!isDeleted) {
            invariantNotNull("Plan name", name);
            invariantNotNull("User Id", userId);
        }
    }

    public String getName() {
        return name;
    }

    public String getUserId() {
        return userId;
    }

    public boolean hasProject(ProjectId projectId) {
        return projects.containsKey(projectId);
    }

    public Project getProject(ProjectId projectId) {
        return projects.get(projectId);
    }

    public boolean hasProject(ProjectName projectName) {
        return projects.values().stream()
                .anyMatch(project -> project.getName().equals(projectName));
    }

    public Project getProject(ProjectName projectName) {
        return projects.values().stream()
                .filter(project -> project.getName().equals(projectName))
                .findFirst()
                .orElse(null);
    }

    public Map<ProjectId, Project> getProjects() {
        return new HashMap<>(projects);
    }
}
```

### 關鍵實作要點

#### 1. 單一建構子模式

State-based Aggregate 只需要一個建構子，用於創建新的聚合實例：

```java
public Plan(PlanId planId, String name, String userId) {
    super();

    // 1. 前置條件檢查
    requireNotNull("Plan id", planId);

    // 2. 直接設定狀態
    this.planId = planId;
    this.name = name;
    this.userId = userId;
    this.projects = new HashMap<>();

    // 3. 發布領域事件
    apply(new PlanEvents.PlanCreated(...));

    // 4. 後置條件確保
    ensure("Plan id is correct", () -> getId().equals(planId));
}
```

#### 2. 業務方法模式

所有業務操作都遵循「先改狀態，再發事件」的順序：

```java
public void rename(String newName) {
    // 1. 前置條件檢查
    requireNotNull("New name", newName);
    require("New name not empty", () -> !newName.trim().isEmpty());

    // 2. 直接修改狀態
    this.name = newName;

    // 3. 發布領域事件
    apply(new PlanEvents.PlanRenamed(...));

    // 4. 後置條件確保
    ensure("Plan name is changed", () -> getName().equals(newName));
}
```

#### 3. 不需要 when() 方法

State-based Aggregate 不需要實作 `when()` 方法，因為狀態修改直接在業務方法中進行：

```java
// ❌ Event Sourcing 需要
@Override
protected void when(PlanEvents event) {
    switch (event) {
        case PlanEvents.PlanRenamed e -> this.name = e.newName();
        // ...
    }
}

// ✅ State-based 不需要 when() 方法
public void rename(String newName) {
    this.name = newName;  // 直接修改
    apply(new PlanEvents.PlanRenamed(...));
}
```

### 使用範例

```java
// 創建新 Plan
Plan plan = new Plan(
    PlanId.create(),
    "2024 Learning Plan",
    "user123"
);

// 重新命名
plan.rename("2024 Tech Learning Plan");

// 創建專案
plan.createProject(
    ProjectId.create(),
    ProjectName.valueOf("Java Mastery")
);

// 刪除專案
ProjectId projectId = ProjectId.valueOf("project-id-123");
plan.deleteProject(projectId);

// 刪除 Plan
plan.delete();

// 獲取領域事件
List<DomainEvent> events = plan.getDomainEvents();
```

### State-based vs Event Sourcing 選擇建議

#### 使用 State-based (AggregateRoot) 當：

1. ✅ **簡單的業務邏輯**：狀態變更邏輯簡單直接
2. ✅ **不需要完整歷史**：只需要知道當前狀態，不需追溯過去
3. ✅ **傳統資料庫架構**：使用 ORM 或傳統 CRUD Repository
4. ✅ **團隊熟悉度**：開發團隊熟悉傳統的狀態修改模式
5. ✅ **快速開發**：減少 when() 方法的實作和維護

#### 使用 Event Sourcing (EsAggregateRoot) 當：

1. ✅ **需要完整歷史**：需要追溯所有狀態變更歷史
2. ✅ **審計需求**：需要完整的事件日誌用於稽核
3. ✅ **時間旅行**：需要重建任意時間點的狀態
4. ✅ **複雜的業務邏輯**：透過事件重播確保狀態一致性
5. ✅ **Event-driven 架構**：系統本身就是 Event-driven 設計

---

## 總結

本範例展示了完整的 Aggregate Root 實作，包括兩種模式：

### Event Sourcing 模式
1. ✅ **Value Object** - PlanId 的完整實作
2. ✅ **Domain Events** - 使用 sealed interface 定義所有事件
3. ✅ **EsAggregateRoot** - Event Sourcing 模式的完整實作
4. ✅ **雙建構子** - 業務建構子 + 事件重建建構子
5. ✅ **when() 方法** - 透過事件處理器修改狀態

### State-based 模式
1. ✅ **Value Object** - 使用相同的 PlanId
2. ✅ **Domain Events** - 使用相同的 PlanEvents 定義
3. ✅ **AggregateRoot** - State-based 模式的完整實作
4. ✅ **單一建構子** - 只需業務建構子
5. ✅ **直接狀態修改** - 不需要 when() 方法

### 共通特性
1. ✅ **Contract-based Design** - 前置條件、後置條件、不變式
2. ✅ **apply() 發布事件** - 使用 apply() 確保 null 安全
3. ✅ **封裝性** - 不提供 setter，所有操作透過業務方法
4. ✅ **防禦性複製** - 返回集合時使用防禦性複製

這個範例可以作為實作其他 Aggregate 的黃金樣板（Golden Sample），根據專案需求選擇適合的模式。
