# spec/.ai 目錄清理記錄

## 清理日期
2026-01-02

## 清理目的
只保留 Aggregate 相關的內容和框架 API 參考，移除其他與 Use Case、Repository、Testing、架構等不相關的實作細節。專注於 ezapp 和 ezddd 框架的 import 資訊，移除 Spring、Jakarta 等第三方框架的配置範例。

---

## 已刪除的檔案

### 1. CODE-TEMPLATES.md
**原因**：通用程式碼模板
**內容**：包含 Service、Repository、Projection、Mapper 等模板
**刪除理由**：大部分內容是 Use Case Service、Repository、Query 等非 Aggregate 相關的模板

### 2. COMMON-MISTAKES-GUIDE.md
**原因**：通用錯誤指南
**內容**：涵蓋編譯錯誤、測試錯誤、Spring Boot 錯誤、JPA 錯誤等
**刪除理由**：內容包含大量與 Aggregate 無關的錯誤（Repository 配置、Spring Bean 創建、JPA 映射、Message Bus 配置等）

---

## 已清理內容的檔案

### 1. anti-patterns.md → Aggregate 反模式
**保留內容**：
- ✅ Anemic Domain Model（貧血領域模型）
- ✅ 過大的 Aggregate
- ✅ 使用 addDomainEvent() 而非 apply()
- ✅ 不使用 DateProvider 產生時間戳記
- ✅ 測試失敗時直接修改 Aggregate 測試規格

**移除內容**：
- ❌ 應用層反模式（Use Case 中包含業務邏輯、跨 Aggregate 事務）
- ❌ 持久化層反模式（Lazy Loading、Repository 自定義查詢方法、Repository 包含業務邏輯）
- ❌ 測試反模式（InMemoryRepository 實現、測試實現細節、過度 Mock、使用舊版 MessageBus）
- ❌ 架構反模式（跳過架構層次）
- ❌ 效能反模式（N+1 查詢問題、過度使用 Event Sourcing）

**移除理由**：這些內容與 Aggregate 設計和實作無關，屬於應用層、基礎設施層、測試設置等範疇

### 2. best-practices.md → Aggregate 最佳實踐
**保留內容**：
- ✅ 小而聚焦的 Aggregate
- ✅ 豐富的 Value Object
- ✅ 明確的領域事件
- ✅ 使用 apply() 發布事件
- ✅ 使用 DateProvider 產生時間戳記
- ✅ Command Method 模式
- ✅ reject vs require 的正確使用
- ✅ 確保 Invariant 實作
- ✅ 正確使用 Objects.equals() 處理 nullable fields
- ✅ Lambda 重構為 Private Method 規則

**移除內容**：
- ❌ 應用層最佳實踐（薄的 Use Case 層、清晰的輸入輸出 DTO、使用 Reactor 處理跨 Aggregate 操作）
- ❌ 測試最佳實踐（BDD 風格的測試、使用 Test Data Builder）
- ❌ 持久化最佳實踐（嚴格遵守 Repository 限制規則、明確的數據映射、使用 Projection 優化查詢）
- ❌ 架構最佳實踐（依賴注入使用建構子、統一的錯誤處理）
- ❌ 效能最佳實踐（合理使用快取、批量操作優化）
- ❌ 開發流程最佳實踐（遵循 TDD 循環、持續更新文檔、ezSpec 測試規格保護、Code Review 檢查清單）

**移除理由**：這些內容屬於應用層、基礎設施層、測試策略、開發流程等範疇，不是 Aggregate 核心設計原則

### 3. ezapp-class-index.md → 移除 Spring 配置範例
**保留內容**：
- ✅ 所有 ezapp 和 ezddd 框架的 import 路徑
- ✅ 框架類別索引和版本變更說明

**移除內容**：
- ❌ Spring Configuration 範例（@Configuration, @Bean, @Profile）
- ❌ InMemory Repository 配置範例中的 Spring 註解
- ❌ jakarta.persistence 相關說明

**移除理由**：只需要純粹的 ezapp/ezddd import 資訊，Spring 配置屬於基礎設施層實作細節

### 4. EZAPP-STARTER-API-REFERENCE.md → 移除第三方框架配置
**保留內容**：
- ✅ ezapp/ezddd 框架的完整 API 參考
- ✅ Aggregate、Value Object、Entity 實作範例
- ✅ Contract 使用規則
- ✅ DateProvider 範例（專案自訂類別）

**移除內容**：
- ❌ Controller 使用說明（Spring MVC）
- ❌ Use Case Service 實作範例
- ❌ Repository 配置範例（包含 @Configuration, @Bean, @Profile）
- ❌ Reactor 實作範例（包含 @Component）
- ❌ Spring Configuration 類別（@EnableJpaRepositories, @EntityScan）
- ❌ Inquiry Pattern JPA 實作範例（@Repository, @PersistenceContext）
- ❌ 使用建議章節

**移除理由**：這些都是 Spring 框架的配置細節，與 ezapp/ezddd 核心 API 無關

---

## 保留的檔案

以下檔案完整保留：

### 框架參考文件
1. **ezapp-class-index.md** - ezapp-starter 框架類別索引
2. **EZAPP-STARTER-API-REFERENCE.md** - ezapp-starter 2.0.0 完整 API 參考
3. **EZDDD-FRAMEWORK-REFERENCE.md** - EZDDD 框架總體參考
4. **ezddd-import-mapping.md** - EZDDD 框架 import 路徑對照表

