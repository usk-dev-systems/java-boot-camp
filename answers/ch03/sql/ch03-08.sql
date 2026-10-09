-- ch03-08 トランザクション：申請1（鈴木 一郎の交通費）を、佐藤 花子が承認する
-- (1) ROLLBACK：途中まで行った変更を取り消す
START TRANSACTION;
UPDATE approval_requests SET status = 'APPROVED', approver_id = 2, decided_at = '2026-12-09 10:00:00'
WHERE id = 1 AND status = 'APPLIED';
SELECT ROW_COUNT() AS updated_rows;
INSERT INTO approval_histories (approval_request_id, actor_id, action, acted_at) VALUES (1, 2, 'APPROVE', '2026-12-09 10:00:00');
SELECT id, status, approver_id FROM approval_requests WHERE id = 1;
ROLLBACK;
SELECT id, status, approver_id FROM approval_requests WHERE id = 1;
SELECT COUNT(*) AS history_count FROM approval_histories WHERE approval_request_id = 1;
-- (2) COMMIT：変更を確定する
START TRANSACTION;
UPDATE approval_requests SET status = 'APPROVED', approver_id = 2, decided_at = '2026-12-09 10:00:00'
WHERE id = 1 AND status = 'APPLIED';
INSERT INTO approval_histories (approval_request_id, actor_id, action, acted_at) VALUES (1, 2, 'APPROVE', '2026-12-09 10:00:00');
COMMIT;
SELECT id, status, approver_id FROM approval_requests WHERE id = 1;
SELECT COUNT(*) AS history_count FROM approval_histories WHERE approval_request_id = 1;
-- (3) すでに承認済みの申請は、同じ UPDATE をしても1行も変わらない（status = 'APPLIED' の条件に合わないため）
UPDATE approval_requests SET status = 'REJECTED', approver_id = 2, decided_at = '2026-12-09 11:00:00'
WHERE id = 1 AND status = 'APPLIED';
SELECT ROW_COUNT() AS updated_rows;
