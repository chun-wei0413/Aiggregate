# User Aggregate 規格說明

## 目錄結構

```
spec/user/
├── register-user.json      # 註冊使用者 Command
├── change-email.json       # 變更電子郵件 Command
├── change-nickname.json    # 變更暱稱 Command
├── change-password.json    # 變更密碼 Command
├── activate-user.json      # 啟用使用者 Command
├── deactivate-user.json    # 停用使用者 Command
├── login-success.json      # 記錄登入成功 Command
├── login-fail.json         # 記錄登入失敗 Command
├── delete-user.json        # 刪除使用者 Command
└── README.md               # 本說明文件
```

## 規格檔案的目的

此目錄包含 **User Aggregate** 的所有 Command 規格。每個 JSON 檔案定義了一個業務操作，包含：
- 操作的輸入參數
- 前置條件與後置條件
- 產生的領域事件

這些規格檔案作為：
1. **程式碼實作的藍圖** - 開發者依據規格實作 Java 程式碼
2. **測試規格的來源** - 測試人員依據規格撰寫測試案例
3. **團隊溝通的文檔** - 清楚定義業務操作的行為

## Command JSON 檔案結構

每個 Command 的 JSON 檔案結構如下：

```json
{
    "command": "Command 名稱",
    "behavior": "業務行為描述",

    "input": [
        {
            "name": "參數名稱",
            "type": "參數型別",
            "note": "參數說明"
        }
    ],

    "aggregate": "操作的聚合根名稱",
    "aggregateId": "聚合根識別碼欄位",
    "method": "對應的 aggregate 方法名稱",
    "domainEvent": "產生的領域事件名稱",

    "methodPreconditions": [
        {
            "rule": "前置條件規則名稱",
            "description": "前置條件說明",
            "fields": ["檢查的欄位"],
            "validation": "驗證邏輯"
        }
    ],

    "methodPostconditions": [
        {
            "rule": "後置條件規則名稱",
            "description": "後置條件說明",
            "validation": "驗證邏輯"
        }
    ],

    "domainEvents": [
        {
            "name": "事件完整名稱",
            "description": "事件說明",
            "attributes": [
                {
                    "name": "屬性名稱",
                    "type": "屬性型別"
                }
            ]
        }
    ],

    "tests": [
        {
            "scenario": "測試情境描述",
            "given": ["初始條件1", "初始條件2"],
            "when": ["執行的動作"],
            "then": ["預期結果1", "預期結果2"],
            "testMethod": "對應的測試方法名稱",
            "note": "額外說明（可選）"
        }
    ],

    "notes": ["其他說明事項"]
}
```

## 欄位說明

### 基本資訊
- **command**: Command 的名稱（通常使用 PascalCase）
- **behavior**: 此 Command 的業務行為描述
- **aggregate**: 操作的聚合根（User）
- **aggregateId**: 聚合根的識別碼欄位名稱
- **method**: 對應 User.java 中的方法名稱

### 輸入參數 (input)
- **嚴格對應** User.java 方法的參數順序與型別
- 每個參數包含 `name`、`type`、`note`
- 如果方法無參數，則為空陣列 `[]`

### 前置條件 (methodPreconditions)
對應程式碼中的 `require()` 和 `requireNotNull()`
- **rule**: 前置條件的規則名稱
- **description**: 規則的詳細說明
- **fields**: 需要檢查的欄位（可選）
- **validation**: 驗證邏輯的描述（可選）

### 後置條件 (methodPostconditions)
對應程式碼中的 `ensure()`
- **rule**: 後置條件的規則名稱
- **description**: 規則的詳細說明
- **validation**: 驗證邏輯的描述

### 領域事件 (domainEvents)
- **name**: 事件的完整名稱（含 namespace，如 `UserEvents.EmailChanged`）
- **description**: 事件的業務含義
- **attributes**: 事件包含的所有屬性及其型別

### 測試規格 (tests)
使用 BDD (Behavior-Driven Development) 格式定義測試案例
- **scenario**: 測試情境的描述（英文或中文皆可）
- **given**: 初始條件陣列，描述測試前的狀態
- **when**: 執行的動作陣列，描述觸發的操作
- **then**: 預期結果陣列，描述應該發生的事情
- **testMethod**: 對應的 JUnit 測試方法名稱（使用 snake_case）
- **note**: 額外的說明或備註（可選）

## User Aggregate 概覽

### 聚合根屬性
User Aggregate 包含以下核心屬性：
- `userId` (String) - 使用者唯一識別碼
- `username` (String) - 登入名稱
- `password` (String) - 密碼
- `email` (String) - 電子郵件
- `nickname` (String) - 暱稱
- `role` (Role) - 角色（Manager 或 User）
- `isActivated` (boolean) - 是否已啟用
- `isDeleted` (boolean) - 是否已刪除

