-- 删除旧的car表
DROP TABLE IF EXISTS rental_order;
DROP TABLE IF EXISTS car;

-- 创建car表（车型表）
CREATE TABLE car (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '车辆ID',
    brand VARCHAR(50) NOT NULL COMMENT '品牌',
    model VARCHAR(50) NOT NULL COMMENT '型号',
    plate_number VARCHAR(20) COMMENT '车牌号',
    color VARCHAR(20) COMMENT '颜色',
    daily_price DECIMAL(10,2) NOT NULL COMMENT '日租金',
    status INT DEFAULT 0 COMMENT '状态：0-空闲，1-已租出',
    image_url VARCHAR(200) COMMENT '图片URL',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 创建rental_order表（租赁订单表）
CREATE TABLE rental_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    car_id BIGINT NOT NULL COMMENT '车辆ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    total_amount DECIMAL(10,2) COMMENT '总金额',
    status INT DEFAULT 1 COMMENT '状态：1-待取车，2-已取车，3-已完成，4-已取消',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租赁订单表';

-- 插入测试车辆数据
INSERT INTO car (brand, model, plate_number, color, daily_price, status, image_url, description) VALUES
('丰田', '卡罗拉', '京A12345', '白色', 200.00, 0, '/images/car1.jpg', '经济型轿车，省油耐用'),
('本田', '雅阁', '京A12346', '黑色', 300.00, 0, '/images/car2.jpg', '商务型轿车，舒适宽敞'),
('宝马', '3系', '京A12347', '白色', 500.00, 1, '/images/car3.jpg', '豪华型轿车，驾驶体验佳'),
('奔驰', 'C级', '京A12348', '黑色', 600.00, 1, '/images/car4.jpg', '豪华型轿车，商务首选'),
('大众', '朗逸', '京A12349', '银色', 180.00, 1, '/images/car5.jpg', '经济型轿车，性价比高');
