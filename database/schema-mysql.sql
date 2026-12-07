-- =====================================================================
-- CSDL: hotel_management  |  MySQL 8.0, InnoDB, utf8mb4
-- Đề tài: Website quản lý và đặt phòng khách sạn (Java Spring Boot)
-- =====================================================================
DROP DATABASE IF EXISTS hotel_management;
CREATE DATABASE hotel_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_management;

-- 1. Người dùng: khách hàng, lễ tân, quản lý (cây kế thừa User, SINGLE_TABLE)
CREATE TABLE users (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  user_type      VARCHAR(20)  NOT NULL,                 -- cột phân biệt lớp con
  username       VARCHAR(50)  NULL,                     -- NULL: khách tạo tại quầy
  password_hash  VARCHAR(100) NULL,                     -- chuỗi băm BCrypt
  full_name      VARCHAR(100) NOT NULL,
  email          VARCHAR(100) NULL,
  phone          VARCHAR(15)  NOT NULL,
  status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_card_no     VARCHAR(20)  NULL,                     -- riêng Customer
  employee_code  VARCHAR(20)  NULL,                     -- riêng Employee
  hire_date      DATE         NULL,                     -- riêng Employee
  CONSTRAINT pk_users PRIMARY KEY (id),
  CONSTRAINT uq_users_username      UNIQUE (username),
  CONSTRAINT uq_users_email         UNIQUE (email),
  CONSTRAINT uq_users_id_card       UNIQUE (id_card_no),
  CONSTRAINT uq_users_employee_code UNIQUE (employee_code),
  CONSTRAINT ck_users_type    CHECK (user_type IN ('CUSTOMER', 'RECEPTIONIST',
                                                    'MANAGER')),
  CONSTRAINT ck_users_status  CHECK (status IN ('ACTIVE', 'LOCKED')),
  CONSTRAINT ck_users_account CHECK ((username IS NULL) = (password_hash IS NULL)),
  CONSTRAINT ck_users_staff   CHECK (user_type = 'CUSTOMER'
                                     OR (employee_code IS NOT NULL
                                         AND username IS NOT NULL))
) ENGINE = InnoDB;
CREATE INDEX idx_users_phone ON users (phone);

-- 2. Loại phòng
CREATE TABLE room_types (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  name         VARCHAR(50)   NOT NULL,
  description  TEXT          NULL,
  base_price   DECIMAL(12,2) NOT NULL,                  -- giá 1 đêm
  capacity     INT           NOT NULL,                  -- số khách tối đa
  image_url    VARCHAR(255)  NULL,
  CONSTRAINT pk_room_types PRIMARY KEY (id),
  CONSTRAINT uq_room_types_name     UNIQUE (name),
  CONSTRAINT ck_room_types_price    CHECK (base_price >= 0),
  CONSTRAINT ck_room_types_capacity CHECK (capacity > 0)
) ENGINE = InnoDB;

-- 3. Tiện nghi
CREATE TABLE amenities (
  id    BIGINT      NOT NULL AUTO_INCREMENT,
  name  VARCHAR(50) NOT NULL,
  CONSTRAINT pk_amenities PRIMARY KEY (id),
  CONSTRAINT uq_amenities_name UNIQUE (name)
) ENGINE = InnoDB;

-- 4. Loại phòng – tiện nghi (bảng trung gian n-n)
CREATE TABLE room_type_amenities (
  room_type_id  BIGINT NOT NULL,
  amenity_id    BIGINT NOT NULL,
  CONSTRAINT pk_room_type_amenities PRIMARY KEY (room_type_id, amenity_id),
  CONSTRAINT fk_rta_room_type FOREIGN KEY (room_type_id) REFERENCES room_types (id)
                              ON DELETE CASCADE,
  CONSTRAINT fk_rta_amenity   FOREIGN KEY (amenity_id)   REFERENCES amenities (id)
                              ON DELETE CASCADE
) ENGINE = InnoDB;

