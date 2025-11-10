# 災害志工數位憑證平台 - 專案進度報告

## 提案簡介

2025 年 9 月花蓮馬太鞍溪堰塞湖突然潰流，造成重大災害與人員傷亡。在這樣的高壓救災情境下，志工的人力登錄、能力驗證、調度分配往往成為瓶頸。為了解決這個問題，我們提出「災害志工數位憑證平台」，利用 Verifiable Credentials (VC) 與 DID 技術，為志工發放可信技能、健康、經驗等數位憑證，並允許物資站／調度處按最小揭露原則只取得所需的欄位。此系統能快速驗證志工能力，提升救災效率，也保障個資不被濫用，適用於災害場景與日常社服活動。

## 構想說明／特色

以花蓮堰塞湖潰流為例，洪峰瞬間來襲、道路斷裂、撤離時間緊迫。當時若要在短時間內從數千名志工中挑適合負重、交通支援、醫療救護等角色人員，傳統人工審核與紙本資格檢查顯得太慢、錯誤率高。

因此我們的系統設計了以下特色：

*   **最小揭露驗證**：志工雖記錄許多屬性（身高、體重、健康狀況、證照、可參與時間等），但在現場驗證時，只揭露物資站所需的「搬運能力」或醫療站所需的「急救證照／血型」等。
*   **動態分派策略**：後端根據志工屬性、距離、可用時間、任務類型自動推薦派遣。
*   **跨平台整合**：志工憑證可加入數位身份錢包，現場出示更方便。
*   **責任追蹤與回饋**：系統會記錄每次出勤、任務完成度

這些創新整合能解決災害現場調度瓶頸、能力確認緩慢、志工資料品質不一致等問題。

## 預期效果

基於花蓮案例，我們預期可在真實救災環境中創造以下效益：

*   **救災效率提升**：資格驗證與調度快速化，能在更短時間內將合適志工派入前線，縮短撤離與物資發放延遲。
*   **人員安全保障**：透過健康資訊、訓練資質驗證，避免未受訓志工進入高危區域引發意外。
*   **隱私保護與信任建立**：志工的敏感資料不被過度揭露，提高參與者接受度與信賴度。
*   **政策與體制優化**：政府與 NGO 可採用此系統整合志工招募、管理與派遣流程，降低行政負擔，提升災害應變能力。
*   **長期志工生態系構建**：志工經歷可累積成可驗證履歷，未來不只在災害中使用，也可應用於社福、教育、公共服務等領域。
*   **示範價值**：作為台灣在災害防治 + 數位身份技術應用的示範，可吸引政府、研究單位、救難組織採用與推廣。

## 已完成功能列表

### **一、基礎建設與核心服務**

*   **Spring Boot 應用程式骨架**: 建立基於 Java 21 的 Spring Boot 專案，並整合 Maven。
*   **Docker 化開發環境**: 使用 `docker-compose` 一鍵啟動 MySQL 和 Redis 服務，並自動化資料庫初始化 (DDL & 假資料)。
*   **資料庫模型**: 建立 `Admin`, `BaseProfile`, `VerifiedUserProfile`, `HumanResourceDemand`, `Worker` 等核心 Entity 和 Repository。
*   **外部 API 整合**: 整合數位憑證皮夾沙盒的發行端 (Issuer) 和驗證端 (Verifier) API。
*   **非同步任務處理**: 建立 `IssuanceTrackingService` 定時任務，追蹤 VC 發行狀態並更新資料庫。
*   **工具與輔助**: 整合 Lombok 簡化程式碼，設定 HikariCP 增強資料庫連線韌性。

### **二、身份驗證與權限管理**

*   **JWT Token 認證系統**: 實現基於 JWT 的無狀態 API 認證機制。
*   **Admin 帳號密碼登入**: 提供傳統帳號密碼登入，獲取 Admin 權限的 JWT Token。
*   **Worker VC 登入**: 
    *   `GET /api/auth/worker/login-request`: 獲取「請出示工作人員證」的 VP QR Code。
    *   `GET /api/auth/worker/login/token/{transactionId}`: 輪詢 VP 驗證狀態，成功後直接回傳 Worker 權限的 JWT Token。

### **三、志工與工作人員管理**

*   **志工註冊流程**: 
    *   `POST /api/qrcode/data`: 接收志工註冊資料，向第三方申請「志工證」，將發行任務存入 Redis。
    *   **定時任務 (`trackVolunteerVcIssuances`)**: 追蹤「志工證」領取狀態，成功後將 `CID` 和 `contact_phone` 存入 `base_profile` 資料表。
*   **工作人員啟用流程 (Admin 操作)**:
    *   `GET /api/workers/enrollment-request`: 獲取「請出示志工證 (姓名/電話)」的 VP QR Code。
    *   `GET /api/workers/enrollment/status/{transactionId}`: 輪詢志工證驗證狀態，成功後**自動建立 `Worker` 紀錄** (包含 `name`, `contactPhone`, `workerId`)。
    *   `POST /api/workers/{workerId}/issue-vc`: 為已登記的 Worker 發行「工作人員證 VC」，將發行任務存入 Redis。
    *   **定時任務 (`trackWorkerVcIssuances`)**: 追蹤「工作人員證」領取狀態，成功後將 `CID` 更新到 `workers` 資料表，並將 Worker 狀態設為 `ACTIVE`。

### **四、人力需求管理**

*   `POST /api/demands`: **公開** API，讓民眾登錄人力需求 (初始狀態 `PENDING_VERIFICATION`)。
*   `GET /api/demands`: **受保護** API，可依狀態查詢人力需求列表。
*   `PUT /api/demands/status`: **受保護** API，更新人力需求狀態 (例如由 `PENDING_VERIFICATION` 改為 `OPEN`)。

## 待完成功能列表

### **一、核心業務邏輯**

*   **志工證 VP 驗證 (獲取完整資料)**: 目前 `GET /api/verifications/volunteer/enrollment-request` 僅用於 Worker 啟用流程中獲取姓名和電話。尚未實作獲取志工完整資料 (如身高、體重、健康狀況、證照等) 的 VP 驗證流程。
*   **任務媒合與推薦系統**: 根據志工屬性、距離、可用時間、任務類型等，自動推薦最適合的任務。
*   **任務指派與志工申請**: 志工申請任務、Admin 指派任務的流程。
*   **任務完成度與責任追蹤**: 記錄志工出勤、任務完成度，並提供回饋機制。

### **二、外部服務整合**

*   **簡訊發送模組**: 將 `IssuanceTrackingService` 中的簡訊發送 `TODO` 替換為實際的簡訊服務串接。
*   **地理編碼 (Geocoding) API**: 整合第三方地圖服務 (如 TGOS 或 Google Maps Geocoding API)，用於驗證地址並獲取精確經緯度。

### **三、管理功能**

*   **Admin 後台介面**: 建立一個管理介面，讓 Admin 可以方便地查看、核實、指派任務，以及管理 Worker。
*   **Worker 權限細化**: 根據 Worker 的角色或授權區域，限制其可操作的任務範圍。

### **四、安全性與錯誤處理**

*   **更完善的錯誤處理**: 針對各種異常情況 (如資源未找到、業務邏輯錯誤) 返回更友善的 HTTP 狀態碼和錯誤訊息。
*   **Admin 密鑰管理**: 將 `JwtTokenProvider` 中的密鑰移至 `application.yml` 或環境變數中。
*   **Access Token 管理**: 將 `RegisterService` 和 `VerificationService` 中的第三方 Access Token 移至 `application.yml` 或環境變數中。

這份報告應該能清晰地呈現專案的現狀和未來的發展方向。