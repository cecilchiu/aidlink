-- 使用目標資料庫
USE aidlink;
SET NAMES 'utf8mb4';

-- 刪除現有資料表 (如果存在)，以確保結構更新
DROP TABLE IF EXISTS `inventory_items`;
DROP TABLE IF EXISTS `admins`;
DROP TABLE IF EXISTS `workers`;
DROP TABLE IF EXISTS `human_resource_demand`;
DROP TABLE IF EXISTS `verified_user_profile`;
DROP TABLE IF EXISTS `base_profile`;

-- 1. base_profile (志工基礎資料與憑證連結)
CREATE TABLE `base_profile` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '自動增長的主鍵',
    cid VARCHAR(255) NOT NULL UNIQUE COMMENT '憑證的唯一識別碼 (Credential ID)。用於與 VC 服務連結。',
    contact_phone VARCHAR(20) NOT NULL COMMENT '聯絡電話。',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() COMMENT '建立時間。',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '最後更新時間。'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='志工基礎資料與憑證連結';

-- 2. verified_user_profile (使用者自主揭露的已驗證資料)
CREATE TABLE `verified_user_profile` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '自動增長的主鍵',
    base_profile_id BIGINT UNIQUE NOT NULL COMMENT '連結到 base_profile 的 ID',
    national_id_no VARCHAR(20) NOT NULL UNIQUE COMMENT '身分證字號',
    name VARCHAR(100) NULL COMMENT '姓名',
    roc_birthday VARCHAR(10) NULL COMMENT '民國出生年月日 (例如: 080/01/01)',
    registered_address VARCHAR(255) NULL COMMENT '戶籍地址',
    contact_phone VARCHAR(20) NULL COMMENT '聯絡電話 (可選填)',
    blood_type VARCHAR(5) NULL COMMENT '血型',
    professional_license VARCHAR(32) NULL COMMENT '持有證照(ENUM)',
    driver_license VARCHAR(32) NULL COMMENT '持有駕照(ENUM)',
    special_skill VARCHAR(54) NULL COMMENT '特殊技能(free text)',
    effort_level VARCHAR(50) NOT NULL COMMENT '體力等級 (輕度, 中度, 高度)。',
    language VARCHAR(32) NULL COMMENT '精通語種(ENUM)',
    emergency_contact VARCHAR(50) NOT NULL COMMENT '緊急聯絡人',
    emergency_contact_phone VARCHAR(50) NOT NULL COMMENT '緊急聯絡人電話',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() COMMENT '建立時間。',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '最後更新時間。',
    FOREIGN KEY (base_profile_id) REFERENCES base_profile(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='使用者自主揭露的已驗證資料';

-- 3. human_resource_demand (人力需求登錄表)
CREATE TABLE `human_resource_demand` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '自動增長的主鍵。',
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_VERIFICATION' COMMENT '任務狀態 (待核實, 開放中, 進行中, 已完成, 已取消)。',
    title VARCHAR(255) NOT NULL COMMENT '事件標題。',
    description TEXT NULL COMMENT '詳細需求描述。',
    address VARCHAR(255) NOT NULL COMMENT '任務地點的文字地址。',
    longitude DECIMAL(10, 7) NOT NULL COMMENT '地理經度，用於智慧調度和地圖展示。',
    latitude DECIMAL(10, 7) NOT NULL COMMENT '地理緯度，用於智慧調度和地圖展示。',
    category VARCHAR(50) NOT NULL COMMENT '需求類型 (搬運, 急救, 交通 等)。',
    people_needed INT NOT NULL DEFAULT 1 COMMENT '需求人數。',
    current_people INT NOT NULL DEFAULT 0 COMMENT '當前支援人數',
    effort_level VARCHAR(50) NOT NULL COMMENT '體力等級 (輕度, 中度, 高度)。',
    professional_license VARCHAR(32) NULL COMMENT '所需證照(ENUM)',
    driver_license VARCHAR(32) NULL COMMENT '所需駕照(ENUM)',
    skills VARCHAR(255) NULL COMMENT '特殊技能需求 (以逗號分隔)。',
    language VARCHAR(32) NULL COMMENT '所需語種(ENUM)',
    start_time DATETIME NOT NULL COMMENT '預計開始時間。',
    end_time DATETIME NOT NULL COMMENT '預計結束時間。',
    contact_person VARCHAR(100) NOT NULL COMMENT '通報人名稱。',
    contact_phone VARCHAR(20) NOT NULL COMMENT '通報人電話。',
    is_site_safe BOOLEAN NOT NULL DEFAULT TRUE COMMENT '現場是否安全 (風險評估)。',
    safety_notes VARCHAR(255) NULL COMMENT '安全說明或注意事項。',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() COMMENT '建立時間。',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '最後更新時間。',
    INDEX idx_status (status),
    INDEX idx_location (longitude, latitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='人力需求登錄表';

-- 4. workers (工作人員帳號表 - 現場調度人員)
CREATE TABLE `workers` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '系統內部 ID。',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    contact_phone VARCHAR(50) NOT NULL COMMENT '聯絡電話',
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_VC_ISSUANCE' COMMENT '工作人員狀態 (待發證, 啟用, 停用)。',
    worker_vc_transaction_id VARCHAR(255) NULL COMMENT '工作人員證 VC 的發行交易 ID (用於追蹤發證進度)。',
    worker_vc_cid VARCHAR(255) NULL COMMENT '工作人員證 VC 的 CID (用於 Worker 掃碼登入)。',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() COMMENT '建立時間。',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '最後更新時間。'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工作人員帳號表 (現場調度人員)';

-- 5. admins (管理員帳號表 - 系統管理員)
CREATE TABLE `admins` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '自動增長的主鍵。',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '管理員登入帳號。',
    password VARCHAR(100) NOT NULL COMMENT '密碼雜湊值 (應使用 bcrypt 等安全雜湊演算法)。',
    role VARCHAR(50) NOT NULL DEFAULT 'ROLE_ADMIN' COMMENT '角色權限。',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() COMMENT '建立時間。',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '最後更新時間。'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理員帳號表 (系統管理員)';

-- 6. inventory_items (物資品項清單)
CREATE TABLE `inventory_items` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '自動增長的主鍵。',
    category VARCHAR(50) NOT NULL COMMENT '物資類別 (ENUM 對應: MEDICAL_SUPPLIES, DISASTER_TOOLS)',
    item_name VARCHAR(50) NOT NULL UNIQUE COMMENT '物品名稱',
    unit VARCHAR(20) NOT NULL COMMENT '單位',
    current_stock INT NOT NULL DEFAULT 0 COMMENT '目前庫存數 - **注意: 若為多站點系統，此處應是總庫存或移除此欄位，改由 station_inventory 統計**',
    critical_stock INT NOT NULL DEFAULT 0 COMMENT '物資警戒線',
    notes VARCHAR(255) NULL COMMENT '註記',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() COMMENT '建立時間。',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP() COMMENT '最後更新時間。',
    INDEX idx_category (category)
) COMMENT='物資品項清單';


-- 插入一筆預設的管理員帳號 (帳號: admin, 密碼: password)
-- 密碼是經過 BCrypt 加密的 "password" 字串
INSERT INTO `admins` (`username`, `password`, `role`) VALUES ('admin', '$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6', 'ROLE_ADMIN');

-- 新增五筆人力需求的假資料
INSERT INTO `human_resource_demand` (`status`, `title`, `description`, `address`, `longitude`, `latitude`, `category`, `people_needed`, `effort_level`, `professional_license`, `driver_license`, `language`, `skills`, `start_time`, `end_time`, `contact_person`, `contact_phone`, `is_site_safe`, `safety_notes`, `current_people`) VALUES
('PENDING_VERIFICATION', '疑似鄰里淹水，請求協助堆沙包', '我們社區後方的排水溝堵塞，大雨後水淹到腳踝，需要志工協助堆沙包以防水淹進家裡。', '某市某區平安里1鄰安康路100號', 121.5150, 25.0470, 'ENVIRONMENTAL_CLEANUP', 5, 'MEDIUM','1,2', '1,2', '1,2', NULL, '2025-10-08T09:00:00', '2025-10-09T09:00:00', '林小姐', '0911222333', TRUE, '請自備雨鞋', 1),
('OPEN', '大型避難所需要物資整理與發放', '因應地震開設的臨時避難所，湧入大量物資，急需志工協助分類、登記、並發放給有需要的民眾。需要有醫療背景的志工設立簡易救護站。', '某市某區體育館 (大愛路一段1號)', 121.5645, 25.0340, 'MATERIAL_HANDLING', 10, 'LIGHT', '2,3', '1,3', '1,3', 'MEDICAL_BACKGROUND,PET_CARE', '2025-10-09T10:00:00', '2025-10-10T09:00:00', '社會局王主任', '0922333444', TRUE, '現場人多，請注意個人物品', 2),
('OPEN', '協助獨居長者清理倒塌的圍牆磚塊', '一位獨居長者家中的圍牆因土石流倒塌，需要志工協助將散落的磚塊搬運到指定地點，每塊磚頭約5公斤，總量多。', '某市某區山腳里長壽路88巷3號', 121.5330, 25.0110, 'ENVIRONMENTAL_CLEANUP', 4, 'HEAVY', '1,3', '3,2', '1,4', NULL, '2025-10-10T14:00:00', '2025-10-11T09:00:00', '里長伯', '0933444555', FALSE, '部分路段濕滑，且有碎石，務必穿戴防滑鞋和手套', 1),
('IN_PROGRESS', '寵物臨時收容所需要餵食與清潔', '收容中心因本次災害收容了大量走失的貓狗，需要有經驗的志工協助餵食、清潔籠舍以及安撫動物情緒。', '某市某區流浪動物之家 (仁愛路二段2號)', 121.5220, 25.0380, 'PET_RESCUE', 3, 'MEDIUM', '1,2', '1,2', '2,3','PET_CARE', '2025-10-11T09:30:00', '2025-10-12T09:00:00', '張獸醫', '0955666777', TRUE, '請勿隨意觸摸不熟悉的動物', 2),
('COMPLETED', '協助清理路樹，恢復交通', '社區主要幹道上有路樹倒塌，阻礙交通，現已切割完畢，需要志工協助將樹枝與樹葉搬運至回收車上。', '某市某區中央路三段與民主路口', 121.4550, 25.0550, 'ENVIRONMENTAL_CLEANUP', 8, 'MEDIUM', '4', '2', '1', NULL, '2025-10-07T13:00:00', '2025-10-13T09:00:00', '環保局陳隊長', '0966777888', TRUE, '任務已完成', 1);

-- 插入 base_profile 假資料 (用於連結 verified_user_profile 和 workers)
INSERT INTO `base_profile` (`cid`, `contact_phone`) VALUES
('did:example:12345', '0987654321'),
('did:example:67890', '0912345679');

-- 插入 verified_user_profile 假資料
INSERT INTO `verified_user_profile` (`base_profile_id`, `national_id_no`, `name`, `roc_birthday`, `registered_address`, `contact_phone`, `blood_type`, `professional_license`, `driver_license`, `special_skill`, `effort_level`, `language`, `emergency_contact`, `emergency_contact_phone`) VALUES
(1, 'A123456789', '王小明', '080/01/01', '台北市信義區', '0922222222', 'A+', 'FIRST_AID', 'CAR', '無人機操作', 'MEDIUM', 'CHINESE', '王媽媽', '0911111111'),
(2, 'B987654321', '李大華', '085/05/05', '高雄市苓雅區', '0911111111', 'B-', 'HEAVY_EQUIPMENT', 'TRUCK', '潛水', 'HEAVY', 'ENGLISH', '李爸爸', '0922222222');

-- 插入 workers 假資料
INSERT INTO `workers` (`name`, `contact_phone`, `status`, `worker_vc_transaction_id`, `worker_vc_cid`)
VALUES
('小明', '0911111111', 'ACTIVE', 'worker-tx-id-1', 'worker-cid-1'),
('小美', '0911111112', 'ACTIVE', 'worker-tx-id-2', 'worker-cid-2');

-- 插入 inventory_items 
INSERT INTO `inventory_items` (`category`, `item_name`, `unit`, `current_stock`, `critical_stock`, `notes`) VALUES
('MEDICAL_SUPPLIES', '繃帶', '卷', 100, 20, '標準急救繃帶'),
('MEDICAL_SUPPLIES', '酒精棉片', '包', 200, 50, '75%酒精'),
('DISASTER_TOOLS', '鏟子', '把', 50, 10, '標準救災用鏟'),
('DISASTER_TOOLS', '手套', '雙', 150, 30, '防滑耐磨手套'),
('MEDICAL_SUPPLIES', 'OK繃', '盒', 300, 100, '防水OK繃'),
('DISASTER_TOOLS', '手電筒', '支', 70, 15, 'LED強光手電筒'),
('MEDICAL_SUPPLIES', '生理食鹽水', '瓶', 80, 10, '500ml'),
('DISASTER_TOOLS', '安全帽', '頂', 40, 5, '工程用安全帽');

INSERT INTO `expect_inventory_items` 
(`item_name`, `notes`, `status`, `unit`) 
VALUES 
(
  '無線電對講機 (50W)', 
  '需支援 DMR 標準，至少 50 公里通訊範圍。用於搜救隊伍。', 
  'PENDING', 
  '台'
),
(
  '成人急救包 (標準)', 
  '已確認供應商與數量，等待入庫。', 
  'FULFILLED', 
  '組'
),
(
  '大型發電機 (柴油)', 
  '因燃油供應限制，此需求已取消，改為電池備援系統。', 
  'CANCELLED', 
  '具'
);

CREATE TABLE `volunteer_task_participation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主鍵ID',
  `verified_user_profile_id` bigint NOT NULL COMMENT '志工資料表ID',
  `human_resource_demand_id` bigint NOT NULL COMMENT '志工任務需求表ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '報名或建立時間',
  `end_at` datetime DEFAULT NULL COMMENT '任務結束時間',
  `status` enum('ON_BOARD','OFF_BOARD','OFF_BOARD_SYSTEM') NOT NULL DEFAULT 'ON_BOARD' COMMENT '參與狀態：ON_BOARD / OFF_BOARD',
  PRIMARY KEY (`id`),
  KEY `idx_human_resource_demand` (`human_resource_demand_id`),
  KEY `idx_verified_user_profile` (`verified_user_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='志工任務參與表';