-- 5. Phòng
CREATE TABLE rooms (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  room_number   VARCHAR(10) NOT NULL,
  floor         INT         NOT NULL,
  room_type_id  BIGINT      NOT NULL,
  status        VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
  CONSTRAINT pk_rooms PRIMARY KEY (id),
  CONSTRAINT uq_rooms_number    UNIQUE (room_number),
  CONSTRAINT fk_rooms_room_type FOREIGN KEY (room_type_id) REFERENCES room_types (id),
  CONSTRAINT ck_rooms_status    CHECK (status IN ('AVAILABLE', 'OCCUPIED',
                                                  'CLEANING', 'MAINTENANCE'))
) ENGINE = InnoDB;

-- 6. Khuyến mãi
CREATE TABLE promotions (
  id              BIGINT        NOT NULL AUTO_INCREMENT,
  code            VARCHAR(30)   NOT NULL,
  description     VARCHAR(255)  NULL,
  discount_type   VARCHAR(20)   NOT NULL,
  discount_value  DECIMAL(12,2) NOT NULL,               -- % hoặc số tiền
  valid_from      DATE          NOT NULL,
  valid_to        DATE          NOT NULL,
  active          BOOLEAN       NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_promotions PRIMARY KEY (id),
  CONSTRAINT uq_promotions_code   UNIQUE (code),
  CONSTRAINT ck_promotions_type   CHECK (discount_type IN ('PERCENT', 'FIXED_AMOUNT')),
  CONSTRAINT ck_promotions_value  CHECK (discount_value > 0
                                         AND (discount_type <> 'PERCENT'
                                              OR discount_value <= 100)),
  CONSTRAINT ck_promotions_period CHECK (valid_from <= valid_to)
) ENGINE = InnoDB;

-- 7. Đơn đặt phòng
CREATE TABLE bookings (
  id              BIGINT      NOT NULL AUTO_INCREMENT,
  customer_id     BIGINT      NOT NULL,
  created_by      BIGINT      NULL,                     -- NULL: khách tự đặt online
  promotion_id    BIGINT      NULL,
  check_in_date   DATE        NOT NULL,
  check_out_date  DATE        NOT NULL,
  num_guests      INT         NOT NULL,
  status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_bookings PRIMARY KEY (id),
  CONSTRAINT fk_bookings_customer   FOREIGN KEY (customer_id)  REFERENCES users (id),
  CONSTRAINT fk_bookings_created_by FOREIGN KEY (created_by)   REFERENCES users (id),
  CONSTRAINT fk_bookings_promotion  FOREIGN KEY (promotion_id)
                                    REFERENCES promotions (id),
  CONSTRAINT ck_bookings_dates  CHECK (check_in_date < check_out_date),
  CONSTRAINT ck_bookings_guests CHECK (num_guests > 0),
  CONSTRAINT ck_bookings_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN',
                                                  'CHECKED_OUT', 'CANCELLED'))
) ENGINE = InnoDB;
CREATE INDEX idx_bookings_dates ON bookings (check_in_date, check_out_date);

-- 8. Phòng thuộc đơn (bảng trung gian n-n bookings – rooms, có thuộc tính riêng)
CREATE TABLE booking_rooms (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  booking_id       BIGINT        NOT NULL,
  room_id          BIGINT        NOT NULL,
  price_per_night  DECIMAL(12,2) NOT NULL,              -- giá chốt lúc đặt
  CONSTRAINT pk_booking_rooms PRIMARY KEY (id),
  CONSTRAINT uq_booking_rooms UNIQUE (booking_id, room_id),
  CONSTRAINT fk_br_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
                           ON DELETE CASCADE,
  CONSTRAINT fk_br_room    FOREIGN KEY (room_id)    REFERENCES rooms (id),
  CONSTRAINT ck_br_price   CHECK (price_per_night >= 0)
) ENGINE = InnoDB;

-- 9. Dịch vụ
CREATE TABLE services (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  name        VARCHAR(100)  NOT NULL,
  unit        VARCHAR(20)   NOT NULL,                   -- lượt, suất, kg, chai...
  unit_price  DECIMAL(12,2) NOT NULL,
  active      BOOLEAN       NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_services PRIMARY KEY (id),
  CONSTRAINT uq_services_name  UNIQUE (name),
  CONSTRAINT ck_services_price CHECK (unit_price >= 0)
) ENGINE = InnoDB;

