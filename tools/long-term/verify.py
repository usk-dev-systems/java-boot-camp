"""gantt-template.xlsx の数式を LibreOffice で再計算し、Python で独立に計算した期待値と突き合わせる。

使い方（リポジトリの一番上で）: sh tools/long-term/verify.sh
検査する内容：
- 予定の開始日・終了日（開始日が月曜／水曜、学習時間の変更、休日の学習時間が0、レビューの曜日）
- 全体進捗率・予定進捗率・進捗差（％と時間）・章ごとの進捗
- 遅延判定（遅延中・期限内完了・遅延完了・入力不備・遅延なし）と遅延日数
- 全体進捗一覧の信号・章ごとの数字・要フォローの並び
- 一覧の数式に Excel 365 専用の関数（FILTER など）が使われていないこと
"""

import datetime as dt
import subprocess
import sys
import tempfile
from pathlib import Path

from openpyxl import load_workbook

sys.path.insert(0, str(Path(__file__).parent))
import build as B  # noqa: E402

TODAY = dt.date.today()
fails = []


def check(name, actual, expected, tol=1e-6):
    ok = actual == expected if not isinstance(expected, float) else (actual is not None and abs(actual - expected) < tol)
    print(("OK  " if ok else "NG  ") + name + ("" if ok else f"  実際={actual!r} 期待={expected!r}"))
    if not ok:
        fails.append(name)


def to_date(v):
    if isinstance(v, dt.datetime):
        return v.date()
    return v


def monday(d):
    return d - dt.timedelta(days=d.weekday())


class Case:
    def __init__(self, name, start, wd, we, rv, rv_day, actuals):
        self.name, self.start, self.wd, self.we, self.rv, self.rv_day, self.actuals = name, start, wd, we, rv, rv_day, actuals


def expected(rows, case, hol):
    """期待値：日ごとの学習時間から累計を作り、各項目の予定日・進捗を計算する。"""
    sched = B.schedule(rows, case.start, hol, wd=case.wd, we=case.we, rv=case.rv, rv_day=case.rv_day)
    days = [monday(case.start) + dt.timedelta(days=i) for i in range(B.GANTT_DAYS)]
    cap = {d: B.capacity(d, hol, case.wd, case.we, case.rv, case.rv_day, case.start) for d in days}
    cum_today = sum(c for d, c in cap.items() if d <= TODAY)
    total = sum(r["h"] for r in rows)
    off, plan_p, act_p = 0.0, [], []
    for r in rows:
        p = min(r["h"], max(0.0, cum_today - off)) / r["h"]
        plan_p.append(p)
        act_p.append(case.actuals.get(r["項目ID"], {}).get("prog", 0.0))
        off += r["h"]
    return sched, cap, plan_p, act_p, total


def judge(a, pend):
    st, ae, as_, pg = a.get("status"), a.get("end"), a.get("start"), a.get("prog", 0)
    if (st == "完了" and not ae) or (st == "未着手" and as_) or (pg >= 1 and st != "完了"):
        return "入力不備"
    if st == "完了":
        return "期限内完了" if (pend is None or ae <= pend) else "遅延完了"
    return "遅延中" if (pend is not None and pend < TODAY) else "遅延なし"