### 支援的 Commands

| Command | 方法 | 說明 |
|---------|------|------|
| RegisterUser | User 建構函數 | 註冊新使用者 |
| ChangeEmail | changeEmail() | 變更電子郵件 |
| ChangeNickname | changeNickname() | 變更暱稱 |
| ChangePassword | changePassword() | 變更密碼 |
| ActivateUser | activate() | 啟用使用者帳號 |
| DeactivateUser | deactivate() | 停用使用者帳號 |
| LoginSuccess | loginSuccess() | 記錄登入成功 |
| LoginFail | loginFail() | 記錄登入失敗 |
| DeleteUser | markAsDeleted() | 標記使用者為已刪除 |

### 領域事件清單

| 事件 | 類型 | 觸發時機 |
|------|------|----------|
| UserEvents.UserRegistered | ConstructionEvent | 註冊新使用者時 |
| UserEvents.EmailChanged | DomainEvent | 變更電子郵件時 |
| UserEvents.NicknameChanged | DomainEvent | 變更暱稱時 |
| UserEvents.PasswordChanged | DomainEvent | 變更密碼時 |
| UserEvents.UserActivated | DomainEvent | 啟用帳號時 |
| UserEvents.Unregistered | DomainEvent | 停用帳號時 |
| UserEvents.UserLoggedIn | DomainEvent | 登入成功時 |
| UserEvents.UserLoggedInFail | DomainEvent | 登入失敗時 |
| UserEvents.UserDeleted | DestructionEvent | 刪除使用者時 |

### 列舉型別

**Role** - 使用者角色
- `Manager` - 管理者
- `User` - 一般使用者

### 不變條件 (Invariants)

User Aggregate 必須始終滿足以下條件（對應 `ensureInvariant()` 方法）：
1. 使用者不可被標記為已刪除 (isDeleted = false)
2. CATEGORY 必須為 'User'
3. User state 不可為 null
4. User Id 不可為 null
5. Username 不可為 null
6. Password 不可為 null
7. Email 不可為 null
8. Nickname 不可為 null
9. Role 不可為 null

## 測試規格

### 測試案例總覽

每個 Command 都包含完整的測試規格，使用 BDD 格式定義測試案例。

| Command | 測試數量 | 涵蓋範圍 |
|---------|---------|---------|
| **RegisterUser** | 7 個 | 成功註冊 + 6 個必填欄位的 null 檢查 |
| **ChangeEmail** | 4 個 | 成功變更 + null/空字串檢查 + invariant 違反 |
| **ChangeNickname** | 5 個 | 成功變更 + null/空字串檢查 + 相同值優化 + invariant 違反 |
| **ChangePassword** | 4 個 | 成功變更 + null/空字串檢查 + invariant 違反 |
| **ActivateUser** | 4 個 | 成功啟用 + 冪等性 + null 檢查 + invariant 違反 |
| **DeactivateUser** | 4 個 | 成功停用 + 冪等性 + null 檢查 + invariant 違反 |
| **LoginSuccess** | 4 個 | 成功記錄 + 多次記錄 + 停用使用者 + invariant 違反 |
| **LoginFail** | 4 個 | 成功記錄 + 多次記錄 + 停用使用者 + invariant 違反 |
| **DeleteUser** | 4 個 | 成功刪除 + null 檢查 + 重複刪除 + 獨立狀態 |

**總計**: 40 個測試案例，涵蓋所有 Command 的正常流程、異常流程和邊界條件。

### 測試類型說明

測試規格涵蓋以下測試類型：

1. **Happy Path（正常流程）**
   - 測試 Command 在正常情況下的行為
   - 驗證狀態變更和領域事件產生
   - 例如：成功註冊使用者、成功變更電子郵件

2. **Precondition Violations（前置條件違反）**
   - 測試參數驗證（null 檢查、空字串檢查）
   - 驗證拋出正確的 PreconditionException
   - 例如：使用 null 參數呼叫 changeEmail

3. **Invariant Violations（不變條件違反）**
   - 測試 Aggregate 不變條件的保護
   - 驗證已刪除使用者無法執行變更操作
   - 驗證拋出 ClassInvariantViolationException

4. **Idempotency（冪等性）**
   - 測試重複執行相同操作的行為
   - 例如：重複啟用已啟用的使用者不會產生事件
   - 適用於 activate、deactivate、changeNickname

