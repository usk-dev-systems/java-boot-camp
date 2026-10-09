-- ch03-07 既存の SQL を読む（アプリが実際に発行する SQL を、読みやすく書き直したもの）
-- Q1
SELECT e.id, e.employee_code, e.name, d.name AS department_name
FROM employees e
INNER JOIN departments d ON d.id = e.department_id
WHERE e.name LIKE '%田%'
ORDER BY e.employee_code;
-- Q2
SELECT COUNT(*) FROM employees WHERE department_id = 4;
-- Q3
SELECT COUNT(*) FROM departments WHERE code = 'D01';
-- Q4
SELECT r.id, r.title, r.status, r.applied_at
FROM approval_requests r
WHERE r.applicant_id = 3
ORDER BY r.applied_at DESC
LIMIT 20 OFFSET 0;
-- Q5
SELECT COUNT(*) FROM approval_requests WHERE applicant_id = 3;
-- Q6
SELECT r.id, e.name AS applicant_name, r.title, r.applied_at
FROM approval_requests r
INNER JOIN employees e ON e.id = r.applicant_id
WHERE r.status = 'APPLIED'
  AND e.department_id = 2
  AND r.applicant_id <> 2
ORDER BY r.applied_at;
-- Q7（データを変更する SQL。実行した場合は data.sql で元に戻す）
UPDATE approval_requests
SET status = 'REJECTED', approver_id = 2, decided_at = NOW(), decision_comment = '今期の予算を超えるため'
WHERE id = 15 AND status = 'APPLIED';
-- Q8
SELECT t.code, t.name, COUNT(r.id) AS used_count
FROM request_types t
LEFT JOIN approval_requests r ON r.request_type_id = t.id
GROUP BY t.id, t.code, t.name
ORDER BY t.id;
-- Q9
SELECT e.employee_code, e.name
FROM employees e
WHERE e.role = 'MANAGER'
  AND e.department_id = (SELECT department_id FROM employees WHERE employee_code = 'E003');
-- Q10
SELECT DATE_FORMAT(r.applied_at, '%Y-%m') AS month, d.name AS department_name, SUM(r.amount) AS total_amount
FROM approval_requests r
INNER JOIN employees e ON e.id = r.applicant_id
INNER JOIN departments d ON d.id = e.department_id
WHERE r.status = 'APPROVED' AND r.amount IS NOT NULL
GROUP BY DATE_FORMAT(r.applied_at, '%Y-%m'), d.name
ORDER BY month, department_name;
