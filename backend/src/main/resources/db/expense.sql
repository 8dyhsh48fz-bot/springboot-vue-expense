-- Personal expense tracker: schema + seed data (MySQL 8)
CREATE DATABASE IF NOT EXISTS expense_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE expense_db;

DROP TABLE IF EXISTS expense_record;
DROP TABLE IF EXISTS category;

CREATE TABLE category (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    name       VARCHAR(50)  NOT NULL COMMENT 'Category name, e.g. dining',
    type       VARCHAR(10)  NOT NULL COMMENT 'EXPENSE or INCOME',
    sort_order INT          NOT NULL DEFAULT 0 COMMENT 'Display order',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_name_type (name, type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'Expense / income categories';

CREATE TABLE expense_record (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    category_id BIGINT        NOT NULL COMMENT 'FK to category.id',
    type        VARCHAR(10)   NOT NULL COMMENT 'EXPENSE or INCOME (kept in sync with category)',
    amount      DECIMAL(12,2) NOT NULL COMMENT 'Amount, always positive; direction comes from type',
    record_date DATE          NOT NULL COMMENT 'Date the money moved',
    note        VARCHAR(255)  DEFAULT NULL COMMENT 'Optional note',
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_record_date (record_date),
    KEY idx_record_category (category_id),
    CONSTRAINT fk_record_category FOREIGN KEY (category_id) REFERENCES category (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'Expense / income records';

INSERT INTO category (id, name, type, sort_order) VALUES
    (1, '餐饮', 'EXPENSE', 1),
    (2, '交通', 'EXPENSE', 2),
    (3, '购物', 'EXPENSE', 3),
    (4, '居住', 'EXPENSE', 4),
    (5, '娱乐', 'EXPENSE', 5),
    (6, '医疗', 'EXPENSE', 6),
    (7, '其他支出', 'EXPENSE', 7),
    (8, '工资', 'INCOME', 1),
    (9, '奖金', 'INCOME', 2),
    (10, '兼职', 'INCOME', 3),
    (11, '其他收入', 'INCOME', 4);

-- Sample records dated inside the current month so the monthly stats show data right away.
INSERT INTO expense_record (category_id, type, amount, record_date, note) VALUES
    (8, 'INCOME',  8500.00, DATE_FORMAT(CURDATE(), '%Y-%m-01'), '本月工资'),
    (1, 'EXPENSE',   36.50, DATE_FORMAT(CURDATE(), '%Y-%m-02'), '午餐'),
    (2, 'EXPENSE',   12.00, DATE_FORMAT(CURDATE(), '%Y-%m-02'), '地铁'),
    (3, 'EXPENSE',  299.00, DATE_FORMAT(CURDATE(), '%Y-%m-03'), '日用品'),
    (1, 'EXPENSE',   58.00, DATE_FORMAT(CURDATE(), '%Y-%m-05'), '晚餐'),
    (10, 'INCOME',  600.00, DATE_FORMAT(CURDATE(), '%Y-%m-06'), '兼职结算'),
    (5, 'EXPENSE',   45.00, DATE_FORMAT(CURDATE(), '%Y-%m-07'), '电影票');
