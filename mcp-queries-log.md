# MCP Server 查詢記錄

本文件記錄所有向 MCP Server 查詢的 input 和 response。

## Similarity 數值說明

**Similarity（相似度）數值範圍：0.0 - 1.0**

- **數值越高 = 越相關**
- **數值越低 = 越不相關**

例如：
- similarity: 0.9 → 非常相關
- similarity: 0.5 → 中等相關
- similarity: 0.2 → 較不相關

一般建議：
- similarity >= 0.7：高度相關，可直接使用
- similarity 0.4 - 0.7：中等相關，需要仔細閱讀確認
- similarity < 0.4：相關性較低，可能需要調整查詢關鍵字

---

**任務**: 實作 register-user.json - State-based Aggregate (AggregateRoot)

**日期**: 2026-01-06

---

## 查詢 1: State-based Aggregate 設計指引

### Input
```json
{
  "query": "State-based AggregateRoot design pattern implementation",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **State-based 完整範例** (similarity: 0.2945)
   - Topic: aggregate - State-based 完整範例
   - 關鍵要點：
     - 繼承 `AggregateRoot<ID>`
     - 單一建構子
     - 不需要 when() 方法
     - 直接修改狀態，再 apply 事件

2. **Plan (State-based) - Aggregate Root 實作** (similarity: 0.3250)
   - Topic: aggregate - Plan (State-based) - Aggregate Root 實作
   - 關鍵要點：
     - State-based 三大特徵
     - 適合簡單狀態管理和傳統資料庫持久化
     - 先改狀態，再發事件的模式
     - 完整的檢查清單

3. **Aggregate Root 的角色** (similarity: 0.4111)
   - Topic: aggregate - Aggregate Root 的角色
   - 關鍵要點：
     - Root 是守門員和協調者
     - 控制對內部物件的訪問
     - 維護 Aggregate 的不變式
     - 發布領域事件

4. **Plan Aggregate 完整範例 - Introduction** (similarity: 0.4302)
   - Topic: aggregate - Introduction
   - 提供 State-based 和 Event Sourcing 兩種模式的完整範例

5. **Plan (Event Sourcing) - Aggregate Root 實作** (similarity: 0.4450)
   - Topic: aggregate - Plan (Event Sourcing) - Aggregate Root 實作
   - 作為對比參考，說明 Event Sourcing 模式的差異

### 關鍵學習點
- State-based Aggregate 直接修改狀態後發布事件
- 不需要實作 when() 方法
- 單一建構子即可
- 適合傳統資料庫持久化

---

## 查詢 2: Constructor 設計模式

### Input
```json
{
  "query": "aggregate constructor design pattern precondition postcondition",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **Constructor 設計指南 - Introduction** (similarity: 0.4004)
   - Topic: aggregate - Introduction
   - 建構子設計原則概述

2. **Postconditions 設計** (similarity: 0.4085)
   - Topic: aggregate - Postconditions 設計
   - 關鍵要點：
     - 使用 `ensure()` 驗證所有欄位正確設定
     - 驗證 ConstructionEvent 正確產生
     - 驗證事件包含正確資料
     - 驗證 Aggregate 處於有效狀態

3. **建構子的職責** (similarity: 0.4288)
   - Topic: aggregate - 建構子的職責
   - 關鍵要點：
     - State-based Aggregate：單一建構子
     - Event Sourcing Aggregate：雙建構子
     - 三個關鍵步驟：Preconditions → 初始化狀態 + 發布事件 → Postconditions
     - 完整的檢查清單

4. **總結 (Postconditions)** (similarity: 0.4926)
   - Topic: contract - 總結
   - ensure() 檢查狀態、Objects.equals() 比較、Lambda 重構

5. **總結 (Plan Aggregate)** (similarity: 0.4957)
   - Topic: aggregate - 總結
   - Contract-based Design：前置條件、後置條件、不變式

### 關鍵學習點
- 建構子三個關鍵步驟：
  1. Preconditions（requireNotNull）
  2. 初始化狀態 + 發布事件（apply）
  3. Postconditions（ensure 狀態和事件）
- 必須驗證 ConstructionEvent 正確產生且包含正確資料
- State-based 只需單一建構子

---

## 查詢 3: Command Methods 實作指引

### Input
```json
{
  "query": "command methods require ensure pattern state modification",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **總結 (Command Methods)** (similarity: 0.5091)
   - Topic: aggregate - 總結
   - 關鍵要點：
     - ignore vs require：區分「不需要執行」和「前置條件錯誤」
     - 四步驟模式：Preconditions → Early Exit → Action → Postconditions
     - 使用 apply() 提供 null 安全檢查

2. **Command Method 四步驟模式** (similarity: 0.5293)
   - Topic: aggregate - Command Method 四步驟模式
   - 關鍵要點：
     - Step 1: Preconditions（requireNotNull, require）
     - Step 2: Early Exit（ignore 避免不必要操作）
     - Step 3: Action（修改狀態 + 發布事件）
     - Step 4: Postconditions（ensure 驗證結果和事件）
     - State-based：先修改狀態，再 apply
     - 完整的檢查清單

3. **Command Methods 設計指南 - Introduction** (similarity: 0.6075)
   - Topic: aggregate - Introduction
   - Command Methods 設計指南概述

4. **總結 (設計模式)** (similarity: 0.6362)
   - Topic: patterns - 總結
   - DateProvider、apply()、小 Aggregate、ignore vs require 等核心原則

5. **總結 (State Tracking)** (similarity: 0.6384)
   - Topic: contract - 總結
   - old() 捕獲舊狀態、ensureAssignable() 驗證欄位變更

### 關鍵學習點
- Command Method 標準四步驟：
  1. Preconditions：驗證輸入和業務前置條件
  2. Early Exit：使用 ignore() 避免不必要操作
  3. Action：State-based 先修改狀態，再 apply 事件
  4. Postconditions：同時驗證狀態和事件
- 使用 old() 捕獲舊狀態（如果事件需要舊值）
- 檢查 Aggregate 業務狀態（如 isDeleted）

---

## 查詢 4: Domain Events 設計

### Input
```json
{
  "query": "domain events sealed interface design pattern",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **Sealed Interface 設計** (similarity: 0.3127)
   - Topic: aggregate - Sealed Interface 設計
   - 關鍵要點：
     - 使用 sealed interface 確保所有事件在一個檔案中定義
     - extends InternalDomainEvent
     - permits 列出所有事件
     - 定義共用方法（如 aggregateId）

2. **PlanEvents - Domain Events 定義** (similarity: 0.3138)
   - Topic: aggregate - PlanEvents - Domain Events 定義
   - 關鍵要點：
     - ConstructionEvent 標記創建事件
     - DestructionEvent 標記刪除事件
     - 每個事件包含 metadata, id, occurredOn
     - Compact constructor 驗證所有必要欄位
     - 實作 TypeMapper 用於序列化

3. **總結 (Domain Events)** (similarity: 0.3334)
   - Topic: aggregate - 總結
   - Domain Events 設計要點總結

4. **Domain Events 設計指南 - Introduction** (similarity: 0.3664)
   - Topic: aggregate - Introduction
   - Domain Events 設計指南概述

5. **Domain Event 序列化測試** (similarity: 0.5121)
   - Topic: testing - Domain Event 序列化測試
   - 關鍵要點：
     - 每個 Aggregate 都有序列化測試
     - 測試 JSON 序列化和反序列化
     - 檢查不包含多餘欄位（如 "empty"）
     - 註冊 JavaTimeModule 支援時間類型

### 關鍵學習點
- 使用 sealed interface 定義所有 Domain Events
- 所有事件 record 都在 interface 內部定義
- ConstructionEvent 標記創建事件，DestructionEvent 標記刪除事件
- 每個事件包含 metadata (Map<String, String>), id (UUID), occurredOn (Instant)
- Compact constructor 使用 Objects.requireNonNull() 驗證所有欄位
- 實作 TypeMapper 用於事件序列化/反序列化
- metadata 使用可變 HashMap（new HashMap<>()）

---

## 查詢 5: Invariants 實作

### Input
```json
{
  "query": "invariant invariantNotNull implementation aggregate",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **invariant() 基本使用** (similarity: 0.3433)
   - Topic: contract - invariant() 基本使用
   - 關鍵要點：
     - 使用 invariant() 和 invariantNotNull() 定義不變式
     - 在 ensureInvariant() 方法中實作
     - 框架在每次業務方法執行後自動呼叫
     - 違反不變式會拋出 InvariantException
     - 考慮 isDeleted 狀態

2. **Invariants 設計指南 - Introduction** (similarity: 0.4066)
   - Topic: contract - Introduction
   - Invariants 設計指南概述

3. **不變式測試** (similarity: 0.4142)
   - Topic: testing - 不變式測試
   - 關鍵要點：
     - 創建後驗證 ensureInvariant()
     - 每次狀態改變後驗證 ensureInvariant()
     - 驗證刪除狀態的不變式
     - 使用 assertDoesNotThrow() 驗證

4. **總結 (Invariants)** (similarity: 0.4360)
   - Topic: aggregate - 總結
   - 所有 Aggregate 必須實作 ensureInvariant()

5. **Aggregate Root 的角色** (similarity: 0.4500)
   - Topic: aggregate - Aggregate Root 的角色
   - Root 維護全域不變式

### 關鍵學習點
- 所有 Aggregate 都必須實作 ensureInvariant() 方法
- 基本檢查：
  - 檢查 Category 正確（使用 invariant）
  - 檢查 ID 不為 null（使用 invariantNotNull）
  - 檢查所有必要欄位不為 null
- 考慮 isDeleted 狀態：已刪除的 Aggregate 有不同的不變式要求
- 定義業務規則約束（如名稱不能為空、集合必須有效等）
- 不檢查會改變的狀態，只檢查不變的規則
- 測試應驗證每次狀態改變後不變式仍然成立

---

## 查詢 6: 測試模式

### Input
```json
{
  "query": "aggregate testing state transition domain event verification",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **狀態轉換測試** (similarity: 0.3438)
   - Topic: testing - 狀態轉換測試
   - 關鍵要點：
     - 測試所有可能的狀態轉換路徑
     - 驗證狀態改變和對應的 Domain Event
     - 測試非法狀態轉換並驗證異常
     - 使用 clearDomainEvents() 隔離測試

2. **Domain Event 序列化測試** (similarity: 0.4139)
   - Topic: testing - Domain Event 序列化測試
   - 每個 Aggregate 都有序列化測試類別

3. **Domain Event 測試** (similarity: 0.4473)
   - Topic: testing - Domain Event 測試
   - 關鍵要點：
     - 驗證 Event 類型、內容、時間
     - 驗證 Created Event 實作 ConstructionEvent
     - 驗證 Deleted Event 實作 DestructionEvent
     - 驗證 Event metadata 包含審計資訊
     - 驗證所有 Events 使用 DateProvider

4. **ensure() 基本使用** (similarity: 0.4670)
   - Topic: contract - ensure() 基本使用
   - 後置條件檢查順序：狀態欄位 → Domain Event → 版本號 → 業務規則

5. **總結 (Aggregate Testing)** (similarity: 0.4687)
   - Topic: testing - 總結
   - 關鍵要點：
     - 純單元測試（不使用 Spring 或 Repository）
     - DateProvider 控制測試時間
     - 3A 模式（Arrange-Act-Assert）
     - Event 驗證、軟刪除測試、審計資訊、序列化測試
     - 完整覆蓋：狀態轉換、邊界條件、不變式、Events

### 關鍵學習點
- 純單元測試：直接實例化 Aggregate，不使用 Spring 容器或 Repository
- DateProvider 控制：測試前設定時間，測試後清理
- 3A 模式：Arrange（準備）→ Act（執行）→ Assert（驗證）
- Event 驗證：
  - 驗證 Event 類型正確
  - 驗證 Event 內容完整
  - 驗證 Event 使用 DateProvider 時間
  - 驗證 Event eventId 不為 null
  - 驗證 Event metadata 包含審計資訊
- 狀態轉換測試：測試所有正常路徑、非法轉換、回退路徑
- 序列化測試：確保所有 Events 可正確序列化且不包含多餘欄位
- 不變式測試：創建後、每次修改後都驗證 ensureInvariant()

---

## MCP 查詢總結

共完成 6 次 MCP Server 查詢，涵蓋：
1. State-based Aggregate 設計指引
2. Constructor 設計模式
3. Command Methods 實作指引
4. Domain Events 設計
5. Invariants 實作
6. 測試模式

所有查詢結果已記錄完畢，接下來將基於這些設計指引實作 User Aggregate。

---

**任務**: 實作剩餘 8 個 User Command Methods

**日期**: 2026-01-06

---

## 查詢 7: Command Methods 四步驟模式詳細指引

### Input
```json
{
  "query": "Command methods four-step pattern require ensure postcondition",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **總結 (Command Methods)** (similarity: 0.3915)
   - Topic: aggregate - 總結
   - 關鍵要點：
     - ignore vs require：區分「不需要執行」和「前置條件錯誤」
     - 四步驟模式：Preconditions → Early Exit → Action → Postconditions
     - 使用 apply() 提供 null 安全檢查

2. **Command Method 四步驟模式** (similarity: 0.4051)
   - Topic: aggregate - Command Method 四步驟模式
   - 關鍵要點：
     - Step 1: Preconditions（requireNotNull, require）
     - Step 2: Early Exit（ignore - 可選）
     - Step 3: Action（修改狀態 + 發布事件）
     - Step 4: Postconditions（ensure 驗證結果和事件）
     - State-based：先修改狀態，再 apply
     - Event Sourcing：先 apply，狀態由 when() 修改

3. **總結 (Postconditions)** (similarity: 0.4933)
   - Topic: contract - 總結
   - ensure() 檢查狀態、Objects.equals() 比較、Lambda 重構

4. **Postconditions 設計指南 - Introduction** (similarity: 0.5387)
   - Topic: contract - Introduction
   - Postconditions 設計指南概述

5. **Postconditions 設計** (similarity: 0.5487)
   - Topic: aggregate - Postconditions 設計
   - 關鍵要點：
     - 使用 ensure() 驗證所有欄位正確設定
     - 驗證 ConstructionEvent 正確產生
     - 驗證事件包含正確資料

### 關鍵學習點
- Command Method 標準結構：
  ```java
  public void commandName(Parameters...) {
      // Step 1: Preconditions
      requireNotNull(...)
      require(...)

      // Step 2: Early Exit (optional)
      if (ignore(...)) { return; }

      // Step 3: Action
      var oldState = old(() -> ...);  // 捕獲舊狀態（if needed）
      this.field = newValue;  // State-based：先修改狀態
      apply(new Event(...));  // 再發布事件

      // Step 4: Postconditions
      ensure(...)
      ensureAssignable(...)  // 驗證只有允許的欄位改變
  }
  ```

---

## 查詢 8: Idempotent Command Methods Early Exit 模式

### Input
```json
{
  "query": "idempotent command methods early exit ignore pattern",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **ignore() 提前退出** (similarity: 0.4805)
   - Topic: contract - ignore() 提前退出
   - 關鍵要點：
     - 使用 ignore() 檢查是否需要執行操作
     - 返回 true 時使用 return 提前退出
     - 用於避免不必要操作（如值相同、已存在）
     - 不用於錯誤處理（錯誤應該用 require）
     - 訊息清楚描述「為什麼不需要執行」

2. **總結 (Command Methods)** (similarity: 0.4936)
   - ignore vs require 的區分

3. **Command Methods 設計指南 - Introduction** (similarity: 0.5692)
   - Command Methods 設計指南概述

4. **Command Method 四步驟模式** (similarity: 0.5740)
   - 包含 Early Exit 步驟的完整模式

5. **ignore vs require vs check 對比** (similarity: 0.5887)
   - Topic: contract - ignore vs require vs check 對比
   - 關鍵要點：
     - require(): 前置條件驗證，失敗拋出異常
     - ignore(): 避免不必要操作，失敗提前 return
     - check(): 執行中斷言，失敗拋出異常
     - ensure(): 後置條件驗證，失敗拋出異常

### 關鍵學習點
- **ignore 正確範例**：
  ```java
  // 避免產生不必要的 domain event
  public void rename(String newName) {
      requireNotNull("New name", newName);
      require("Name must not be empty", () -> !newName.isBlank());

      // 使用 ignore 避免產生不必要的 Renamed event
      if (ignore("New name is the same as current name",
                  () -> this.name.equals(newName))) {
          return; // 不產生 event，直接返回
      }

      apply(new ProductRenamed(this.id, newName, ...));
      ensure("Name is updated", () -> this.name.equals(newName));
  }
  ```
- **ignore vs require 的關鍵區別**：
  - ignore: 用於提前退出避免不必要操作（idempotent）
  - require: 用於錯誤處理（違反前置條件）

---

## 查詢 9: State-based Aggregate Command Methods Apply 模式

### Input
```json
{
  "query": "State-based Aggregate command methods domain events apply",
  "top_k": 5
}
```

### Response
查詢成功，獲得 5 個相關結果：

1. **State-based 完整範例** (similarity: 0.4354)
   - Topic: aggregate - State-based 完整範例
   - 完整的 User Aggregate 範例，包含 constructor 和 delete() command

2. **Plan (State-based) - Aggregate Root 實作** (similarity: 0.4550)
   - Topic: aggregate - Plan (State-based) - Aggregate Root 實作
   - 完整的 Plan Aggregate 實作，包含多個 command methods

3. **狀態轉換測試** (similarity: 0.4821)
   - Topic: testing - 狀態轉換測試
   - 測試 command methods 的狀態轉換邏輯

4. **核心差異對比** (similarity: 0.4830)
   - Topic: aggregate - 核心差異對比
   - State-based vs Event Sourcing 的核心差異

5. **apply() 的正確使用** (similarity: 0.4936)
   - Topic: aggregate - apply() 的正確使用
   - 關鍵要點：
     - 永遠使用 apply() 而非 addDomainEvent()
     - apply() 提供 null 安全檢查
     - State-based：先修改狀態，再 apply
     - Event Sourcing：先 apply，狀態由 when() 修改
     - metadata 使用 new HashMap<>()（可變）
     - 使用 DateProvider.now() 而非 Instant.now()
     - 使用 UUID.randomUUID() 產生 event id

### 關鍵學習點
- **State-based Command Method 範例**：
  ```java
  public void delete() {
      require("Not already deleted", () -> !isDeleted);

      // 1. 直接修改狀態
      this.isDeleted = true;

      // 2. 發布事件
      apply(new UserEvents.UserDeleted(...));

      ensure("Marked as deleted", () -> isDeleted());
  }
  ```
- **apply() 正確使用**：
  ```java
  apply(new PlanEvents.PlanRenamed(
      planId,
      newName,
      new HashMap<>(),  // metadata 必須是可變的
      UUID.randomUUID(),
      DateProvider.now()  // 使用 DateProvider
  ));
  ```

---

## MCP 查詢總結（更新）

共完成 9 次 MCP Server 查詢，涵蓋：
1. State-based Aggregate 設計指引
2. Constructor 設計模式
3. Command Methods 實作指引
4. Domain Events 設計
5. Invariants 實作
6. 測試模式
7. Command Methods 四步驟模式詳細指引
8. Idempotent Command Methods Early Exit 模式
9. State-based Aggregate Command Methods Apply 模式

所有查詢結果已記錄完畢，接下來將基於這些設計指引實作 8 個 User Command Methods。

