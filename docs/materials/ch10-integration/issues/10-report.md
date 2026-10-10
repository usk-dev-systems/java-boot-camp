# 部署別の経費集計（F19）

<!-- 種類：発展 -->

## やること
指定した月に承認された経費を、部署ごとに集計する。

## 仕様
- [spec.md](../spec.md) の 2（`/api/reports/monthly-expenses`）、3（MonthlyExpenseResponse）、7（R-70・R-71）

## 完了の条件
- [ ] 山田（ADMIN）で、画面の「経費集計」に 2026-11 を入れると、部署ごとの件数と合計が、合計の多い順に出る
- [ ] Ch3 の ch03-09 の SQL を Workbench で実行した結果と一致する
- [ ] 佐藤（MANAGER）は `403`
- [ ] `.\mvnw.cmd test` がすべて成功する

## 参考
- [04 の 5](../04-more-features.md#5-部署別の経費集計issue-10発展)
