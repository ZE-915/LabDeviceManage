-- V1.0

-- 创建用户表
CREATE TABLE user (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    student_no VARCHAR(20) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL CHECK(role IN ('admin', 'user')),
    phone VARCHAR(20),
    email VARCHAR(100),
    status VARCHAR(20) NOT NULL CHECK(status IN ('active', 'inactive')),
    last_login_time DATETIME,
    CONSTRAINT UQ_user_student_no UNIQUE (student_no)
);

-- 创建设备分类表
CREATE TABLE category (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL,
    parent_id INT,
    description VARCHAR(200),
    CONSTRAINT FK_category_parent FOREIGN KEY (parent_id) REFERENCES category(category_id),
    CONSTRAINT UQ_category_name UNIQUE (category_name)
);

-- 创建设备表
CREATE TABLE device (
    device_id INT AUTO_INCREMENT PRIMARY KEY,
    device_name VARCHAR(100) NOT NULL UNIQUE,
    device_model VARCHAR(100) NOT NULL,
    category_id INT,
    location VARCHAR(100) NOT NULL,
    purchase_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK(status IN ('available', 'borrowed', 'maintenance', 'retired')),
    max_borrow_days INT NOT NULL,
    CONSTRAINT FK_device_category FOREIGN KEY (category_id) REFERENCES category(category_id),
    CONSTRAINT UQ_device_name UNIQUE (device_name)
);


-- 创建测试数据
-- 插入设备分类数据
INSERT INTO category (category_name, parent_id, description) VALUES
('电子仪器', NULL, '各种电子设备'),
('示波器类', 1, '示波器相关设备'),
('计算机设备', NULL, '各种计算机及配件'),
('打印机类', 3, '打印机相关设备'),
('激光仪器', NULL, '各种激光设备'),
('光学仪器', NULL, '各种光学设备'),
('传感器', NULL, '用于探测物理现象的仪器'),
('测试仪器', NULL, '用于测量物理量的设备'),
('网络设备', NULL, '网络相关设备'),
('电力设备', NULL, '电力系统设备');

-- 插入用户数据
-- 5f4dcc3b5aa765d61d8327deb882cf99对应明文密码password的MD5加密哈希值
INSERT INTO user (username, password, real_name, student_no, role, status) VALUES 
('admin', MD5('password'), 'Admin User', '1234567890', 'admin', 'active'),
('john_doe', MD5('password'), 'John Doe', '0987654321', 'user', 'active'),
('alice_smith', MD5('password'), 'Alice Smith', '1122334455', 'user', 'inactive'),
('bob_jones', MD5('password'), 'Bob Jones', '2233445566', 'user', 'active'),
('charlie_brown', MD5('password'), 'Charlie Brown', '3344556677', 'user', 'active'),
('david_williams', MD5('password'), 'David Williams', '4455667788', 'admin', 'inactive'),
('emma_davis', MD5('password'), 'Emma Davis', '5566778899', 'user', 'active'),
('frank_martin', MD5('password'), 'Frank Martin', '6677889900', 'user', 'inactive'),
('grace_lewis', MD5('password'), 'Grace Lewis', '7788990011', 'user', 'active'),
('hannah_clark', MD5('password'), 'Hannah Clark', '8899001122', 'user', 'active');

-- 插入设备数据
INSERT INTO device (device_name, device_model, category_id, location, purchase_date, status, max_borrow_days) VALUES 
('示波器1', 'DSO5104B', 2, 'A楼301-柜3', '2023-06-01', 'available', 14),
('示波器2', 'DSO5104B', 2, 'A楼301-柜4', '2023-06-10', 'available', 10),
('计算机1', 'DELL XPS 15', 3, 'B楼201-柜2', '2022-03-15', 'available', 7),
('计算机2', 'MacBook Pro', 3, 'B楼202-柜1', '2023-01-10', 'borrowed', 7),
('打印机1', 'HP LaserJet Pro', 4, 'C楼101-柜1', '2021-12-01', 'maintenance', 30),
('打印机2', 'Canon PIXMA', 4, 'C楼102-柜3', '2023-02-18', 'available', 7),
('激光切割机', 'LaserCut 5000', 5, 'D楼305-柜2', '2023-05-01', 'available', 30),
('光学显微镜', 'Olympus BX53', 6, 'E楼101-柜4', '2022-11-05', 'retired', 7),
('传感器1', 'Temperature Sensor 3000', 7, 'F楼102-柜5', '2023-04-05', 'available', 14),
('网络交换机', 'Cisco Catalyst 9200', 9, 'G楼301-柜2', '2022-08-25', 'borrowed', 30);



