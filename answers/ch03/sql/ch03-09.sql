-- ch03-09【発展】部署別・月別の経費集計（仕様書 R-70）
-- 2026年11月に申請され、承認された、金額が必要な種別の申請を、申請者の部署ごとに集計する
SELECT d.name AS department_name, COUNT(*) AS request_count, SUM(r.amount) AS total_amount
FROM approval_requests r
INNER JOIN request_types t ON r.request_type_id = t.id
INNER JOIN employees e ON r.applicant_id = e.id
INNER JOIN departments d ON e.department_id = d.id
WHERE r.status = 'APPROVED'
  AND t.requires_amount = TRUE
  AND r.applied_at >= '2026-11-01' AND r.applied_at < '2026-12-01'
GROUP BY d.name
ORDER BY total_amount DESC;
-- EXPLAIN：承認待ち一覧の検索で、インデックスが使われるか
EXPLAIN SELECT id, title FROM approval_requests WHERE status = 'APPLIED' ORDER BY applied_at;