def main():
    rows = B.read_master()
    hol = {d for d, _ in B.jp_holidays(dt.date(2026, 1, 1), dt.date(2028, 12, 31))}
    s_a = monday(TODAY - dt.timedelta(days=42))
    ids = [r["項目ID"] for r in rows]
    # 学習者A：標準の学習時間。最初の項目群を完了、1つを遅延、1つを入力不備にする
    ed = lambda i, off: s_a + dt.timedelta(days=off)
    act_a = {
        ids[0]: dict(status="完了", start=ed(0, 0), end=ed(0, 1), prog=1.0),
        ids[1]: dict(status="完了", start=ed(0, 2), end=ed(0, 2), prog=1.0),
        ids[2]: dict(status="完了", start=ed(0, 3), end=TODAY, prog=1.0),  # 遅延完了になりうる
        ids[3]: dict(status="完了", start=ed(0, 4), end=None, prog=1.0),  # 入力不備（完了なのに終了日なし）
        ids[4]: dict(status="進行中", start=ed(0, 7), end=None, prog=0.5),
        ids[5]: dict(status="未着手", start=ed(0, 9), end=None, prog=0.0),  # 入力不備（未着手なのに開始日あり）
    }
    # 学習者B：水曜開始、平日1h・休日3h・レビュー2h（土）
    s_b = TODAY - dt.timedelta(days=30)
    s_b = s_b + dt.timedelta(days=(2 - s_b.weekday()) % 7)  # 直近の水曜以降
    if s_b > TODAY:
        s_b -= dt.timedelta(days=7)
    act_b = {ids[0]: dict(status="完了", start=s_b, end=s_b + dt.timedelta(days=3), prog=1.0)}
    # 学習者C：休日の学習時間が0（設計書どおり、休日はバッファ）
    s_c = monday(TODAY - dt.timedelta(days=20))
    cases = [Case("学習者A", s_a, 2, 5, 2, "日", act_a), Case("学習者B", s_b, 1, 3, 2, "土", act_b), Case("学習者C", s_c, 2, 0, 0, "日", {})]

    tmp = Path(tempfile.mkdtemp())
    src = tmp / "test.xlsx"
    from openpyxl import Workbook
    wb = Workbook()
    chapters = [(r["章ID"], r["章名"]) for i, r in enumerate(rows) if r["章ID"].startswith("CH") and r["章ID"] not in {x["章ID"] for x in rows[:i]}]
    ov = wb.active
    B.build_overview(ov, chapters)
    B.build_curriculum_sheet(wb.create_sheet(), rows)
    B.build_holiday_sheet(wb.create_sheet(), B.jp_holidays(dt.date(2026, 1, 1), dt.date(2027, 12, 31)))
    metas = {}
    for i, c in enumerate(cases):
        ws = wb.create_sheet()
        metas[c.name] = B.build_learner_sheet(ws, c.name, rows, sample=False)
        ws["C3"], ws["C4"], ws["C5"], ws["C6"], ws["C7"] = c.start, c.wd, c.we, c.rv, c.rv_day
        for it, ar in zip(rows, metas[c.name]["actual_rows"]):
            a = c.actuals.get(it["項目ID"])
            if a:
                ws.cell(ar, B.C_S, a.get("start"))
                ws.cell(ar, B.C_E, a.get("end"))
                ws.cell(ar, B.C_PROG, a.get("prog"))
                ws.cell(ar, B.C_STATUS, a.get("status"))
        ov.cell(24 + i, 1, c.name)
    ov["C6"], ov["C7"] = -5, -18
    wb.save(src)

    subprocess.run(["soffice", "--headless", "--convert-to", "xlsx", "--outdir", str(tmp / "out"), str(src)], check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    res = load_workbook(tmp / "out" / "test.xlsx", data_only=True)
    raw = load_workbook(src)  # 数式の文字列の検査用

    # ---- 数式の検査 ----
    banned = ("FILTER(", "SORT(", "XLOOKUP(", "UNIQUE(", "LET(")
    bad = [c.coordinate for ws in raw for row in ws.iter_rows() for c in row if isinstance(c.value, str) and any(b in c.value.upper() for b in banned)]
    check("Excel 365 専用の関数を使っていない", bad, [])

    exp_all = {}
    for c in cases:
        ws = res[c.name]
        m = metas[c.name]
        sched, cap, plan_p, act_p, total = expected(rows, c, hol)
        # 予定日
        mism = []
        for i, pr in enumerate(m["plan_rows"]):
            s, e = to_date(ws.cell(pr, B.C_S).value), to_date(ws.cell(pr, B.C_E).value)
            if (s, e) != sched[i]:
                mism.append((ids[i], s, e, sched[i]))
        check(f"{c.name}：予定の開始日・終了日（{len(rows)}項目）が期待と一致", mism[:3], [])
        # 休日が0なら、予定は土日祝に始まらない
        if c.we == 0:
            wk = [i for i, pr in enumerate(m["plan_rows"]) if to_date(ws.cell(pr, B.C_S).value).weekday() >= 5]
            check(f"{c.name}：休日の学習時間が0のとき、土日に予定が始まらない", wk, [])
        # 進捗
        a_pct = sum(r["h"] * p for r, p in zip(rows, act_p)) / total
        p_pct = sum(r["h"] * p for r, p in zip(rows, plan_p)) / total
        check(f"{c.name}：全体進捗率", ws[B.SUM["actual"]].value, a_pct)
        check(f"{c.name}：予定進捗率", ws[B.SUM["plan"]].value, p_pct)
        check(f"{c.name}：進捗差（ポイント）", ws[B.SUM["diff"]].value, a_pct - p_pct)
        check(f"{c.name}：進捗差（時間）", ws[B.SUM["diff_h"]].value, (a_pct - p_pct) * total)
        check(f"{c.name}：標準学習時間の合計", ws[B.SUM["total_h"]].value, total)
        # 章ごと
        chap_bad = []
        for cr in m["chapter_rows"]:
            cid = ws.cell(cr, B.C_ID).value
            hrs = sum(r["h"] for r in rows if r["章ID"] == cid)
            ea = sum(r["h"] * p for r, p in zip(rows, act_p) if r["章ID"] == cid) / hrs
            ep = sum(r["h"] * p for r, p in zip(rows, plan_p) if r["章ID"] == cid) / hrs
            got = (ws.cell(cr, B.C_PROG).value, ws.cell(cr, B.C_STATUS).value, ws.cell(cr, B.C_NOTE).value)
            if not (abs(got[0] - ea) < 1e-6 and abs(got[1] - ep) < 1e-6 and abs(got[2] - (ea - ep) * hrs) < 1e-6):
                chap_bad.append((cid, got, (ea, ep, (ea - ep) * hrs)))
        check(f"{c.name}：章ごとの進捗率・予定・差(h)", chap_bad[:2], [])
        # 遅延判定
        j_bad, delays = [], 0
        for i, ar in enumerate(m["actual_rows"]):
            a = c.actuals.get(ids[i], {})
            exp = judge(a, sched[i][1]) if True else None
            got = ws.cell(ar, B.C_JUDGE).value
            if got != exp:
                j_bad.append((ids[i], got, exp))
        check(f"{c.name}：遅延判定（遅延中・期限内完了・遅延完了・入力不備・遅延なし）", j_bad[:3], [])
        # 遅延日数（学習時間が0より大きい日だけ数える）
        k_bad = []
        for i, ar in enumerate(m["actual_rows"]):
            a = c.actuals.get(ids[i], {})
            j = judge(a, sched[i][1])
            end = TODAY if j == "遅延中" else a.get("end")
            exp = sum(1 for d, v in cap.items() if sched[i][1] < d <= end and v > 0) if j in ("遅延中", "遅延完了") else 0
            got = ws.cell(ar, B.C_DELAY).value
            if got != exp:
                k_bad.append((ids[i], got, exp))
        check(f"{c.name}：遅延日数", k_bad[:3], [])
        check(f"{c.name}：遅延中の項目数", ws[B.SUM["delayed"]].value, sum(1 for i in range(len(rows)) if judge(c.actuals.get(ids[i], {}), sched[i][1]) == "遅延中"))
        check(f"{c.name}：完了した項目数", ws[B.SUM["done"]].value, sum(1 for a in c.actuals.values() if a.get("status") == "完了"))
        exp_all[c.name] = (a_pct - p_pct) * total, a_pct, sched[-1][1]

    # ---- 全体進捗一覧 ----
    ov = res["全体進捗一覧"]
    sig_exp = {}
    for i, c in enumerate(cases):
        r = 24 + i
        d_h = exp_all[c.name][0]
        sig = "遅れ" if d_h <= -18 else "注意" if d_h <= -5 else "先行" if d_h >= 5 else "順調"
        sig_exp[c.name] = (sig, d_h)
        check(f"一覧：{c.name} の信号（進捗差 {d_h:+.1f}h）", ov.cell(r, 8).value, sig)
        check(f"一覧：{c.name} の実績進捗率", ov.cell(r, 4).value, exp_all[c.name][1])
        check(f"一覧：{c.name} の予定終了日", to_date(ov.cell(r, 3).value), exp_all[c.name][2])
    # 章ごと（Ch0 の進捗率と±時間）
    wsA = res["学習者A"]
    chA = {wsA.cell(cr, B.C_ID).value: (wsA.cell(cr, B.C_PROG).value, wsA.cell(cr, B.C_NOTE).value) for cr in metas["学習者A"]["chapter_rows"]}
    meta_cols = (14, 14 + len(chapters))
    for j, (cid, _) in enumerate(chapters[:3]):
        check(f"一覧：学習者A の {cid} の進捗率", ov.cell(24, meta_cols[0] + j).value, chA[cid][0])
        check(f"一覧：学習者A の {cid} の±時間", ov.cell(24, meta_cols[1] + j).value, chA[cid][1])
    # 要フォロー：注意・遅れだけを、遅れの大きい順
    follow = sorted([(d, n, s) for n, (s, d) in sig_exp.items() if s in ("遅れ", "注意")])
    got = [(ov.cell(11 + k, 2).value, ov.cell(11 + k, 3).value) for k in range(len(follow))]
    check("一覧：要フォローの並び（遅れの大きい順）", got, [(n, s) for d, n, s in follow])
    check("一覧：学習者数", ov["B4"].value, len(cases))
    print(f"\n基準日（今日）：{TODAY}")
    print("すべて合格" if not fails else f"不合格 {len(fails)} 件：{fails}")
    return 1 if fails else 0


if __name__ == "__main__":
    sys.exit(main())
