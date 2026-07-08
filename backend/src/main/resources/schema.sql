CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    profile_pic VARCHAR(255),
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS stock_uploads (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255),
    upload_source VARCHAR(20) NOT NULL,
    uploaded_at DATETIME NOT NULL,
    CONSTRAINT fk_upload_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS stock_ticks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    upload_id BIGINT NOT NULL,
    tick_index INT NOT NULL,
    time_label VARCHAR(20) NOT NULL,
    price DECIMAL(12, 4) NOT NULL,
    CONSTRAINT fk_tick_upload FOREIGN KEY (upload_id) REFERENCES stock_uploads(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS analysis_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    upload_id BIGINT NOT NULL UNIQUE,
    highest_price DECIMAL(12, 4) NOT NULL,
    lowest_price DECIMAL(12, 4) NOT NULL,
    average_price DECIMAL(12, 4) NOT NULL,
    largest_swing DECIMAL(12, 4) NOT NULL,
    high_price_index INT NOT NULL,
    low_price_index INT NOT NULL,
    high_price_time VARCHAR(20) NOT NULL,
    low_price_time VARCHAR(20) NOT NULL,
    feed_status VARCHAR(30) NOT NULL,
    CONSTRAINT fk_result_upload FOREIGN KEY (upload_id) REFERENCES stock_uploads(id) ON DELETE CASCADE
);
