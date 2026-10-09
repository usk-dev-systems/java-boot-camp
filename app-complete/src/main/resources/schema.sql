-- 申請管理システムのテーブル（アプリの起動のたびに実行される）
-- 学習者用の practice/sql/schema.sql と同じ内容に、Ch6 の改修課題（F07）で追加する departments.extension を加えたもの。
-- 何度実行してもよいように、最初に古いテーブルを消してから作り直す。
-- 外部キーで参照されている側は先に消せないため、参照している側（子）から順に消す。

DROP TABLE IF EXISTS approval_histories;
DROP TABLE IF EXISTS approval_requests;
DROP TABLE IF EXISTS request_types;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- 部署
CREATE TABLE departments (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(10)  NOT NULL,
    name        VARCHAR(50)  NOT NULL,
    extension   VARCHAR(10)  NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_departments_code (code)
);

-- 社員
CREATE TABLE employees (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    employee_code  VARCHAR(10)   NOT NULL,
    name           VARCHAR(50)   NOT NULL,
    email          VARCHAR(255)  NOT NULL,
    password_hash  VARCHAR(100)  NOT NULL,
    role           VARCHAR(20)   NOT NULL,
    department_id  BIGINT        NOT NULL,
    hired_on       DATE          NOT NULL,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employees_employee_code (employee_code),
    UNIQUE KEY uk_employees_email (email),
    KEY idx_employees_name (name),
    CONSTRAINT fk_employees_department FOREIGN KEY (department_id) REFERENCES departments (id)
);

-- 申請種別
CREATE TABLE request_types (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    code             VARCHAR(20)  NOT NULL,
    name             VARCHAR(50)  NOT NULL,
    requires_amount  BOOLEAN      NOT NULL,
    requires_period  BOOLEAN      NOT NULL,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_request_types_code (code)
);

-- 申請
CREATE TABLE approval_requests (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    applicant_id      BIGINT         NOT NULL,
    request_type_id   BIGINT         NOT NULL,
    title             VARCHAR(100)   NOT NULL,
    content           VARCHAR(1000)  NULL,
    amount            INT            NULL,
    start_date        DATE           NULL,
    end_date          DATE           NULL,
    status            VARCHAR(20)    NOT NULL,
    applied_at        DATETIME       NOT NULL,
    approver_id       BIGINT         NULL,
    decided_at        DATETIME       NULL,
    decision_comment  VARCHAR(500)   NULL,
    created_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_approval_requests_applicant_applied (applicant_id, applied_at),
    KEY idx_approval_requests_status_applied (status, applied_at),
    CONSTRAINT fk_approval_requests_applicant FOREIGN KEY (applicant_id) REFERENCES employees (id),
    CONSTRAINT fk_approval_requests_request_type FOREIGN KEY (request_type_id) REFERENCES request_types (id),
    CONSTRAINT fk_approval_requests_approver FOREIGN KEY (approver_id) REFERENCES employees (id)
);

-- 承認履歴
CREATE TABLE approval_histories (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    approval_request_id  BIGINT        NOT NULL,
    actor_id             BIGINT        NOT NULL,
    action               VARCHAR(20)   NOT NULL,
    comment              VARCHAR(500)  NULL,
    acted_at             DATETIME      NOT NULL,
    created_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_approval_histories_request FOREIGN KEY (approval_request_id) REFERENCES approval_requests (id),
    CONSTRAINT fk_approval_histories_actor FOREIGN KEY (actor_id) REFERENCES employees (id)
);
