# 障害 01：社員の登録で「システムエラー」になる（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B01 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

存在しない部署（`departmentId: 99`）で `POST /api/employees` → `500`・`システムエラーが発生しました`。ログ：`java.lang.NullPointerException: Cannot invoke "com.example.shinsei.entity.Department.getName()" because "department" is null` / `at com.example.shinsei.service.EmployeeService.create(EmployeeService.java:58)`

## テスト（`mvn test`）

失敗：`EmployeeServiceTest.create_departmentNotFound`（例外の種類が違う）

## 想定する調べ方

500 → ログの NPE → スタックトレースの `EmployeeService.java:58` → `department` が null → `findById(...).orElse(null)` を見つける → 正しいメソッド（`findById`）と見比べる

## 原因

`EmployeeService.create` で、部署が見つからないときに `orElse(null)` で null を受け取り、次の行のデバッグのログで `department.getName()` を呼んでいる

## 模範の修正

`.orElseThrow(() -> new ResourceNotFoundException("部署（ID: " + form.getDepartmentId() + "）が見つかりません"))` に戻す。デバッグのログの行は消す（残すなら、例外の後に）

## よくある誤った直し方

`if (department != null)` で囲んでログだけ避ける（その後、部署が null のまま `new Employee` → INSERT で `Column 'department_id' cannot be null` の 500 になる）

## 再発を防ぐには（報告の例）

「見つからないかもしれない」値は Optional のまま扱い、`orElse(null)` を使わない。異常系のテスト（既存の `create_departmentNotFound`）を、マージの前に必ず実行する