-- V2.0

-- 创建借用申请表
CREATE TABLE borrow_apply (
    apply_id INT AUTO_INCREMENT PRIMARY KEY, 
    user_id INT NOT NULL, 
    device_id INT NOT NULL, 
    apply_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, 
    start_date DATE NOT NULL, 
    end_date DATE NOT NULL, 
    borrow_days INT GENERATED ALWAYS AS (DATEDIFF(end_date, start_date)) STORED,
    purpose_type VARCHAR(20) NOT NULL CHECK(purpose_type IN ('course', 'research', 'competition', 'other')), 
    purpose_note VARCHAR(500),
    status VARCHAR(20) NOT NULL CHECK(status IN ('pending', 'approved', 'rejected', 'borrowed', 'returned', 'cancelled')),
    audit_user_id INT, 
    audit_time DATETIME, 
    audit_note VARCHAR(500),
    actual_borrow_time DATETIME, 
    actual_return_time DATETIME, 
    return_note VARCHAR(500),
    CONSTRAINT FK_borrow_apply_user FOREIGN KEY (user_id) REFERENCES user(user_id), 
    CONSTRAINT FK_borrow_apply_device FOREIGN KEY (device_id) REFERENCES device(device_id)
);

-- 插入借用申请数据
INSERT INTO borrow_apply (user_id, device_id, start_date, end_date, purpose_type, purpose_note, status) VALUES
(2, 1, '2023-05-10', '2023-05-24', 'course', NULL, 'pending'),
(3, 2, '2023-05-15', '2023-05-22', 'research', NULL, 'pending'),
(4, 3, '2023-06-01', '2023-06-08', 'competition', NULL, 'pending'),
(5, 4, '2023-06-05', '2023-06-12', 'other', 'Research on laser technology', 'pending'),
(6, 5, '2023-07-01', '2023-07-10', 'course', NULL, 'pending'),
(7, 6, '2023-07-10', '2023-07-17', 'research', NULL, 'pending'),
(8, 7, '2023-07-15', '2023-07-30', 'competition', NULL, 'pending'),
(9, 8, '2023-08-01', '2023-08-05', 'other', 'Testing sensor for environment monitoring', 'pending'),
(10, 9, '2023-08-15', '2023-08-22', 'course', NULL, 'pending'),
(2, 10, '2023-09-01', '2023-09-10', 'research', NULL, 'pending');


-- v3.0

-- 创建违规记录表
CREATE TABLE violation (
    violation_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    device_id INT NOT NULL,
    borrow_record_id INT NOT NULL UNIQUE,
    violation_start_date DATE NOT NULL,
    violation_days INT NOT NULL,
    status VARCHAR(20) NOT NULL CHECK(status IN ('untreated', 'processed')),
    process_date DATETIME,
    process_user_id INT,
    process_note VARCHAR(500),
    CONSTRAINT FK_violation_user FOREIGN KEY (user_id) REFERENCES user(user_id),
    CONSTRAINT FK_violation_device FOREIGN KEY (device_id) REFERENCES device(device_id),
    CONSTRAINT FK_violation_borrow FOREIGN KEY (borrow_record_id) REFERENCES borrow_apply(apply_id)
);

-- 插入违规记录测试数据
INSERT INTO violation (user_id, device_id, borrow_record_id, violation_start_date, violation_days, status, process_date, process_user_id, process_note) VALUES
(2, 10, 10, '2023-09-11', 5, 'processed', '2023-09-20 10:00:00', 1, '已归还设备，超时5天，给予警告'),
(4, 3, 3, '2023-06-09', 3, 'processed', '2023-06-15 14:30:00', 1, '设备已归还，超时3天'),
(5, 4, 4, '2023-06-13', 7, 'untreated', NULL, NULL, NULL),
(7, 6, 6, '2023-07-18', 2, 'processed', '2023-07-25 09:00:00', 1, '超时2天，已批评教育'),
(8, 7, 7, '2023-07-31', 10, 'untreated', NULL, NULL, NULL),
(9, 8, 8, '2023-08-06', 4, 'untreated', NULL, NULL, NULL),
(10, 9, 9, '2023-08-23', 6, 'processed', '2023-08-30 11:00:00', 1, '超时6天，设备完好归还');
