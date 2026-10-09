-- ch03-06【推奨】HAVING とサブクエリ
-- (1) 社員数が10人以上の部署
SELECT d.name AS department_name, COUNT(*) AS employee_count
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
GROUP BY d.name
HAVING COUNT(*) >= 10;
-- (2) 金額が、金額のある申請全体の平均より大きい申請
SELECT id, title, amount
FROM approval_requests
WHERE amount > (SELECT AVG(amount) FROM approval_requests)
ORDER BY amount DESC;
-- (3) 人事部の社員のうち、一度も申請していない社員
SELECT e.employee_code, e.name
FROM employees e
WHERE e.department_id = 1
  AND NOT EXISTS (SELECT 1 FROM approval_requests r WHERE r.applicant_id = e.id)
ORDER BY e.employee_code;
