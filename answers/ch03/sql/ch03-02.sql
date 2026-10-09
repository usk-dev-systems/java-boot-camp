-- ch03-02 データの追加・更新・削除（上から1つずつ実行する。エラーになる手順もある）
-- (1) 部署を追加する
INSERT INTO departments (code, name) VALUES ('D05', '総務部');
SELECT id, code, name, created_at IS NOT NULL AS has_created_at FROM departments WHERE code = 'D05';
-- (2) 総務部に社員を追加する（password_hash は練習用の仮の値。本当はハッシュ値を入れる）
INSERT INTO employees (employee_code, name, email, password_hash, role, department_id, hired_on)
VALUES ('E028', '新井 未来', 'arai@example.com', 'dummy', 'EMPLOYEE', (SELECT id FROM departments WHERE code = 'D05'), '2026-11-10');
SELECT employee_code, name, department_id FROM employees WHERE employee_code = 'E028';
-- (3) 部署名を変える
UPDATE departments SET name = '総務・法務部' WHERE code = 'D05';
SELECT code, name FROM departments WHERE code = 'D05';
-- (4) 社員がいる部署は削除できない（外部キー違反のエラーになる）
DELETE FROM departments WHERE code = 'D05';
-- (5) 存在しない部署 ID で社員を登録しようとする（外部キー違反のエラーになる）
INSERT INTO employees (employee_code, name, email, password_hash, role, department_id, hired_on)
VALUES ('E029', '試験 太郎', 'test@example.com', 'dummy', 'EMPLOYEE', 99, '2026-11-10');
-- (6) 同じ部署コードは登録できない（UNIQUE 制約違反のエラーになる）
INSERT INTO departments (code, name) VALUES ('D01', '人事二部');
-- (7) NOT NULL のカラムを省略すると登録できない
INSERT INTO departments (code) VALUES ('D06');
-- (8) 社員を先に削除してから、部署を削除する
DELETE FROM employees WHERE employee_code = 'E028';
DELETE FROM departments WHERE code = 'D05';
SELECT COUNT(*) AS d05_count FROM departments WHERE code = 'D05';
-- (9) NULL は = では探せない。IS NULL を使う
SELECT COUNT(*) AS by_equal FROM approval_requests WHERE approver_id = NULL;
SELECT COUNT(*) AS by_is_null FROM approval_requests WHERE approver_id IS NULL;
