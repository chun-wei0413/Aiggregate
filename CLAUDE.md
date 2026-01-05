# CLAUDE - AI-Assisted DDD Aggregate Design (Local Version)

本文件說明如何使用 AI（Claude）配合本地 `.ai` 目錄文件來設計 Domain-Driven Design 的 Aggregate。

---

## 專案概述

**Aggregate Design 是一個 AI-Assisted Coding 專案**，透過本地文件系統中的設計指南和最佳實踐，協助開發者實作符合 DDD 原則的 Aggregate。

### 核心流程

```
開發者任務 → Claude AI → 讀取 .ai 文件 (檢索 context) → 設計 Aggregate → 實作程式碼
```

**關鍵特色**：
- 📚 **Context-Aware**：透過 `spec/.ai/` 目錄文件獲取相關設計指南
- 🎯 **支援兩種 Aggregate 模式**：State-based Aggregate 和 Event Sourcing Aggregate

---

## 框架依賴

**主要依賴**：
- **ezddd**: DDD 戰術模式框架
- **uContract 2.0.0+**: Design by Contract 函式庫

**詳細資訊**：`spec/framework-dependencies/` 目錄

---

## AI-Assisted Design 工作流程

### Step 1: 明確任務需求

在開始設計前，必須明確以下兩項資訊：

1. **Aggregate 規格**：要實作的 Aggregate 的詳細規格
2. **實作模式**：選擇使用 State-based Aggregate 或 Event Sourcing Aggregate

**範例**：
```
1. execute register-user.json 實作 State-based Aggregate (AggregateRoot)
2. execute register-user.json 實作 Event Sourcing Aggregate (EsAggregateRoot)
```

**⚠️ 重要提醒**：

**如果使用者沒有明確指定 Aggregate 規格或實作模式，你必須在第一時間要求使用者提供這些資訊，不可以自行假設或推測！**

需要確認的資訊：
- [ ] Aggregate 的規格檔案或詳細需求
- [ ] 實作模式：State-based (AggregateRoot) 或 Event Sourcing (EsAggregateRoot)

---

### Step 2: 讀取相關設計文件

**重要**：每次設計 Aggregate 時，都應該先讀取 `spec/.ai/` 目錄下的相關設計指南。

**文件結構**：

#### 核心設計文件
- **`spec/.ai/README.md`**：.ai 目錄的總覽和導航
- **`spec/.ai/AGGREGATE-ROOT-GUIDE.md`**：Aggregate Root 設計完整指南
- **`spec/.ai/UCONTRACT-GUIDE.md`**：Contract 使用指南

#### Aggregate 設計文件（依設計順序）
1. **`spec/.ai/aggregate/01-core-concepts.md`**：Aggregate 核心概念
2. **`spec/.ai/aggregate/02-constructor-design.md`**：建構子設計模式
3. **`spec/.ai/aggregate/03-command-methods.md`**：命令方法實作
4. **`spec/.ai/aggregate/04-domain-events.md`**：領域事件設計
5. **`spec/.ai/aggregate/05-value-objects.md`**：Value Object 設計
6. **`spec/.ai/aggregate/06-invariants.md`**：不變式實作
7. **`spec/.ai/aggregate/07-state-vs-eventsourcing.md`**：模式選擇指南
8. **`spec/.ai/aggregate/08-complete-example.md`**：完整實作範例

#### Contract 設計文件
1. **`spec/.ai/contract/01-preconditions.md`**：前置條件（require）
2. **`spec/.ai/contract/02-postconditions.md`**：後置條件（ensure）
3. **`spec/.ai/contract/03-state-tracking.md`**：狀態追蹤（old()）
4. **`spec/.ai/contract/04-result-validation.md`**：返回值驗證
5. **`spec/.ai/contract/05-control-flow.md`**：控制流程驗證
6. **`spec/.ai/contract/06-invariants.md`**：不變式設計

#### 測試文件
- **`spec/.ai/testing/aggregate-testing.md`**：Aggregate 測試模式
- **`spec/.ai/aggregate-test-generation-prompt.md`**：測試生成提示

#### 快速參考
- **`spec/.ai/quick-reference/state-based-template.md`**：State-based Aggregate 範本
- **`spec/.ai/quick-reference/es-aggregate-template.md`**：Event Sourcing Aggregate 範本

#### 其他參考文件
- **`spec/.ai/aggregate-standards.md`**：Aggregate 標準規範
- **`spec/.ai/best-practices.md`**：最佳實踐
- **`spec/.ai/anti-patterns.md`**：反模式
- **`spec/.ai/patterns/design-patterns.md`**：設計模式

**讀取策略**：根據當前設計階段，選擇性讀取相關文件

```
設計建構子 → 讀取 aggregate/02-constructor-design.md + contract/01-preconditions.md
設計命令方法 → 讀取 aggregate/03-command-methods.md + contract/02-postconditions.md
設計領域事件 → 讀取 aggregate/04-domain-events.md
實作不變式 → 讀取 aggregate/06-invariants.md + contract/06-invariants.md
選擇模式 → 讀取 aggregate/07-state-vs-eventsourcing.md
撰寫測試 → 讀取 testing/aggregate-testing.md
```

