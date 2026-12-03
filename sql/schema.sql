-- Travel Planner 스키마 (MySQL 8)
CREATE DATABASE IF NOT EXISTS travel_planner
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE travel_planner;

-- 관광지 (TourAPI에서 수집). content_id가 PK이므로 재수집해도 중복 저장되지 않는다.
CREATE TABLE IF NOT EXISTS tour_place (
  content_id      VARCHAR(20)  NOT NULL PRIMARY KEY,
  title           VARCHAR(200) NOT NULL,
  addr1           VARCHAR(300),
  area_code       INT          NOT NULL DEFAULT 0,
  sigungu_code    INT,
  content_type_id INT          NOT NULL DEFAULT 12,
  cat1            VARCHAR(10),
  first_image     VARCHAR(500),
  map_x           DOUBLE,
  map_y           DOUBLE,
  tel             VARCHAR(100),
  overview        TEXT,
  modified_time   VARCHAR(20),
  view_count      INT          NOT NULL DEFAULT 0,
  collected_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_area_type (area_code, content_type_id),
  INDEX idx_title (title)
) ENGINE=InnoDB;

-- 즐겨찾기 (장소당 1건)
CREATE TABLE IF NOT EXISTS favorite (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  content_id VARCHAR(20) NOT NULL UNIQUE,
  created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_fav_place FOREIGN KEY (content_id) REFERENCES tour_place(content_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 여행 일정
CREATE TABLE IF NOT EXISTS trip_plan (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  title      VARCHAR(100) NOT NULL,
  start_date DATE         NOT NULL,
  end_date   DATE         NOT NULL,
  created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 일정에 담긴 장소 (같은 일정에 같은 장소 중복 방지)
CREATE TABLE IF NOT EXISTS trip_item (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  plan_id    INT         NOT NULL,
  content_id VARCHAR(20) NOT NULL,
  day_no     INT         NOT NULL DEFAULT 1,
  memo       VARCHAR(200),
  UNIQUE KEY uq_plan_place (plan_id, content_id),
  CONSTRAINT fk_item_plan  FOREIGN KEY (plan_id)    REFERENCES trip_plan(id)       ON DELETE CASCADE,
  CONSTRAINT fk_item_place FOREIGN KEY (content_id) REFERENCES tour_place(content_id) ON DELETE CASCADE
) ENGINE=InnoDB;
