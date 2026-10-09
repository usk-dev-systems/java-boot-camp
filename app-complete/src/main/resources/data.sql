-- 申請管理システムの初期データ（学習用のサンプル）。学習者用の practice/sql/data.sql に内線番号を加えたもの
-- 社員のパスワードは全員「password123」。password_hash にはそれを BCrypt でハッシュ化した値だけを入れている。
-- メールアドレスには、例示用に予約されたドメイン example.com を使っている。

INSERT INTO departments (id, code, name, extension) VALUES
    (1, 'D01', '人事部', '1001'),
    (2, 'D02', '開発部', '2001'),
    (3, 'D03', '営業部', '3001'),
    (4, 'D04', '経理部', '4001');

INSERT INTO employees (id, employee_code, name, email, password_hash, role, department_id, hired_on) VALUES
    (1, 'E001', '山田 太郎', 'yamada@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'ADMIN', 1, '2019-04-01'),
    (2, 'E002', '佐藤 花子', 'sato@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'MANAGER', 2, '2015-04-01'),
    (3, 'E003', '鈴木 一郎', 'suzuki@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2021-10-01'),
    (4, 'E004', '高橋 美咲', 'takahashi@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'MANAGER', 1, '2017-04-01'),
    (5, 'E005', '田中 健太', 'tanaka@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2023-04-01'),
    (6, 'E006', '伊藤 由美', 'ito@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'MANAGER', 3, '2016-07-01'),
    (7, 'E007', '渡辺 翔', 'watanabe@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2024-04-01'),
    (8, 'E008', '小林 さくら', 'kobayashi@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2022-04-01'),
    (9, 'E009', '加藤 大輔', 'kato@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2020-04-01'),
    (10, 'E010', '吉田 真由', 'yoshida@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 1, '2021-04-01'),
    (11, 'E011', '山本 隆', 'yamamoto@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2018-10-01'),
    (12, 'E012', '中村 彩', 'nakamura@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2022-10-01'),
    (13, 'E013', '松本 拓也', 'matsumoto@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2019-04-01'),
    (14, 'E014', '井上 陽子', 'inoue@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 1, '2023-10-01'),
    (15, 'E015', '木村 誠', 'kimura@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2017-04-01'),
    (16, 'E016', '林 美穂', 'hayashi@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2024-10-01'),
    (17, 'E017', '清水 健一', 'shimizu@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2020-10-01'),
    (18, 'E018', '山口 千尋', 'yamaguchi@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2025-04-01'),
    (19, 'E019', '森 大樹', 'mori@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 1, '2016-04-01'),
    (20, 'E020', '池田 恵', 'ikeda@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2023-04-01'),
    (21, 'E021', '橋本 直人', 'hashimoto@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2021-04-01'),
    (22, 'E022', '阿部 優花', 'abe@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2025-10-01'),
    (23, 'E023', '石川 浩', 'ishikawa@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2018-04-01'),
    (24, 'E024', '山下 理恵', 'yamashita@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 1, '2022-04-01'),
    (25, 'E025', '中島 亮', 'nakajima@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2019-10-01'),
    (26, 'E026', '前田 愛', 'maeda@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 3, '2024-04-01'),
    (27, 'E027', '藤田 賢', 'fujita@example.com', '$2a$10$d1x4g8vNgM90OlInf6Yzk.SrVSUbkLwopTgq0cvP3E7Bchb3zUngm', 'EMPLOYEE', 2, '2020-04-01');

INSERT INTO request_types (id, code, name, requires_amount, requires_period) VALUES
    (1, 'EXPENSE', '経費精算', TRUE, FALSE),
    (2, 'LEAVE', '休暇', FALSE, TRUE),
    (3, 'PURCHASE', '備品購入', TRUE, FALSE);

INSERT INTO approval_requests (id, applicant_id, request_type_id, title, content, amount, start_date, end_date, status, applied_at, approver_id, decided_at, decision_comment) VALUES
    (1, 3, 1, '客先訪問の交通費', 'A社訪問（往復）', 3200, NULL, NULL, 'APPLIED', '2026-12-01 10:00:00', NULL, NULL, NULL),
    (2, 3, 2, '年末の休暇', '帰省のため', NULL, '2026-12-28', '2026-12-30', 'APPROVED', '2026-11-20 09:30:00', 2, '2026-11-20 17:00:00', NULL),
    (3, 5, 1, '展示会の出張費', '東京ビッグサイトの展示会（交通費・宿泊費）', 48000, NULL, NULL, 'APPLIED', '2026-12-02 15:00:00', NULL, NULL, NULL),
    (4, 7, 3, 'モニターの購入', '作業用の2台目のモニター', 32000, NULL, NULL, 'REJECTED', '2026-11-25 11:00:00', 2, '2026-11-26 10:00:00', '予算超過のため'),
    (5, 2, 1, '書籍代', '設計に関する技術書', 4500, NULL, NULL, 'APPLIED', '2026-12-03 13:00:00', NULL, NULL, NULL),
    (6, 8, 1, '研修会場までの交通費', NULL, 1800, NULL, NULL, 'APPROVED', '2026-11-05 09:00:00', 2, '2026-11-05 18:00:00', NULL),
    (7, 9, 1, '接待の会食費', 'B社との会食', 25000, NULL, NULL, 'APPROVED', '2026-11-10 14:00:00', 6, '2026-11-11 09:00:00', '了解しました'),
    (8, 10, 2, '通院のための休暇', NULL, NULL, '2026-11-16', '2026-11-16', 'APPROVED', '2026-11-09 10:00:00', 4, '2026-11-09 15:00:00', NULL),
    (9, 11, 3, 'キーボードの購入', NULL, 12000, NULL, NULL, 'APPROVED', '2026-11-12 11:00:00', 2, '2026-11-13 10:00:00', NULL),
    (10, 12, 2, '夏季休暇の振替', '8月に取得できなかった分', NULL, '2026-12-21', '2026-12-23', 'APPLIED', '2026-12-04 09:00:00', NULL, NULL, NULL),
    (11, 13, 1, '客先訪問の交通費', NULL, 2400, NULL, NULL, 'WITHDRAWN', '2026-11-18 16:00:00', NULL, NULL, NULL),
    (12, 15, 1, '出張の宿泊費', '大阪出張（1泊）', 15000, NULL, NULL, 'APPROVED', '2026-12-01 09:00:00', 6, '2026-12-02 11:00:00', NULL),
    (13, 3, 1, '勉強会の参加費', NULL, 5000, NULL, NULL, 'APPROVED', '2026-12-05 10:00:00', 2, '2026-12-07 09:30:00', NULL),
    (14, 4, 2, '年末の休暇', NULL, NULL, '2026-12-29', '2026-12-30', 'APPLIED', '2026-12-07 13:00:00', NULL, NULL, NULL),
    (15, 20, 3, 'ノートPCの購入', '開発用PCの入れ替え', 180000, NULL, NULL, 'APPLIED', '2026-12-08 10:00:00', NULL, NULL, NULL),
    (16, 5, 1, '客先訪問の交通費', NULL, 2800, NULL, NULL, 'REJECTED', '2026-11-27 09:00:00', 6, '2026-11-27 17:00:00', '領収書を添付してください');

INSERT INTO approval_histories (id, approval_request_id, actor_id, action, comment, acted_at) VALUES
    (1, 2, 3, 'APPLY', NULL, '2026-11-20 09:30:00'),
    (2, 2, 2, 'APPROVE', NULL, '2026-11-20 17:00:00'),
    (3, 4, 7, 'APPLY', NULL, '2026-11-25 11:00:00'),
    (4, 4, 2, 'REJECT', '予算超過のため', '2026-11-26 10:00:00');