5. **Edge Cases（邊界情況）**
   - 測試特殊情境和邊界條件
   - 例如：刪除和啟用狀態的獨立性
   - 例如：登入記錄操作不檢查啟用狀態

### 測試結構範例

```json
{
    "scenario": "Successfully change user's email address",
    "given": [
        "一個已註冊的使用者",
        "使用者的電子郵件為 'ezKanban@gmail.com'"
    ],
    "when": [
        "呼叫 changeEmail('newEmail@example.com')"
    ],
    "then": [
        "使用者的電子郵件變更為 'newEmail@example.com'",
        "產生一個 EmailChanged 領域事件",
        "EmailChanged 事件包含 userId 和新的 email",
        "只有 email 欄位被修改，其他欄位維持不變"
    ],
    "testMethod": "change_a_user_email"
}
```

### 測試實作指南

1. **Given（初始條件）**
   - 建立測試所需的 User 物件
   - 設定初始狀態（例如：啟用/停用、已刪除）
   - 準備測試資料

2. **When（執行動作）**
   - 呼叫 Command 對應的方法
   - 使用規格中定義的參數

3. **Then（驗證結果）**
   - 使用 assertEquals、assertTrue、assertFalse 驗證狀態
   - 驗證領域事件的產生和內容
   - 對於異常情況，使用 assertThrows 驗證例外類型和訊息

4. **測試方法命名**
   - 使用 snake_case（符合 JUnit 慣例）
   - 方法名稱應清楚描述測試內容
   - 例如：`change_a_user_email`、`activate_already_activated_user_does_nothing`

## 使用指南

### 1. 實作新的 Command
1. 確認業務需求並定義 Command 名稱
2. 創建新的 JSON 檔案（如 `new-command.json`）
3. 定義 input（必須對應 Java 方法參數）
4. 定義 methodPreconditions（對應 require/requireNotNull）
5. 定義 methodPostconditions（對應 ensure）
6. 定義 domainEvents（定義會產生的領域事件）
7. 實作對應的 Java 程式碼

### 2. 修改現有 Command
1. 更新對應的 Command JSON 規格
2. 同步修改 Java 程式碼
3. 確保 input 參數順序與型別一致
4. 更新測試案例

### 3. 查閱 Command 規格
- **瞭解操作**: 閱讀 `behavior` 和 `domainEvent`
- **實作方法**: 查看 `method`、`input`、preconditions 和 postconditions
- **測試驗證**: 根據 `tests` 欄位撰寫測試案例

### 4. 撰寫測試案例
1. 閱讀 Command JSON 中的 `tests` 欄位
2. 根據 BDD 格式（Given-When-Then）實作測試
3. 確保涵蓋所有測試情境（正常流程、異常流程、邊界條件）
4. 驗證領域事件的產生和內容
5. 測試方法名稱對應 `testMethod` 欄位

## 規格與程式碼的對應關係

| 規格欄位 | 程式碼對應 |
|---------|-----------|
| command | Command 類別或方法名稱 |
| input | 方法參數列表 |
| method | User.java 中的方法 |
| methodPreconditions | `require()`, `requireNotNull()` |
| methodPostconditions | `ensure()`, `ensureAssignable()` |
| domainEvents | UserEvents.java 中的 record |
| tests | UserTest.java 中的測試方法 |
| invariants | `ensureInvariant()` 方法 |

## 設計原則

1. **與程式碼同步**: JSON 規格必須與實際 Java 程式碼保持一致
2. **Design by Contract**: 明確定義前置條件、後置條件和不變條件
3. **Event Sourcing**: 清楚記錄每個操作產生的領域事件
4. **Command 獨立性**: 每個 Command JSON 可獨立閱讀與理解
5. **參數順序一致**: input 參數順序必須與 Java 方法參數順序完全一致

## 參考資料

- **Java 實作**: `account/src/main/java/ntut/csie/sslab/accounts/user/entity/User.java`
- **領域事件定義**: `account/src/main/java/ntut/csie/sslab/accounts/user/entity/UserEvents.java`
- **測試規格**: `account/src/test/java/ntut/csie/sslab/accounts/user/entity/UserTest.java`

## 注意事項

1. **不要在 JSON 中提及 Behavior 或 DCI 概念** - 這些是實作細節，規格應該專注在業務邏輯
2. **input 參數必須按順序** - 嚴格對應 User.java 方法的參數順序
3. **Command 不定義 repository** - Repository 屬於基礎設施層，不在 Command 規格範圍
4. **Command 不定義 output** - Aggregate command 皆返回 void
5. **已刪除的使用者不可進行變更操作** - 會違反 aggregate invariant
