-- MySQL 8 / H2 (MySQL mode). Keep the legacy car, user, review and rental_order tables intact.
CREATE TABLE IF NOT EXISTS rental_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(32) NOT NULL UNIQUE,
    phone VARCHAR(16) UNIQUE,
    password VARCHAR(100) NOT NULL,
    admin BOOLEAN NOT NULL DEFAULT FALSE,
    status INT NOT NULL DEFAULT 1,
    auth_version INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS rental_stores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    city VARCHAR(30) NOT NULL,
    name VARCHAR(80) NOT NULL UNIQUE,
    address VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    hours VARCHAR(20) NOT NULL
);
CREATE TABLE IF NOT EXISTS rental_cars (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    car_key VARCHAR(36) NOT NULL UNIQUE,
    brand VARCHAR(30) NOT NULL,
    model VARCHAR(50) NOT NULL,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    category VARCHAR(16) NOT NULL,
    color VARCHAR(20) NOT NULL,
    seats INT NOT NULL,
    engine VARCHAR(30) NOT NULL,
    transmission VARCHAR(16) NOT NULL,
    daily_price DECIMAL(10,2) NOT NULL,
    status INT NOT NULL DEFAULT 0,
    image_url VARCHAR(200) NOT NULL,
    description VARCHAR(200) NOT NULL,
    CHECK (daily_price > 0),
    CHECK (status IN (0,1,2))
);
CREATE TABLE IF NOT EXISTS rental_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    car_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    daily_price DECIMAL(10,2) NOT NULL,
    plan INT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    contact_name VARCHAR(30) NOT NULL,
    contact_phone VARCHAR(16) NOT NULL,
    payment VARCHAR(20) NOT NULL,
    remark VARCHAR(250),
    create_time DATETIME NOT NULL,
    FOREIGN KEY(user_id) REFERENCES rental_users(id),
    FOREIGN KEY(car_id) REFERENCES rental_cars(id),
    FOREIGN KEY(store_id) REFERENCES rental_stores(id),
    INDEX idx_availability(car_id,status,start_time,end_time),
    INDEX idx_user_orders(user_id,create_time),
    CHECK (end_time > start_time),
    CHECK (status IN (1,2,3,4))
);
CREATE TABLE IF NOT EXISTS rental_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    rating INT NOT NULL,
    content VARCHAR(500) NOT NULL,
    create_time DATETIME NOT NULL,
    FOREIGN KEY(order_id) REFERENCES rental_orders(id),
    CHECK (rating BETWEEN 1 AND 5)
);
