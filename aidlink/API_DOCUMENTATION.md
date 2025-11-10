# Aidlink API Documentation

This document provides a summary of all API endpoints in the Aidlink backend.

## 1. 身份驗證 (Authentication)

**Controller:** `AuthenticationController.java`

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `POST` | `/api/auth/login` | **管理員 (Admin) 登入**：提供帳號密碼，成功後回傳 JWT (JSON Web Token) 用於後續請求的身份驗證。 | No |
| `POST` | `/api/auth/logout` | **使用者登出**：主要由前端清除 Token，後端可選擇性地將 Token 加入黑名單。 | Yes |
| `GET` | `/api/auth/worker/login-request` | **取得工作人員登入的 QR Code**：產生一個用於「可驗證憑證 (VP)」的請求，並以 QR Code 的形式回傳，供工作人員 App 掃描登入。 | No |
| `GET` | `/api/auth/worker/login/token/{transactionId}` | **輪詢工作人員登入狀態**：前端在顯示 QR Code 後，會定期呼叫此 API。一旦工作人員掃描並同意提供憑證，此 API 會驗證通過並回傳 JWT，完成登入。 | No |

## 2. 志工註冊與憑證發行 (Volunteer Registration & VC Issuance)

**Controller:** `RegisterController.java`

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `POST` | `/api/qrcode/data` | **建立「志工證」註冊用的 QR Code**：接收使用者提供的註冊資料 (如身分證、姓名等)，並產生一個用於發行「志工證」VC 的 QR Code。 | No |
| `GET` | `/api/issuance/status/{transactionId}` | **輪詢「志工證」的發行狀態**：前端透過此 API，使用 transactionId 來輪詢志工證 VC 的發行狀態 (例如：是否已掃描、是否已領取)。 | No |
| `PUT` | `/api/issuance/status` | **更新「志工證」的發行狀態 (Webhook)**：此 API 通常由 Gala-Chain 的 Webhook 呼叫。當 VC 發行狀態在鏈上有變動時，Gala-Chain 會通知此端點以更新資料庫中的狀態。 | No |

## 3. 可驗證憑證 (Verifiable Presentation)

**Controller:** `VerificationController.java`

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/verifications/volunteer/enrollment-request` | **獲取「啟用新人員」的 QR Code**：產生一個要求使用者出示「志工證」的 VP (可驗證憑證) 請求 QR Code，用於將既有志工註冊為系統的「工作人員」。 | No |
| `GET` | `/api/verifications/result/{transactionId}` | **輪詢 VP 驗證結果**：前端透過交易 ID，輪詢使用者出示 VP 的驗證結果 (例如：是否已掃描、驗證是否成功、以及回傳的資料)。適用於所有 VP 驗證流程。 | No |

## 4. 人力需求 (Human Resource Demands)

**Controller:** `DemandController.java`

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `PUT` | `/api/demands/status` | **更新人力需求的狀態**：更新指定 ID 的人力需求任務的狀態。 | Yes (`ADMIN`, `WORKER`) |
| `GET` | `/api/demands` | **根據狀態獲取人力需求列表**：允許根據一個或多個任務狀態來篩選查詢人力需求列表。如果不提供狀態，則回傳所有需求。 | Yes (`ADMIN`, `WORKER`) |
| `POST` | `/api/demands` | **建立新的人力需求**：由通報人或管理員建立一筆新的人力需求。初始狀態通常為 PENDING_VERIFICATION。 | Yes (`ADMIN`, `WORKER`) |

## 5. 工作人員管理 (Worker Management)

**Controller:** `WorkerController.java`

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/workers/enrollment-request` | **(步驟一) 取得註冊工作人員的 QR Code**：產生一個要求使用者出示「志工證」的 VP 請求 QR Code，用於將志工註冊為系統的「工作人員」。 | Yes (`ADMIN`) |
| `GET` | `/api/workers/enrollment/status/{transactionId}` | **(步驟二) 輪詢註冊狀態並建立工作人員**：前端透過交易 ID，輪詢使用者出示 VP 的驗證結果。驗證成功後，後端會用 VP 裡的資料建立一筆新的 `Worker` 紀錄。 | Yes (`ADMIN`) |
| `POST` | `/{workerId}/issue-vc` | **(步驟三) 為工作人員發行「工作人員證」**：在 Worker 紀錄建立後，呼叫此 API 為該 Worker 發行一張「工作人員證 VC」，這張 VC 將用於工作人員的登入。 | Yes (`ADMIN`) |

## 6. 物資庫存管理 (Inventory Management)

**Controller:** `InventoryController.java`

| Method | Path | Description | Auth Required |
| --- | --- | --- | --- |
| `GET` | `/api/inventory/item-names` | **取得所有物資名稱和單位**：獲取資料庫中所有不重複的物資名稱和其對應的單位，主要用於前端輸入時的自動完成建議。 | Yes (`WORKER`, `ADMIN`) |
| `POST` | `/api/inventory/add` | **新增或更新物資庫存**：如果物資已存在，則增加其庫存數量；如果為新物資，則建立一筆新的物資紀錄。同時可以設定或更新警戒庫存。 | Yes (`WORKER`, `ADMIN`) |
| `GET` | `/api/inventory` | **篩選查詢物資庫存**：可以根據物資名稱、單位、類別等條件來查詢物資列表。 | Yes (`WORKER`, `ADMIN`) |
