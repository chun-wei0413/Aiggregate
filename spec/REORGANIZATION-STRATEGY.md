# spec/.ai/ 重組策略

## 🎯 重組目標

基於 **Semantically Complete Chunking** 原則重組文件：
- 每個 `##` 標題 = 一個語意完整的 Chunk
- 每個 Chunk 同時包含：設計意圖 (Why) + 實作邏輯 (How) + 正確範例 (✅) + 錯誤範例 (❌)
- 避免 Intent 和 Code 分離在不同檔案
- 優化 RAG 檢索效果

## 📁 目標結構

```
spec/.ai/
├── aggregate/
│   ├── 01-core-concepts.md           # 核心概念
│   ├── 02-constructor-design.md      # 建構子設計
│   ├── 03-command-methods.md         # 命令方法設計
│   ├── 04-domain-events.md           # Domain Events
│   ├── 05-value-objects.md           # Value Objects
│   ├── 06-invariants.md              # Invariant 設計
│   ├── 07-state-vs-eventsourcing.md  # 兩種模式對比
│   └── 08-complete-example.md        # 完整範例
│
├── contract/
│   ├── 01-preconditions.md           # require/requireNotNull
│   ├── 02-postconditions.md          # ensure
│   ├── 03-state-tracking.md          # old() + ensureAssignable()
│   ├── 04-result-validation.md       # ensureResult() + ensureImmutable()
│   ├── 05-control-flow.md            # ignore() + check()
│   └── 06-invariants.md              # ensureInvariant()
│
├── testing/
│   └── aggregate-testing.md          # 測試指南
│
├── patterns/
│   └── design-patterns.md            # 設計模式（合併 best-practices + anti-patterns）
│
├── quick-reference/
│   ├── state-based-template.md       # State-based 快速模板
│   └── es-aggregate-template.md      # Event Sourcing 快速模板
│
├── README.md                         # 總覽 + Package 結構 + 學習路徑
└── CLEANUP-RECORD.md                 # 保持不變
```

## 📊 內容來源映射表

### aggregate/ 資料夾

