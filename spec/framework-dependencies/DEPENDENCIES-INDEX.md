# Framework Dependencies 索引

本目錄包含 Aggregate 實作時需要的 EZDDD、ezapp-starter、uContract 框架依賴配置和使用指南。

## 📦 快速開始 - Maven 依賴配置

### 主要依賴：ezapp-starter

ezapp-starter 是整合框架，包含了所有 Aggregate 實作所需的類別。

```xml
<dependency>
    <groupId>tw.teddysoft.ezapp</groupId>
    <artifactId>ezapp-starter</artifactId>
    <version>2.0.0</version>
</dependency>
```

**重要提醒：**
- ✅ ezapp-starter 已經包含所有 Aggregate 實作需要的類別
- ❌ 不需要再單獨引入 ezddd-core、ezcqrs、ucontract 等子依賴
- ✅ 所有 import 路徑維持 `tw.teddysoft.ezddd.*`、`tw.teddysoft.ucontract.*`

---

## 📚 文件導覽

### [EZAPP-STARTER-API-REFERENCE.md](EZAPP-STARTER-API-REFERENCE.md)
**ezapp-starter API 參考指南 - Aggregate 實作專用**

- **用途：** Aggregate 實作時需要的核心類別使用手冊
- **包含內容：**
  - Maven 依賴配置
  - AggregateRoot（State-based / Event Sourcing）實作範例
  - ValueObject、Entity 實作範例
  - Domain Events 實作模式
  - Design by Contract (uContract) 使用規則
  - 常見模式與完整範例
- **適合對象：** 需要實作 Aggregate 的使用者

---

### [ezapp-class-index.md](ezapp-class-index.md)
**ezapp-starter 類別索引 - Aggregate 實作專用**

- **用途：** Aggregate 實作時需要的類別 import 路徑索引
- **包含內容：**
  - AggregateRoot、EsAggregateRoot import 路徑
  - ValueObject、Entity import 路徑
  - InternalDomainEvent、ConstructionEvent、DestructionEvent 使用說明
  - DomainEventTypeMapper 使用說明
  - uContract 主要方法與使用規則
  - 完整 import 範例（State-based / Event Sourcing / ValueObject / Events）
- **適合對象：** 需要查找正確 import 路徑的使用者

---

### [ezddd-import-mapping.md](ezddd-import-mapping.md)
**EZDDD Framework Import Mapping Guide - Aggregate 實作專用**

- **用途：** import 路徑對照和常見錯誤修正指南
- **包含內容：**
  - 正確的 Entity Layer import 路徑
  - 常見錯誤 import 路徑對照
  - AggregateRoot、ValueObject、Entity、Domain Events 實作範例
  - uContract 使用範例
  - 快速檢查表
- **適合對象：** 遇到 import 錯誤或不確定正確路徑的使用者

---

## 🎯 使用建議

### 初次實作 Aggregate
1. 閱讀 [EZAPP-STARTER-API-REFERENCE.md](EZAPP-STARTER-API-REFERENCE.md) 了解核心類別用法
2. 配置 Maven 依賴（只需 ezapp-starter）
3. 參考範例開始實作 Aggregate

### 查找 Import 路徑
1. 查閱 [ezapp-class-index.md](ezapp-class-index.md) 找到正確的 import 路徑
2. 如遇錯誤，參考 [ezddd-import-mapping.md](ezddd-import-mapping.md) 的錯誤對照表

### 實作 State-based Aggregate
- 參考 [EZAPP-STARTER-API-REFERENCE.md](EZAPP-STARTER-API-REFERENCE.md) 的 State-based Aggregate 範例
- 使用 `AggregateRoot<ID, Events>`
- 直接修改狀態後發出事件

### 實作 Event Sourcing Aggregate
- 參考 [EZAPP-STARTER-API-REFERENCE.md](EZAPP-STARTER-API-REFERENCE.md) 的 Event Sourcing Aggregate 範例
- 使用 `EsAggregateRoot<ID, Events>`
- 實作 `when(Events event)` 方法處理事件

### 實作 Value Object
- 參考 [ezapp-class-index.md](ezapp-class-index.md) 的 Value Object 範例
- 使用 `record` 並 `implements ValueObject`
- 使用 `Objects.requireNonNull()` 驗證

### 實作 Domain Events
- 參考 [EZAPP-STARTER-API-REFERENCE.md](EZAPP-STARTER-API-REFERENCE.md) 的 Domain Events 範例
- 使用 `sealed interface` 定義所有事件
- 建構事件實作 `ConstructionEvent`
- 解構事件實作 `DestructionEvent`

---

## 📌 重要提醒

### Maven 依賴規則
- ✅ 只需引入 `ezapp-starter:2.0.0`
- ❌ 不要再引入 `ezddd-core`、`ezcqrs`、`ucontract` 等子依賴

### Import 路徑規則
- ✅ 所有 Entity Layer 類別使用 `tw.teddysoft.ezddd.entity.*`
- ✅ uContract 使用 `tw.teddysoft.ucontract.*`
- ❌ 絕對沒有 `tw.teddysoft.ezddd.core.*` 或 `tw.teddysoft.ezddd.domain.*`

### Contract 使用規則
- ✅ **AggregateRoot 及子類別**：使用 `Contract.requireNotNull()` 等方法
- ✅ **ValueObject (record)**：使用 `Objects.requireNonNull()`
- ✅ **Entity**：使用 `Objects.requireNonNull()`
- ✅ **Domain Events (record)**：使用 `Objects.requireNonNull()`

### v2.0.0 重要變更
- ⚠️ uContract 的 `reject()` 在 v2.0.0+ 改名為 `ignore()`
- ✅ v1.x 使用 `reject()`
- ✅ v2.0.0+ 使用 `ignore()`
