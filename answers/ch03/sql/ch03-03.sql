-- ch03-03 集計と GROUP BY
-- (1) 社員の総数
SELECT COUNT(*) AS employee_count FROM employees;
-- (2) 部署 ID ごとの社員数
SELECT department_id, COUNT(*) AS employee_count FROM employees GROUP BY department_id ORDER BY department_id;
-- (3) 状態ごとの申請件数（件数の多い順）
SELECT status, COUNT(*) AS request_count FROM approval_requests GROUP BY status ORDER BY request_count DESC, status;
-- (4) 承認済みの申請の金額の合計・平均・最大（金額のない申請は数えられない）
SELECT SUM(amount) AS total_amount, AVG(amount) AS average_amount, MAX(amount) AS max_amount, COUNT(amount) AS amount_count, COUNT(*) AS request_count
FROM approval_requests WHERE status = 'APPROVED';