| 新檔案 | 內容來源 | 主要 Chunks |
|--------|---------|------------|
| **01-core-concepts.md** | • aggregate-README.md (核心概念)<br>• AGGREGATE-ROOT-GUIDE.md (什麼是 Aggregate) | • Aggregate 定義<br>• Aggregate Root 角色<br>• 一致性邊界<br>• Package 結構 (保留) |
| **02-constructor-design.md** | • aggregate-standards.md (Constructor 模式)<br>• aggregate-contract-example.md (建構子範例)<br>• best-practices.md (#1)<br>• anti-patterns.md (#1 Anemic Model) | • 建構子的職責<br>• Preconditions 設計<br>• Postconditions 設計<br>• 事件產生驗證<br>• ✅ 正確範例<br>• ❌ 貧血模型 |
| **03-command-methods.md** | • aggregate-standards.md (Command Method 模式)<br>• AGGREGATE-ROOT-GUIDE.md (apply 使用)<br>• best-practices.md (#4, #6, #7)<br>• anti-patterns.md (#3, #5) | • ignore vs require<br>• Command Method 四步驟<br>• apply() 使用<br>• ✅ 正確模式<br>• ❌ 使用 addDomainEvent()<br>• ❌ 直接修改測試規格 |
| **04-domain-events.md** | • aggregate-standards.md (Domain Events 設計)<br>• aggregate-complete-example.md (PlanEvents)<br>• best-practices.md (#3) | • Sealed Interface 設計<br>• InternalDomainEvent<br>• ConstructionEvent/DestructionEvent<br>• metadata 使用<br>• TypeMapper 實作 |
| **05-value-objects.md** | • aggregate-standards.md (Value Object 原則)<br>• aggregate-README.md (Value Object 說明)<br>• aggregate-complete-example.md (ProjectId 等)<br>• best-practices.md (#2) | • Record 使用<br>• 驗證邏輯<br>• 類型安全<br>• ✅ 豐富的 Value Object |
| **06-invariants.md** | • aggregate-standards.md (Invariant 設計)<br>• aggregate-contract-example.md (Invariant 範例)<br>• aggregate-complete-example.md (ensureInvariant 實作)<br>• best-practices.md (#8) | • ensureInvariant() 設計<br>• 業務規則驗證<br>• 刪除狀態處理<br>• ✅ 正確實作 |
| **07-state-vs-eventsourcing.md** | • AGGREGATE-ROOT-GUIDE.md (完整對比)<br>• aggregate-standards.md (兩種模板)<br>• aggregate-complete-example.md (Plan 兩種實作) | • 核心差異對比表<br>• 選擇指南<br>• State-based 完整範例<br>• Event Sourcing 完整範例<br>• 轉換指南 |
| **08-complete-example.md** | • aggregate-complete-example.md (保持完整，但重新組織為 Chunks) | • Plan Aggregate 完整實作<br>• 每個方法作為獨立 Chunk<br>• Intent + Code 結構 |

### contract/ 資料夾

| 新檔案 | 內容來源 | 主要 Chunks |
|--------|---------|------------|
| **01-preconditions.md** | • UCONTRACT-GUIDE.md (基本 require 概念)<br>• ucontract-detailed-examples.md (無，需新增)<br>• aggregate-contract-example.md (前置條件範例) | • requireNotNull() 使用<br>• require() 使用<br>• 驗證時機<br>• ✅ 正確範例<br>• ❌ 常見錯誤 |
| **02-postconditions.md** | • UCONTRACT-GUIDE.md (基本 ensure 概念)<br>• aggregate-contract-example.md (後置條件範例)<br>• best-practices.md (#9 Objects.equals)<br>• best-practices.md (#10 Lambda 重構) | • ensure() 使用<br>• 業務狀態驗證<br>• Domain Event 驗證<br>• Objects.equals() 處理 nullable<br>• Lambda 重構為 private method<br>• ✅ 正確範例 |
| **03-state-tracking.md** | • UCONTRACT-GUIDE.md (old() + ensureAssignable())<br>• ucontract-detailed-examples.md (#1 old, #2 ensureAssignable) | • old() 捕獲舊狀態<br>• ensureAssignable() 驗證變更<br>• 正則表達式模式<br>• 集合狀態捕獲<br>• ✅ 詳細範例 |
| **04-result-validation.md** | • UCONTRACT-GUIDE.md (ensureResult + ensureImmutable)<br>• ucontract-detailed-examples.md (#3 ensureResult, #4 ensureImmutable) | • ensureResult() 驗證返回值<br>• ensureImmutableCollection()<br>• 集合防禦性複製<br>• ✅ 各種場景範例 |
| **05-control-flow.md** | • UCONTRACT-GUIDE.md (ignore + check)<br>• ucontract-detailed-examples.md (#5 reject→ignore, #6 check)<br>• **更新所有 reject() → ignore()** | • ignore() 提前退出<br>• check() 執行中斷言<br>• 使用時機對比<br>• ✅ 正確模式<br>• ❌ 混淆用途 |
| **06-invariants.md** | • UCONTRACT-GUIDE.md (invariant 概念)<br>• aggregate-contract-example.md (Invariant 設計) | • invariant() 使用<br>• invariantNotNull() 使用<br>• 不變式設計原則<br>• ✅ 完整範例 |

### testing/ 資料夾

| 新檔案 | 內容來源 | 主要 Chunks |
|--------|---------|------------|
| **aggregate-testing.md** | • aggregate-test-generation-prompt.md (完整內容)<br>• AGGREGATE-IMPLEMENTATION-CHECKLIST.md (測試驗證要點) | • 測試框架要求<br>• 狀態轉換測試<br>• Event 驗證測試<br>• 軟刪除測試<br>• 序列化測試<br>• 審計資訊測試<br>• ✅ 完整範例 |

### patterns/ 資料夾

| 新檔案 | 內容來源 | 主要 Chunks |
|--------|---------|------------|
| **design-patterns.md** | • **合併** best-practices.md + anti-patterns.md<br>• 每個模式作為一個 Chunk | • 每個 Chunk 包含：<br>  - 🎯 設計意圖<br>  - ✅ 正確做法 (來自 best-practices)<br>  - ❌ 錯誤做法 (來自 anti-patterns)<br>  - 🔍 檢查清單<br><br>**主要模式**：<br>• DateProvider 使用<br>• apply() vs addDomainEvent()<br>• 小而聚焦的 Aggregate<br>• 豐富的 Value Object<br>• ignore vs require<br>• Lambda 重構規則 |

### quick-reference/ 資料夾

| 新檔案 | 內容來源 | 主要 Chunks |
|--------|---------|------------|
| **state-based-template.md** | • aggregate-standards.md (State-based 模板區段) | • 完整可複製模板<br>• 關鍵註解標記<br>• 替換指南 |
| **es-aggregate-template.md** | • aggregate-standards.md (Event Sourcing 模板區段) | • 完整可複製模板<br>• when() 方法說明<br>• 替換指南 |

### 根目錄

| 新檔案 | 內容來源 | 主要內容 |
|--------|---------|---------|
| **README.md** | • aggregate-README.md (總覽 + Package 結構)<br>• 新增：學習路徑指引 | • 文件總覽<br>• Package 結構 (保留)<br>• 學習路徑地圖<br>• 檔案索引 |
| **CLEANUP-RECORD.md** | • 保持不變 | • 歷史紀錄 |

## 🔄 重組步驟

### Phase 1: 準備階段
1. ✅ 建立新的資料夾結構
2. ✅ 備份現有 `.ai/` 目錄

### Phase 2: 內容重組與合併
1. ✅ 更新所有 `reject()` → `ignore()`（ucontract-detailed-examples.md）
2. ✅ 按照映射表創建新檔案
3. ✅ 每個新檔案遵循標準 Chunk 模板
4. ✅ 整合檢查清單到各主題 Chunk 中

### Phase 3: 驗證與清理
1. ✅ 驗證所有內容已遷移
2. ✅ 檢查交叉引用連結
3. ✅ 更新 README.md 的索引
4. ✅ 刪除舊檔案

## 📝 標準 Chunk 模板

每個 `##` Chunk 的結構：

```markdown
## [主題名稱]

### 🎯 設計意圖 (Why)
[為什麼需要這個？要解決什麼問題？]

### 📋 實作規範 (How)
[具體的實作規則和步驟]

### ✅ 正確範例
```java
[完整的可運行範例，包含註解說明]
```

### ❌ 常見錯誤
```java
[錯誤的做法 + 為什麼錯誤 + 症狀]
```

### 🔍 檢查清單
- [ ] 檢查項目1
- [ ] 檢查項目2

### 🔗 相關主題
- 參考：[相關 Chunk 連結]
```

## 🎯 重組原則

### 1. 語意完整性
- ✅ 每個 Chunk 可獨立理解
- ✅ Intent + Code + Example 在同一區塊
- ❌ 避免「純範例檔案」或「純模板檔案」（quick-reference 除外）

### 2. 避免重複
- ✅ 相同內容只出現一次
- ✅ 使用交叉引用連結
- ❌ 不同檔案不重複說明相同概念

### 3. RAG 友善
- ✅ 每個 Chunk 標題清晰
- ✅ 包含關鍵字（如 "ignore", "apply", "State-based"）
- ✅ 末尾有相關主題連結

### 4. 學習路徑清晰
- ✅ 檔案編號暗示學習順序
- ✅ README 提供學習地圖
- ✅ 從簡單到複雜

## 🗑️ 待刪除的舊檔案

執行重組後，以下檔案將被刪除：

- `aggregate-README.md` → 內容分散到 `README.md` 和 `aggregate/01-core-concepts.md`
- `AGGREGATE-ROOT-GUIDE.md` → 內容分散到 `aggregate/` 各檔案
- `aggregate-standards.md` → 內容分散到 `aggregate/` 和 `quick-reference/`
- `aggregate-complete-example.md` → 重組為 `aggregate/08-complete-example.md`
- `aggregate-contract-example.md` → 內容分散到 `contract/` 各檔案
- `AGGREGATE-IMPLEMENTATION-CHECKLIST.md` → 檢查清單整合到各主題
- `UCONTRACT-GUIDE.md` → 內容分散到 `contract/` 各檔案
- `ucontract-detailed-examples.md` → 範例整合到 `contract/` 各主題
- `aggregate-test-generation-prompt.md` → 變為 `testing/aggregate-testing.md`
- `best-practices.md` → 合併到 `patterns/design-patterns.md`
- `anti-patterns.md` → 合併到 `patterns/design-patterns.md`

## ✅ 成功指標

1. 每個 `##` Chunk 都是語意完整的
2. 沒有重複內容
3. 所有交叉引用連結正確
4. 可以透過 RAG 檢索單一 Chunk 完整理解主題
5. 學習路徑清晰（從 01 到 08）

## 📅 執行計畫

1. **獲得用戶確認** ✅
2. **建立資料夾結構**
3. **Phase 2: 逐一生成新檔案**（按編號順序）
4. **Phase 3: 驗證與清理**
5. **Commit 變更**

---

**準備開始重組！**