**重要：持續參考文件直到完全理解**

如果讀取的文件內容不夠清晰，應該閱讀相關的其他文件，直到完全理解設計原則。

**範例**：
```
❌ 不完整的理解：
   只讀取 aggregate/03-command-methods.md
   → 不了解如何使用 Contract 進行驗證

✅ 完整的理解：
   讀取 aggregate/03-command-methods.md
   + contract/01-preconditions.md
   + contract/02-postconditions.md
   → 完整理解命令方法設計和 Contract 使用
```

---

### Step 3: 基於文件設計 Aggregate

使用 `spec/.ai/` 目錄文件進行設計。

**設計順序**：
1. 決定 Aggregate 模式（State-based 或 Event Sourcing）
   - 參考：`aggregate/07-state-vs-eventsourcing.md`
2. 設計建構子
   - 參考：`aggregate/02-constructor-design.md`
3. 設計 Command Methods
   - 參考：`aggregate/03-command-methods.md`
4. 定義 Domain Events
   - 參考：`aggregate/04-domain-events.md`
5. 實作 Invariants
   - 參考：`aggregate/06-invariants.md` + `contract/06-invariants.md`

**詳細實作指引**：請持續參考 `spec/.ai/` 目錄文件獲取每個步驟的設計指南

---

### Step 4: 撰寫測試

基於 `spec/.ai/testing/` 目錄的測試模式進行測試設計。

**測試類型**：狀態轉換、Domain Event 驗證、不變式、軟刪除、序列化測試

**詳細測試指引**：
- 參考：`testing/aggregate-testing.md`
- 參考：`aggregate-test-generation-prompt.md`

---

## 設計範例

### 範例：設計新的 Plan Aggregate

```
任務：實作 Plan Aggregate

Step 1: 決定模式
→ 讀取: spec/.ai/aggregate/07-state-vs-eventsourcing.md
→ 決定: 使用 State-based Aggregate

Step 2: 設計建構子
→ 讀取: spec/.ai/aggregate/02-constructor-design.md
→ 讀取: spec/.ai/contract/01-preconditions.md
→ 實作建構子

Step 3: 設計 Command Methods
→ 讀取: spec/.ai/aggregate/03-command-methods.md
→ 讀取: spec/.ai/contract/02-postconditions.md
→ 實作命令方法

Step 4: 定義 Domain Events
→ 讀取: spec/.ai/aggregate/04-domain-events.md
→ 定義 sealed interface 和事件類別

Step 5: 實作 Invariants
→ 讀取: spec/.ai/aggregate/06-invariants.md
→ 讀取: spec/.ai/contract/06-invariants.md
→ 實作不變式方法

Step 6: 撰寫測試
→ 讀取: spec/.ai/testing/aggregate-testing.md
→ 撰寫完整測試
```

---

## 檢查清單

在完成 Aggregate 設計後，使用以下清單驗證：

### 設計階段
- [ ] 已讀取 `spec/.ai/` 相關文件
- [ ] 已選擇合適的模式（State-based vs Event Sourcing）
- [ ] 已查看 framework-dependencies 確認框架版本

### 實作階段
- [ ] 遵循 `spec/.ai/` 目錄文件的實作指南
- [ ] 確認符合 Contract 設計原則
- [ ] 查看 `spec/framework-dependencies/` 確認正確使用框架 API

### 測試階段
- [ ] 遵循 `spec/.ai/testing/` 目錄的測試模式
- [ ] 確保測試覆蓋率符合要求

---

## 快速參考

### 常用文件對照表

| 需求 | 參考文件 |
|------|---------|
| 建構子設計 | `aggregate/02-constructor-design.md` |
| 命令方法 | `aggregate/03-command-methods.md` |
| 領域事件 | `aggregate/04-domain-events.md` |
| 不變式 | `aggregate/06-invariants.md` + `contract/06-invariants.md` |
| 前置條件 | `contract/01-preconditions.md` |
| 後置條件 | `contract/02-postconditions.md` |
| 狀態追蹤 | `contract/03-state-tracking.md` |
| 返回值驗證 | `contract/04-result-validation.md` |
| 測試模式 | `testing/aggregate-testing.md` |
| State-based 範本 | `quick-reference/state-based-template.md` |
| Event Sourcing 範本 | `quick-reference/es-aggregate-template.md` |

---

## 重要提醒

1. **永遠先讀取文件**：在開始實作前，先閱讀相關的設計指南
2. **完整閱讀**：不要只讀單一文件，要閱讀相關的所有文件以獲得完整 context
3. **持續參考**：在實作過程中持續參考文件，確保符合設計原則
4. **遵循框架規範**：查看 `spec/framework-dependencies/` 確認正確使用框架 API
5. **完整測試**：確保所有測試類型都覆蓋到

---
