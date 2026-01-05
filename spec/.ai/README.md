# Aggregate 設計文件

本文件夾包含 DDD Aggregate 的完整設計指南，按照 **Semantically Complete Chunking** 原則組織，每個 `##` 標題是一個語意完整的 Chunk。

---

## 📦 ezKanban 專案 Package 結構

ezKanban 使用以下 package 結構：

```
tw.teddysoft
├── example.common                   # 共用工具類別
│   └── DateProvider                # 時間提供者（用於測試）
│
└── example.plan                     # Plan Bounded Context
    ├── entity                       # 領域模型層
    │   ├── Plan.java               # Plan Aggregate Root
    │   ├── PlanId.java             # Plan ID Value Object
    │   ├── PlanEvents.java         # Plan Domain Events
    │   ├── Project.java            # Project Entity
    │   └── ProjectId.java          # Project ID Value Object
    ├── usecase                      # 應用層
    ├── adapter                      # 適配器層
    └── ...
```

### Package 命名規則

1. **Bounded Context**: `ntut.csie.sslab.[bounded-context].[aggregate]`
   - 範例：`ntut.csie.sslab.accounts.user`
   - 範例：`ntut.csie.sslab.kanban.board`

2. **Entity 層**: `[bounded-context].[aggregate].entity`
   - Aggregate Root、Domain Events、Value Objects、Enums 都放在此

3. **共用類別**: `ntut.csie.sslab.common`
   - DateProvider、共用的 Value Objects 等

---

## 🗂️ 文件索引

### aggregate/ - Aggregate 設計

按學習順序組織（01-08）：

1. **[Core Concepts](./aggregate/01-core-concepts.md)** - Aggregate 核心概念
   - Aggregate 定義
   - Aggregate Root 角色
   - 一致性邊界
   - Package 結構

2. **[Constructor Design](./aggregate/02-constructor-design.md)** - 建構子設計
   - 建構子職責
   - Preconditions 設計
   - Postconditions 設計
   - 事件驗證

3. **[Command Methods](./aggregate/03-command-methods.md)** ⭐ 重要
   - ignore vs require
   - Command Method 四步驟
   - apply() 使用

4. **[Domain Events](./aggregate/04-domain-events.md)** - 領域事件
   - Sealed Interface
   - ConstructionEvent/DestructionEvent
   - metadata 使用
   - TypeMapper

5. **[Value Objects](./aggregate/05-value-objects.md)** - 值物件
   - Record 使用
   - 驗證邏輯
   - 類型安全

6. **[Invariants](./aggregate/06-invariants.md)** - 不變式
   - ensureInvariant() 設計
   - 業務規則維護

7. **[State-based vs Event Sourcing](./aggregate/07-state-vs-eventsourcing.md)** ⭐ 重要
   - 核心差異對比
   - 選擇指南
   - 完整範例

8. **[Complete Example](./aggregate/08-complete-example.md)** - 完整範例
   - Plan Aggregate 實作

---

### contract/ - Contract 設計

uContract 進階功能：

1. **[Preconditions](./contract/01-preconditions.md)** - 前置條件
   - requireNotNull()
   - require()

2. **[Postconditions](./contract/02-postconditions.md)** - 後置條件
   - ensure()
   - Objects.equals()
   - Lambda 重構

3. **[State Tracking](./contract/03-state-tracking.md)** - 狀態追蹤
   - old()
   - ensureAssignable()

4. **[Result Validation](./contract/04-result-validation.md)** - 結果驗證
   - ensureResult()
   - ensureImmutableCollection()

5. **[Control Flow](./contract/05-control-flow.md)** ⭐ 重要
   - ignore()（更新自 reject）
   - check()
   - 使用時機對比

6. **[Invariants](./contract/06-invariants.md)** - 不變式
   - invariant()
   - invariantNotNull()

---

### testing/ - 測試指南

**[Aggregate Testing](./testing/aggregate-testing.md)** - Aggregate 測試
- 測試框架要求
- 狀態轉換測試
- Event 驗證
- 軟刪除測試
- 序列化測試

---

### patterns/ - 設計模式

**[Design Patterns](./patterns/design-patterns.md)** ⭐ 重要
- DateProvider 使用
- apply() vs addDomainEvent()
- 小而聚焦的 Aggregate
- ignore vs require
- 測試規格尊重

每個模式包含 ✅ 正確做法 和 ❌ 錯誤做法。

---

### quick-reference/ - 快速參考

快速複製模板：

1. **[State-based Template](./quick-reference/state-based-template.md)** - State-based 模板
2. **[Event Sourcing Template](./quick-reference/es-aggregate-template.md)** - Event Sourcing 模板

---

## 🚀 學習路徑

### 初學者路徑

1. 閱讀 [Core Concepts](./aggregate/01-core-concepts.md)
2. 理解 [State-based vs Event Sourcing](./aggregate/07-state-vs-eventsourcing.md)
3. 學習 [Constructor Design](./aggregate/02-constructor-design.md)
4. 掌握 [Command Methods](./aggregate/03-command-methods.md)（特別是 ignore vs require）
5. 參考 [Complete Example](./aggregate/08-complete-example.md)

### 實作路徑

1. 選擇模板：[State-based](./quick-reference/state-based-template.md) 或 [Event Sourcing](./quick-reference/es-aggregate-template.md)
2. 參考 [Design Patterns](./patterns/design-patterns.md) 避免常見錯誤
3. 實作時參考對應章節（Constructor, Command Methods, Events）
4. 撰寫測試參考 [Aggregate Testing](./testing/aggregate-testing.md)

### 進階學習

1. 深入 [Contract 設計](./contract/)
2. 掌握 [State Tracking](./contract/03-state-tracking.md)（old, ensureAssignable）
3. 學習 [Control Flow](./contract/05-control-flow.md)（ignore, check）

---

## ⭐ 重要提醒

1. **uContract 2.0.0 API 更新**：
   - ✅ 使用 `ignore()`
   - ❌ 不使用 `reject()`（已過時）

2. **時間提供者**：
   - ✅ 使用 `DateProvider.now()`
   - ❌ 不使用 `Instant.now()`

3. **事件發布**：
   - ✅ 使用 `apply()`
   - ❌ 不使用 `addDomainEvent()`

4. **State-based vs Event Sourcing**：
   - State-based：不需要 `when()` 方法
   - Event Sourcing：必須實作 `when()` 方法

---

## 📚 文件組織原則

本文件夾按照 **Semantically Complete Chunking** 原則組織：

- 每個 `##` 標題 = 一個語意完整的 Chunk
- 每個 Chunk 包含：🎯 設計意圖 + 📋 實作規範 + ✅ 正確範例 + ❌ 常見錯誤
- 適合 RAG 檢索和學習

---

## 📝 總 Chunk 數

- **aggregate/**: 36 chunks
- **contract/**: 21 chunks
- **testing/**: 8 chunks
- **patterns/**: 10 chunks
- **README**: 4 chunks

**總計：約 79 個語意完整的 Chunks**

---

**開始學習：** [Aggregate Core Concepts](./aggregate/01-core-concepts.md)
