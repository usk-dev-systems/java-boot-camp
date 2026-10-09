-- ch03-04 INNER JOIN
-- (1) 社員番号・氏名・部署名（社員番号順）
SELECT e.employee_code, e.name, d.name AS department_name
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
ORDER BY e.employee_code;
-- (2) 申請の一覧（申請日時の新しい順）
SELECT r.id, e.name AS applicant_name, t.name AS request_type_name, r.title, r.status
FROM approval_requests r
INNER JOIN employees e ON r.applicant_id = e.id
INNER JOIN request_types t ON r.request_type_id = t.id
ORDER BY r.applied_at DESC;
-- (3) 部署名ごとの社員数
SELECT d.name AS department_name, COUNT(*) AS employee_count
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
GROUP BY d.name
ORDER BY employee_count DESC;
-- (4)【推奨】承認済みの申請の、申請者名と承認者名（employees を2回 JOIN する）
SELECT r.id, r.title, applicant.name AS applicant_name, approver.name AS approver_name
FROM approval_requests r
INNER JOIN employees applicant ON r.applicant_id = applicant.id
INNER JOIN employees approver ON r.approver_id = approver.id
WHERE r.status = 'APPROVED'
ORDER BY r.id;
