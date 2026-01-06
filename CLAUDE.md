# CLAUDE - AI-Assisted DDD Aggregate Design

本文件說明如何使用 AI（Claude）配合 MCP Server 來設計 Domain-Driven Design 的 Aggregate。

---

## ⚠️ 重要：MCP Server 使用限制

**禁止使用 `learn_knowledge` API**

- ❌ **絕對不要使用** `mcp__memory__learn_knowledge` 工具
- ❌ **不要寫入任何資料**到 Memory MCP Server
- ✅ **只能使用** `mcp__memory__search_knowledge` 工具進行查詢
- ✅ **只能讀取**已存在的設計指南和最佳實踐

**原因**：
- Memory MCP Server 僅作為**唯讀知識庫**
- 所有設計指南已預先建立完成
- 新增資料可能污染知識庫或造成混淆

**違規處理**：
如果不小心呼叫了 `learn_knowledge`，請立即：
1. 停止操作
2. 通知使用者
3. 不要繼續寫入任何資料

---

## 專案概述

**Aggregate Design 是一個 AI-Assisted Coding 專案**，透過 MCP (Model Context Protocol) Server 取得設計指南和最佳實踐，協助開發者實作符合 DDD 原則的 Aggregate。

### 核心流程

```
開發者任務 → Claude AI → MCP Server (檢索 context) → 設計 Aggregate → 實作程式碼
```

**關鍵特色**：
- 📚 **Context-Aware**：透過 MCP Server 動態檢索相關設計指南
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

### Step 2: 向 MCP Server 查詢 Context

**重要**：每次設計 Aggregate 時，都應該先向 MCP Server 查詢相關的設計指南。

**查詢策略**：
```
查詢內容建議：
1. "Aggregate constructor design" → 了解建構子設計模式
2. "Command methods pattern" → 了解命令方法實作
3. "Domain Events design" → 了解領域事件設計
4. "Invariants implementation" → 了解不變式實作
5. "State-based vs Event Sourcing" → 了解模式選擇
```

**參數設定**：
- **topK = 5**：檢索前 5 個最相關的文檔區塊
- **相似度閾值**:
  - **建議閾值**: 0.40 以上
  - **優秀結果**: 0.50 以上
  - **必須重新查詢**: 相似度 < 0.40 時，表示檢索結果與任務關聯性不足，應調整查詢關鍵字重新查詢

**重要：迭代查詢直到獲得相關 Context**

如果查詢結果與當下任務不相關，應該調整查詢參數並再次查詢，直到獲得相關的設計 context。

**範例**：
```
❌ 不相關的查詢結果：
   查詢: "AggregateRoot"
   結果: uContract require() 的使用說明
   → 結果不符合期望（想了解 AggregateRoot 設計，卻得到 Contract 資訊）

✅ 調整查詢參數：
   重新查詢: "AggregateRoot base class design pattern"
   或: "State-based AggregateRoot implementation"
   → 持續調整直到獲得相關的 AggregateRoot 設計指南
```

**調整查詢的技巧**：
1. 增加更具體的關鍵字（如 "State-based", "Event Sourcing", "constructor"）
2. 使用完整的技術術語（如 "sealed interface", "Domain Events"）
3. 組合多個相關概念（如 "Aggregate invariants implementation"）
4. 參考「常用 MCP 查詢」表格中的成功案例

---

### Step 3: 基於 Context 設計 Aggregate

使用 MCP Server 檢索到的 context 進行設計。

**設計順序**：
1. 決定 Aggregate 模式（State-based 或 Event Sourcing）
2. 設計建構子
3. 設計 Command Methods
4. 定義 Domain Events
5. 實作 Invariants

**詳細實作指引**：請持續查詢 MCP Server 獲取每個步驟的設計指南

---

### Step 4: 撰寫測試

基於 MCP Server 檢索到的測試模式進行測試設計。

**測試類型**：狀態轉換、Domain Event 驗證、不變式、軟刪除、序列化測試

**詳細測試指引**：請查詢 MCP Server 獲取測試設計指南

---

## MCP Server 使用範例

### 範例：設計新的 Aggregate

```
任務：實作 Plan Aggregate

Step 1: 查詢 Aggregate 模式選擇
→ MCP Query: "State-based vs Event Sourcing aggregate design"
→ TopK: 5

Step 2: 查詢 Constructor 設計
→ MCP Query: "Aggregate constructor design pattern"
→ TopK: 5

Step 3: 查詢 Command Methods
→ MCP Query: "Command methods require ensure pattern"
→ TopK: 5

Step 4: 查詢 Domain Events
→ MCP Query: "Domain Events sealed interface"
→ TopK: 5

Step 5: 查詢 Invariants
→ MCP Query: "invariant implementation"
→ TopK: 5

Step 6: 查詢測試模式
→ MCP Query: "Aggregate testing patterns"
→ TopK: 5
```

---

## 檢查清單

在完成 Aggregate 設計後，使用以下清單驗證：

### 設計階段
- [ ] 已向 MCP Server 查詢相關 context（topK = 5）
- [ ] 已選擇合適的模式（State-based vs Event Sourcing）
- [ ] 已查看 framework-dependencies 確認框架版本

### 實作階段
- [ ] 遵循 MCP Server 檢索到的實作指南
- [ ] 確認符合 Contract 設計原則
- [ ] 查看 `spec/framework-dependencies/` 確認正確使用框架 API

### 測試階段
- [ ] 遵循 MCP Server 檢索到的測試模式
- [ ] 確保測試覆蓋率符合要求

---

## 快速參考

### 常用 MCP 查詢

| 需求 | MCP 查詢關鍵字 |
|------|---------------|
| 建構子設計 | "aggregate constructor design pattern" |
| 命令方法 | "command methods require ensure" |
| 領域事件 | "domain events sealed interface" |
| 不變式 | "invariant invariantNotNull" |
| 前置條件 | "require requireNotNull precondition" |
| 後置條件 | "ensure postcondition old state" |
| 狀態追蹤 | "old() ensureAssignable state tracking" |
| 返回值驗證 | "ensureResult ensureImmutableCollection" |
| 測試模式 | "aggregate testing state transition" |

---

## 重要提醒

1. **永遠先查詢 MCP Server**：在開始實作前，先檢索相關的設計指南
2. **TopK = 5**：檢索前 5 個最相關的區塊，提供足夠的 context
3. **迭代查詢**：如果查詢結果不相關，調整查詢參數重新查詢
4. **遵循框架規範**：查看 `spec/framework-dependencies/` 確認正確使用框架 API
5. **完整測試**：確保所有測試類型都覆蓋到

---