-- 10. Dịch vụ khách đã sử dụng
CREATE TABLE service_usages (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  booking_id  BIGINT        NOT NULL,
  service_id  BIGINT        NOT NULL,
  quantity    INT           NOT NULL,
  unit_price  DECIMAL(12,2) NOT NULL,                   -- đơn giá chốt lúc sử dụng
  used_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_service_usages PRIMARY KEY (id),
  CONSTRAINT fk_su_booking  FOREIGN KEY (booking_id) REFERENCES bookings (id)
                            ON DELETE CASCADE,
  CONSTRAINT fk_su_service  FOREIGN KEY (service_id) REFERENCES services (id),
  CONSTRAINT ck_su_quantity CHECK (quantity > 0),
  CONSTRAINT ck_su_price    CHECK (unit_price >= 0)
) ENGINE = InnoDB;

-- 11. Hóa đơn (1 – 0..1 với bookings)
CREATE TABLE invoices (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  booking_id       BIGINT        NOT NULL,
  issued_by        BIGINT        NULL,
  room_total       DECIMAL(12,2) NOT NULL,
  service_total    DECIMAL(12,2) NOT NULL DEFAULT 0,
  discount_amount  DECIMAL(12,2) NOT NULL DEFAULT 0,
  total_amount     DECIMAL(12,2) NOT NULL,
  status           VARCHAR(20)   NOT NULL DEFAULT 'UNPAID',
  issued_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_invoices PRIMARY KEY (id),
  CONSTRAINT uq_invoices_booking   UNIQUE (booking_id),
  CONSTRAINT fk_invoices_booking   FOREIGN KEY (booking_id) REFERENCES bookings (id),
  CONSTRAINT fk_invoices_issued_by FOREIGN KEY (issued_by)  REFERENCES users (id),
  CONSTRAINT ck_invoices_amounts   CHECK (room_total >= 0 AND service_total >= 0
                                          AND discount_amount >= 0 AND total_amount >= 0
                                          AND total_amount = room_total + service_total
                                                             - discount_amount),
  CONSTRAINT ck_invoices_status    CHECK (status IN ('UNPAID', 'PARTIALLY_PAID',
                                                     'PAID'))
) ENGINE = InnoDB;

-- 12. Thanh toán (cây kế thừa Payment, SINGLE_TABLE)
CREATE TABLE payments (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  invoice_id       BIGINT        NOT NULL,
  method           VARCHAR(20)   NOT NULL,              -- cột phân biệt lớp con
  amount           DECIMAL(12,2) NOT NULL,
  paid_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  received_by      BIGINT        NULL,
  cash_received    DECIMAL(12,2) NULL,                  -- riêng CashPayment
  card_last4       CHAR(4)       NULL,                  -- riêng CardPayment
  approval_code    VARCHAR(20)   NULL,                  -- riêng CardPayment
  transaction_ref  VARCHAR(50)   NULL,                  -- riêng TransferPayment
  CONSTRAINT pk_payments PRIMARY KEY (id),
  CONSTRAINT fk_payments_invoice     FOREIGN KEY (invoice_id)  REFERENCES invoices (id),
  CONSTRAINT fk_payments_received_by FOREIGN KEY (received_by) REFERENCES users (id),
  CONSTRAINT ck_payments_method CHECK (method IN ('CASH', 'CARD', 'TRANSFER')),
  CONSTRAINT ck_payments_amount CHECK (amount > 0),
  CONSTRAINT ck_payments_detail CHECK (
       (method = 'CASH'     AND cash_received IS NOT NULL AND cash_received >= amount)
    OR (method = 'CARD'     AND approval_code IS NOT NULL)
    OR (method = 'TRANSFER' AND transaction_ref IS NOT NULL))
) ENGINE = InnoDB;

-- 13. Đánh giá (1 – 0..1 với bookings)
CREATE TABLE reviews (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  booking_id  BIGINT   NOT NULL,
  rating      TINYINT  NOT NULL,
  comment     TEXT     NULL,
  hidden      BOOLEAN  NOT NULL DEFAULT FALSE,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_reviews PRIMARY KEY (id),
  CONSTRAINT uq_reviews_booking UNIQUE (booking_id),
  CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
  CONSTRAINT ck_reviews_rating  CHECK (rating BETWEEN 1 AND 5)
) ENGINE = InnoDB;
