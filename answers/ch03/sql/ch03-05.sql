-- ch03-05 LEFT JOIN
-- (1) すべての部署と、所属する社員数（社員がいない部署も 0 で表示する）
SELECT d.code, d.name, COUNT(e.id) AS employee_count
FROM departments d
LEFT JOIN employees e ON e.department_id = d.id
GROUP BY d.id, d.code, d.name
ORDER BY d.code;
-- (2) 開発部の社員ごとの申請件数（申請していない社員も 0 で表示する。件数の多い順、同じ件数は社員番号順）
SELECT e.employee_code, e.name, COUNT(r.id) AS request_count
FROM employees e
LEFT JOIN approval_requests r ON r.applicant_id = e.id
WHERE e.department_id = 2
GROUP BY e.id, e.employee_code, e.name
ORDER BY request_count DESC, e.employee_code;