### Aggregate 核心文件
5. **aggregate-contract-example.md** - Aggregate 使用 Contract 的範例
6. **AGGREGATE-IMPLEMENTATION-CHECKLIST.md** - Aggregate 實作檢查清單
7. **aggregate-README.md** - Aggregate 說明文件
8. **AGGREGATE-ROOT-GUIDE.md** - AggregateRoot 繼承與使用指南（新增）
9. **aggregate-standards.md** - Aggregate 編碼標準
10. **aggregate-test-generation-prompt.md** - Aggregate 測試生成提示
11. **anti-patterns.md** - Aggregate 反模式（已清理）
12. **best-practices.md** - Aggregate 最佳實踐（已清理）

### Contract 相關文件
13. **ucontract-detailed-examples.md** - uContract 在 Aggregate 中的詳細範例
14. **UCONTRACT-GUIDE.md** - uContract 進階功能指南（專為 Aggregate 設計）

### 範例程式碼
15. **Plan.java** - Plan Aggregate 範例
16. **PlanEvents.java** - Plan 領域事件範例
17. **PlanId.java** - Plan ID 值物件範例
18. **Project.java** - Project Entity 範例
19. **ProjectId.java** - Project ID 值物件範例
20. **ProjectName.java** - ProjectName 值物件範例

---

## 清理前後對照

### 清理前（19 個檔案）
```
aggregate-contract-example.md
AGGREGATE-IMPLEMENTATION-CHECKLIST.md
aggregate-README.md
AGGREGATE-ROOT-GUIDE.md          [新增]
aggregate-standards.md
aggregate-test-generation-prompt.md
anti-patterns.md                  [已清理]
best-practices.md                 [已清理]
CODE-TEMPLATES.md                 [已刪除]
COMMON-MISTAKES-GUIDE.md          [已刪除]
ezapp-class-index.md
EZAPP-STARTER-API-REFERENCE.md
EZDDD-FRAMEWORK-REFERENCE.md
ezddd-import-mapping.md
Plan.java
PlanEvents.java
PlanId.java
Project.java
ProjectId.java
ProjectName.java
ucontract-detailed-examples.md
UCONTRACT-GUIDE.md
```

### 清理後（19 個檔案 + 1 記錄檔）
```
aggregate-contract-example.md
AGGREGATE-IMPLEMENTATION-CHECKLIST.md
aggregate-README.md
AGGREGATE-ROOT-GUIDE.md
aggregate-standards.md
aggregate-test-generation-prompt.md
anti-patterns.md
best-practices.md
CLEANUP-RECORD.md                 [本檔案]
ezapp-class-index.md              [保留]
EZAPP-STARTER-API-REFERENCE.md    [保留]
EZDDD-FRAMEWORK-REFERENCE.md      [保留]
ezddd-import-mapping.md           [保留]
Plan.java
PlanEvents.java
PlanId.java
Project.java
ProjectId.java
ProjectName.java
ucontract-detailed-examples.md
UCONTRACT-GUIDE.md
```

---

## 總結

### 清理統計
- **完全刪除**：2 個檔案（CODE-TEMPLATES.md, COMMON-MISTAKES-GUIDE.md）
- **清理內容**：4 個檔案
  - anti-patterns.md：只保留 Aggregate 相關反模式
  - best-practices.md：只保留 Aggregate 相關最佳實踐
  - ezapp-class-index.md：移除 Spring 配置範例
  - EZAPP-STARTER-API-REFERENCE.md：移除第三方框架配置
- **保留不變**：16 個檔案
- **新增**：1 個檔案（AGGREGATE-ROOT-GUIDE.md）+ 本記錄檔

### 清理後的檔案結構
清理後的 `spec/.ai` 目錄包含：
1. **框架參考文件**（4 個檔案）- 提供框架 API 和 import 路徑參考
2. **Aggregate 設計與實作指南**（8 個檔案）- 專注於 Aggregate 相關內容
3. **Contract 使用指南**（2 個檔案）- uContract 在 Aggregate 中的使用
4. **範例程式碼**（6 個 Java 檔案）- Plan Aggregate 完整範例
5. **本次清理記錄**（1 個檔案）

### 保留原則
保留與以下主題相關的內容：
- **框架 API 參考**：ezapp 和 ezddd 框架的純粹 import 路徑（不含第三方框架配置）
- **Aggregate 設計原則**
- **Aggregate 實作模式**
- **Domain Event 設計**
- **Value Object 設計**
- **Entity 設計**
- **Contract (Design by Contract)** 在 Aggregate 中的使用
- **Aggregate 測試規格**
- **AggregateRoot 繼承與使用**
- **DateProvider** 專案自訂類別範例

### 移除原則
移除以下範疇的內容：
- **完全移除**：
  - Use Case / Application Service 實作模板
  - Repository / Persistence 實作模板
  - Projection / Query Service 實作細節
  - Testing Infrastructure 詳細設定
  - 通用錯誤排除（非 Aggregate 相關）

- **從框架參考檔案中移除**：
  - Spring 框架配置（@Configuration, @Bean, @Profile, @Component）
  - JPA 配置（@EnableJpaRepositories, @EntityScan, @Repository, @PersistenceContext）
  - Jakarta 相關說明
  - 任何第三方框架的配置範例
