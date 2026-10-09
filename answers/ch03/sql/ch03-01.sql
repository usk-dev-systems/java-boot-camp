-- ch03-01 SELECT の基本
-- (1) 部署をすべて、部署コード順に
SELECT id, code, name FROM departments ORDER BY code;
-- (2) 開発部（department_id = 2）の社員を、社員番号順に
SELECT employee_code, name FROM employees WHERE department_id = 2 ORDER BY employee_code;
-- (3) 2023年1月1日以降に入社した社員を、入社日の新しい順に
SELECT employee_code, name, hired_on FROM employees WHERE hired_on >= '2023-01-01' ORDER BY hired_on DESC, employee_code;
-- (4) 氏名に「田」を含む社員
SELECT employee_code, name FROM employees WHERE name LIKE '%田%' ORDER BY employee_code;
-- (5) 入社日の古い順に5人
SELECT employee_code, name, hired_on FROM employees ORDER BY hired_on, employee_code LIMIT 5;
-- (6) ロールが MANAGER または ADMIN の社員
SELECT employee_code, name, role FROM employees WHERE role IN ('MANAGER', 'ADMIN') ORDER BY employee_code;
