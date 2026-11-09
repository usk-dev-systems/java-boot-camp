"""長期版（5か月）の元データ plan-master.csv から、次のものを作る。

- docs/long-term-ver/gantt-template.xlsx … スプレッドシートのひな形（シート：全体進捗一覧・カリキュラム・祝日・テンプレート・学習者A）
- docs/long-term-ver/03_gantt-learning.md … 共有用のガント（Mermaid と表）
- docs/long-term-ver/01_weekly-curriculum.md … 週ごとのカリキュラム
- docs/long-term-ver/02_study-plan.md … 章ごとの表（マーカーの間だけ）
- dist/long-term-weeks.json … 項目ごとの週の範囲（01・02 の文書を書くときの元にする）

使い方（リポジトリの一番上で。ライブラリは使い捨てのコンテナにだけ入れる）:
    sh tools/long-term/build.sh

詳しい設計は docs/long-term-ver/04_gantt-spreadsheet.md を参照。
"""

import csv
import datetime as dt
import json
import math
import sys
from pathlib import Path

import holidays
from openpyxl import Workbook
from openpyxl.formatting.rule import CellIsRule, ColorScaleRule, FormulaRule
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter as L
from openpyxl.worksheet.datavalidation import DataValidation

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "docs/long-term-ver"
MASTER = OUT / "plan-master.csv"

# 標準の学習時間（学習者ごとにシートの入力欄で変えられる）
WEEKDAY_H, WEEKEND_H, REVIEW_H = 2, 5, 2
WEEK_STUDY_H = WEEKDAY_H * 5 + WEEKEND_H * 2 - REVIEW_H  # 18
SAMPLE_START = dt.date(2026, 11, 16)  # 学習者A のサンプルの開始日（月曜）
GANTT_DAYS = 330  # 日付の列の数（約47週）

# ---- 列の位置（学習者別シート）----
C_ID, C_CH, C_ITEM, C_KIND, C_S, C_E, C_PROG, C_STATUS, C_NOTE, C_JUDGE, C_DELAY, C_CAT, C_HOURS, C_OFFSET, C_WP, C_SENT = range(1, 17)
# C_WP：補助列：標準時間×進捗率（章・全体の集計に使う。循環参照を避けるため、集計の対象にならないセルから分ける）
C_G0 = 17  # ガント（日付）の最初の列
C_G1 = C_G0 + GANTT_DAYS - 1
R_MONTH, R_DATE, R_WEEKDAY, R_CAP, R_CUM, R_HEAD, R_FIRST = 9, 10, 11, 12, 13, 13, 14
R_LAST = 400  # 集計の範囲の下端（項目が増えても足りる大きさ）
# 学習者別シート上部の集計セル（ラベルは I 列、値は J 列）。全体進捗一覧と検証が、この場所を参照する
SUM = {"actual": "J3", "plan": "J4", "diff": "J5", "diff_h": "J6", "end": "J7", "done": "J8", "delayed": "J9", "total_h": "J10", "max_delay": "J11"}

NAVY = "1F3864"
FILL_INPUT = PatternFill("solid", fgColor="FFF2CC")
FILL_HEAD = PatternFill("solid", fgColor="D9E1F2")
FILL_CH = PatternFill("solid", fgColor="2F5496")
FILL_GREY = PatternFill("solid", fgColor="E7E6E6")
THIN = Side(style="thin", color="BFBFBF")


def read_master():
    rows = list(csv.DictReader(open(MASTER, encoding="utf-8")))
    for r in rows:
        r["h"] = float(r["標準学習時間"])
    return rows


def jp_holidays(start: dt.date, end: dt.date):
    return sorted(holidays.country_holidays("JP", years=range(start.year, end.year + 1)).items())


# ---------------------------------------------------------------- 日程のシミュレーション
def capacity(day, hol, wd=WEEKDAY_H, we=WEEKEND_H, rv=REVIEW_H, rv_day="日", start=None):
    """その日の学習時間。シートの「その日の学習時間」の行と同じ計算。"""
    if start and day < start:
        return 0
    wk = day.weekday()  # 月=0 … 日=6
    base = we if (wk >= 5 or day in hol) else wd
    review = rv if wk == (5 if rv_day == "土" else 6) else 0
    return max(0, base - review)


def schedule(rows, start, hol, **kw):
    """各項目の（開始日, 終了日）。累計の学習時間から決める。シートの MATCH による計算と同じ結果になる。"""
    monday = start - dt.timedelta(days=start.weekday())
    days = [monday + dt.timedelta(days=i) for i in range(GANTT_DAYS)]
    cum, total = [], 0.0
    for d in days:
        total += capacity(d, hol, start=start, **kw)
        cum.append(total)
    out, offset = [], 0.0
    for r in rows:
        s_idx = next((i for i, c in enumerate(cum) if c > offset), None)
        e_idx = next((i for i, c in enumerate(cum) if c >= offset + r["h"] - 1e-9), None)
        out.append((days[s_idx] if s_idx is not None else None, days[e_idx] if e_idx is not None else None))
        offset += r["h"]
    return out


# ---------------------------------------------------------------- 週の割り当て
def week_table(rows):
    res, cum = [], 0.0
    for r in rows:
        s, e = cum, cum + r["h"]
        res.append({"id": r["項目ID"], "name": r["項目名"], "chapter": r["章ID"], "kind": r["区分"], "hours": r["h"],
                    "start_week": int(s // WEEK_STUDY_H) + 1, "end_week": int(math.ceil(e / WEEK_STUDY_H - 1e-9))})
        cum = e
    return res


# ---------------------------------------------------------------- Excel
def style_cell(c, bold=False, fill=None, color=None, size=None, align=None):
    c.font = Font(name="Yu Gothic UI", bold=bold, color=color, size=size)
    if fill:
        c.fill = fill
    if align:
        c.alignment = Alignment(horizontal=align, vertical="center", wrap_text=False)


def build_curriculum_sheet(ws, rows):
    ws.title = "カリキュラム"
    heads = ["章ID", "章名", "項目ID", "項目名", "標準学習時間(h)", "開始オフセット(h)", "備考", "表示順", "区分"]
    for i, h in enumerate(heads, 1):
        c = ws.cell(1, i, h)
        style_cell(c, True, FILL_HEAD)
    for i, r in enumerate(rows, 2):
        ws.cell(i, 1, r["章ID"])
        ws.cell(i, 2, r["章名"])
        ws.cell(i, 3, r["項目ID"])
        ws.cell(i, 4, r["項目名"])
        ws.cell(i, 5, r["h"])
        # 標準は「前の項目の続き」。同時に進める項目だけ、この欄を直接書き換える
        ws.cell(i, 6, 0 if i == 2 else f"=SUM($E$2:E{i - 1})")
        ws.cell(i, 7, r["備考"])
        ws.cell(i, 8, i - 1)
        ws.cell(i, 9, r["区分"])
    for col, w in zip("ABCDEFGHI", [8, 24, 10, 46, 12, 12, 60, 8, 8]):
        ws.column_dimensions[col].width = w
    ws.freeze_panes = "A2"
    ws["K1"] = "※ 講師のみ編集。項目ID は変更・再利用しない（学習者の実績との紐づけに使う）。開始オフセットは、標準では前の項目の累計。"


def build_holiday_sheet(ws, hol_list):
    ws.title = "祝日"
    ws.cell(1, 1, "日付").font = Font(bold=True)
    ws.cell(1, 2, "名称").font = Font(bold=True)
    for i, (d, n) in enumerate(hol_list, 2):
        c = ws.cell(i, 1, d)
        c.number_format = "yyyy/m/d"
        ws.cell(i, 2, n)
    ws.column_dimensions["A"].width = 14
    ws.column_dimensions["B"].width = 30
    ws["D1"] = "※ 講師のみ編集。祝日は、休日の学習時間として扱われる。追加の休業日は、下に足す（2行目から200行目まで）。"


HOL = "'祝日'!$A$2:$A$200"
CUR = "'カリキュラム'"


def build_learner_sheet(ws, name, rows, sample):
    ws.title = name
    ws.sheet_view.showGridLines = False
    g0, g1 = L(C_G0), L(C_G1)
    sent = L(C_SENT)
    dates = f"${sent}${R_DATE}:${g1}${R_DATE}"
    caps = f"${sent}${R_CAP}:${g1}${R_CAP}"
    cums = f"${sent}${R_CUM}:${g1}${R_CUM}"
    rng = lambda col: f"${col}${R_FIRST}:${col}${R_LAST}"

    # ---- 見出し・入力欄 ----
    ws["B1"] = "学習者A" if sample else "（学習者名）"
    style_cell(ws["B1"], True, size=16, color=NAVY)
    ws["D1"] = "← シート名と同じ名前にする（講師）"
    ws["B2"] = "黄色のセルが入力欄。講師：C3〜C7。学習者：実績の行の「開始日・終了日・進捗率・ステータス・備考」"
    ws["B2"].font = Font(size=9, color="7F7F7F")
    inputs = [("開始日", SAMPLE_START if sample else None, "yyyy/m/d"), ("平日の学習時間(h/日)", WEEKDAY_H, "0.0"),
              ("休日の学習時間(h/日)", WEEKEND_H, "0.0"), ("週次レビュー(h/週)", REVIEW_H, "0.0"), ("レビューの曜日", "日", "@")]
    for i, (label, val, fmt) in enumerate(inputs):
        r = 3 + i
        ws.cell(r, 2, label).font = Font(bold=True)
        c = ws.cell(r, 3, val)
        c.fill = FILL_INPUT
        c.number_format = fmt
        c.border = Border(left=THIN, right=THIN, top=THIN, bottom=THIN)
    ws["D3"] = '=IF($C$3="","",$C$3-WEEKDAY($C$3,3))'
    ws["D3"].number_format = '"第1週の月曜 "yyyy/m/d'
    ws["B8"] = "今日までの予定の累計(h)"
    ws["C8"] = f'=IF($C$3="",0,IFERROR(INDEX({cums},MATCH(TODAY(),{dates},1)),0))'
    ws["C8"].number_format = "0.0"

    # ---- 自動の集計 ----
    plan_h = f'SUMPRODUCT(({rng("D")}="予定")*{rng("M")})'
    summary = [
        ("全体進捗率（実績）", "actual", f'=IFERROR(SUMIFS({rng("O")},{rng("D")},"実績")/{plan_h},0)', "0.0%"),
        ("予定進捗率", "plan", f'=IFERROR(SUMIFS({rng("O")},{rng("D")},"予定")/{plan_h},0)', "0.0%"),
        ("進捗差（ポイント）", "diff", f'={SUM["actual"]}-{SUM["plan"]}', '+0.0%;-0.0%;0.0%'),
        ("進捗差（時間）＋先行 −遅れ", "diff_h", f'={SUM["diff"]}*{SUM["total_h"]}', '+0.0"h";-0.0"h";0.0"h"'),
        ("予定終了日", "end", f'=IFERROR(_xlfn.MAXIFS({rng("F")},{rng("D")},"予定"),"")', "yyyy/m/d"),
        ("完了した項目数", "done", f'=COUNTIFS({rng("D")},"実績",{rng("H")},"完了")', "0"),
        ("遅延中の項目数", "delayed", f'=COUNTIF({rng("J")},"遅延中")', "0"),
        ("標準学習時間の合計(h)", "total_h", f"={plan_h}", "0"),
        ("最大の遅延日数", "max_delay", f'=MAX({rng("K")})', "0"),
    ]
    for label, key, f, fmt in summary:
        vc = SUM[key]
        lc = "I" + vc[1:]
        ws[lc] = label
        ws[lc].font = Font(bold=True)
        ws[lc].alignment = Alignment(horizontal="right")
        ws[vc] = f
        ws[vc].number_format = fmt
        ws[vc].font = Font(bold=True, color=NAVY)

    # ---- 日付ヘッダー ----
    ws.cell(R_DATE, C_SENT).value = '=IF($C$3="","",$D$3-1)'
    ws.cell(R_DATE, C_SENT).number_format = "d"
    ws.cell(R_CAP, C_SENT).value = 0
    ws.cell(R_CUM, C_SENT).value = 0
    ws.cell(R_CAP, C_ITEM, "その日の学習時間(h) →").alignment = Alignment(horizontal="right")
    ws.cell(R_CUM, C_ITEM, "累計(h) →").alignment = Alignment(horizontal="right")
    for k in range(GANTT_DAYS):
        col = C_G0 + k
        c, p = L(col), L(col - 1)
        ws.cell(R_DATE, col, f'=IF($C$3="","",{p}{R_DATE}+1)').number_format = "d"
        ws.cell(R_MONTH, col, f'=IF({c}{R_DATE}="","",IF(OR({c}{R_DATE}=$D$3,DAY({c}{R_DATE})=1),TEXT({c}{R_DATE},"yyyy/m"),""))')
        ws.cell(R_WEEKDAY, col,
                f'=IF({c}{R_DATE}="","",IF(COUNTIF({HOL},{c}{R_DATE})>0,"祝",CHOOSE(WEEKDAY({c}{R_DATE},2),"月","火","水","木","金","土","日")))')
        ws.cell(R_CAP, col,
                f'=IF({c}{R_DATE}="",0,IF({c}{R_DATE}<$C$3,0,MAX(0,IF(OR({c}{R_WEEKDAY}="土",{c}{R_WEEKDAY}="日",{c}{R_WEEKDAY}="祝"),$C$5,$C$4)'
                f'-IF(WEEKDAY({c}{R_DATE},2)=IF($C$7="土",6,7),$C$6,0))))')
        ws.cell(R_CUM, col, f"={p}{R_CUM}+{c}{R_CAP}")
        for r in (R_MONTH, R_DATE, R_WEEKDAY, R_CAP):
            ws.cell(r, col).alignment = Alignment(horizontal="center")
            ws.cell(r, col).font = Font(size=8)
        ws.cell(R_CUM, col).font = Font(size=8, color="7F7F7F")
        ws.column_dimensions[L(col)].width = 2.9

    # ---- 表の見出し ----
    heads = {C_CH: "Chapter", C_ITEM: "項目", C_KIND: "区分", C_S: "開始日", C_E: "終了日", C_PROG: "進捗率", C_STATUS: "ステータス",
             C_NOTE: "備考", C_JUDGE: "遅延判定", C_DELAY: "遅延日数", C_CAT: "区分", C_HOURS: "標準(h)", C_OFFSET: "開始(h)"}
    for col, h in heads.items():
        c = ws.cell(R_HEAD, col, h)
        style_cell(c, True, FILL_HEAD)
    ws.cell(R_HEAD, C_ID, "項目ID")

    # ---- 本体 ----
    r = R_FIRST
    chapters, actual_rows, plan_rows, chapter_rows = [], [], [], []
    prev_ch = None
    for it in rows:
        if it["章ID"] != prev_ch:
            prev_ch = it["章ID"]
            chapter_rows.append(r)
            ws.cell(r, C_ID, it["章ID"])
            ws.cell(r, C_CH, f"=INDEX({CUR}!$B$2:$B$200,MATCH($A{r},{CUR}!$A$2:$A$200,0))")
            ws.cell(r, C_ITEM, "章の 進捗率 ／ 予定 ／ 差(h) →")
            m = f'(LEFT($A${R_FIRST}:$A${R_LAST},LEN($A{r})+1)=$A{r}&"-")'
            chour = f'SUMPRODUCT({m}*({rng("D")}="予定")*{rng("M")})'
            ws.cell(r, C_PROG, f'=IFERROR(SUMPRODUCT({m}*({rng("D")}="実績")*{rng("O")})/{chour},0)').number_format = "0%"
            ws.cell(r, C_STATUS, f'=IFERROR(SUMPRODUCT({m}*({rng("D")}="予定")*{rng("O")})/{chour},0)').number_format = "0%"
            ws.cell(r, C_NOTE, f"=(G{r}-H{r})*{chour}").number_format = '+0.0"h";-0.0"h";0.0"h"'
            for col in range(C_CH, C_NOTE + 1):
                style_cell(ws.cell(r, col), True, FILL_CH, "FFFFFF")
            for col in range(C_JUDGE, C_G1 + 1):
                ws.cell(r, col).fill = PatternFill("solid", fgColor="D9E1F2")
            ws.cell(r, C_NOTE).alignment = Alignment(horizontal="left")
            r += 1
        pr, ar = r, r + 1
        plan_rows.append(pr)
        actual_rows.append(ar)
        for rr, kind in ((pr, "予定"), (ar, "実績")):
            ws.cell(rr, C_ID, it["項目ID"])
            ws.cell(rr, C_KIND, kind).alignment = Alignment(horizontal="center")
            look = lambda col: f"INDEX({CUR}!${col}$2:${col}$200,MATCH($A{rr},{CUR}!$C$2:$C$200,0))"
            ws.cell(rr, C_CAT, f"={look('I')}")
            ws.cell(rr, C_HOURS, f"={look('E')}")
            ws.cell(rr, C_OFFSET, f"={look('F')}")
        look_p = lambda col: f"INDEX({CUR}!${col}$2:${col}$200,MATCH($A{pr},{CUR}!$C$2:$C$200,0))"
        ws.cell(pr, C_CH, f"=INDEX({CUR}!$B$2:$B$200,MATCH($A{pr},{CUR}!$C$2:$C$200,0))")
        ws.cell(pr, C_ITEM, f'="【"&$L{pr}&"】"&{look_p("D")}')
        ws.cell(pr, C_S, f'=IF($C$3="","",IFERROR(INDEX({dates},MATCH($N{pr},{cums},1)+1),""))').number_format = "m/d"
        ws.cell(pr, C_E, f'=IF($C$3="","",IFERROR(INDEX({dates},MATCH($N{pr}+$M{pr}-0.001,{cums},1)+1),""))').number_format = "m/d"
        ws.cell(pr, C_PROG, f"=IF($M{pr}=0,0,MIN($M{pr},MAX(0,$C$8-$N{pr}))/$M{pr})").number_format = "0%"
        ws.cell(pr, C_NOTE, f'={look_p("G")}&""')
        ws.cell(pr, C_WP, f"=$M{pr}*$G{pr}")
        ws.cell(ar, C_WP, f"=$M{ar}*$G{ar}")
        for col in (C_S, C_E, C_PROG):
            ws.cell(pr, col).font = Font(color="2F5496")
        # 実績の行：入力欄
        for col in (C_S, C_E, C_PROG, C_STATUS, C_NOTE):
            c = ws.cell(ar, col)
            c.fill = FILL_INPUT
            c.border = Border(left=THIN, right=THIN, top=THIN, bottom=THIN)
        ws.cell(ar, C_S).number_format = ws.cell(ar, C_E).number_format = "m/d"
        ws.cell(ar, C_PROG).number_format = "0%"
        PE, AS, AE, ST, PG = f"$F{pr}", f"$E{ar}", f"$F{ar}", f"$H{ar}", f"$G{ar}"
        ws.cell(ar, C_JUDGE,
                f'=IF($C$3="","",IF(OR(AND({ST}="完了",{AE}=""),AND({ST}="未着手",{AS}<>""),AND({PG}>=1,{ST}<>"完了")),"入力不備",'
                f'IF({ST}="完了",IF(OR({PE}="",{AE}<={PE}),"期限内完了","遅延完了"),IF(AND({PE}<>"",{PE}<TODAY()),"遅延中","遅延なし"))))')
        ws.cell(ar, C_DELAY,
                f'=IF(OR($J{ar}="遅延中",$J{ar}="遅延完了"),COUNTIFS({dates},">"&{PE},{dates},"<="&IF($J{ar}="遅延中",TODAY(),{AE}),{caps},">0"),0)')
        r += 2
    last = r - 1

    # ---- 入力規則 ----
    ar_sq = lambda col: [f"{col}{x}" for x in actual_rows]
    dv = DataValidation(type="list", formula1='"未着手,進行中,保留,完了"', allow_blank=True)
    [dv.add(c) for c in ar_sq("H")]
    dv_pct = DataValidation(type="decimal", operator="between", formula1="0", formula2="1", allow_blank=True,
                            error="進捗率は 0〜100% で入力してください", errorTitle="進捗率")
    [dv_pct.add(c) for c in ar_sq("G")]
    dv_date = DataValidation(type="date", operator="greaterThan", formula1="43831", allow_blank=True,
                             error="日付で入力してください", errorTitle="日付")
    [dv_date.add(c) for c in ar_sq("E")]
    dv_end = DataValidation(type="custom", formula1=f"=OR(F{actual_rows[0]}=\"\",E{actual_rows[0]}=\"\",F{actual_rows[0]}>=E{actual_rows[0]})",
                            allow_blank=True, errorStyle="warning", error="終了日が開始日より前になっています", errorTitle="終了日")
    [dv_end.add(c) for c in ar_sq("F")]
    dv_day = DataValidation(type="list", formula1='"土,日"', allow_blank=False)
    dv_day.add("C7")
    for d in (dv, dv_pct, dv_date, dv_end, dv_day):
        ws.add_data_validation(d)

    # ---- 条件付き書式（ガント）----
    body = f"{g0}{R_FIRST}:{g1}{R_LAST}"
    top = f"{g0}{R_MONTH}:{g1}{R_LAST}"
    base = f'AND($D{R_FIRST}="予定",{g0}${R_DATE}<>"",$E{R_FIRST}<>"",$F{R_FIRST}<>"",{g0}${R_DATE}>=$E{R_FIRST},{g0}${R_DATE}<=$F{R_FIRST},{g0}${R_CAP}>0'
    # 実績（緑）：終了日が空なら今日まで。未着手（開始日が空）は描かない。
    # 予定より先行して、開始日が今日より未来でも描く（終了日が空のときは開始日の1日だけ）
    ws.conditional_formatting.add(body, FormulaRule(
        formula=[f'AND($D{R_FIRST}="実績",{g0}${R_DATE}<>"",$E{R_FIRST}<>"",{g0}${R_DATE}>=$E{R_FIRST},'
                 f'{g0}${R_DATE}<=IF($F{R_FIRST}<>"",$F{R_FIRST},MAX(TODAY(),$E{R_FIRST})))'],
        fill=PatternFill("solid", bgColor="70AD47", fgColor="70AD47"), stopIfTrue=True))
    for kind, color in (("必須", "2F5496"), ("推奨", "5B9BD5"), ("発展", "BDD7EE"), ("バッファ", "A6A6A6")):
        ws.conditional_formatting.add(body, FormulaRule(formula=[f'{base},$L{R_FIRST}="{kind}")'],
                                                        fill=PatternFill("solid", bgColor=color, fgColor=color), stopIfTrue=True))
    ws.conditional_formatting.add(top, FormulaRule(formula=[f"{g0}${R_DATE}=TODAY()"],
                                                   fill=PatternFill("solid", bgColor="FFE699", fgColor="FFE699")))
    ws.conditional_formatting.add(top, FormulaRule(
        formula=[f'OR({g0}${R_WEEKDAY}="土",{g0}${R_WEEKDAY}="日",{g0}${R_WEEKDAY}="祝")'],
        fill=PatternFill("solid", bgColor="EDEDED", fgColor="EDEDED")))
    # 遅延判定の色
    jr = f"J{R_FIRST}:J{R_LAST}"
    for text, color in (("遅延中", "F8CBAD"), ("遅延完了", "FFE699"), ("期限内完了", "C6E0B4"), ("入力不備", "FF9999")):
        ws.conditional_formatting.add(jr, CellIsRule(operator="equal", formula=[f'"{text}"'], fill=PatternFill("solid", bgColor=color, fgColor=color)))
    ws.conditional_formatting.add(f"I{R_FIRST}:I{R_LAST}", FormulaRule(formula=[f'AND($A{R_FIRST}<>"",$D{R_FIRST}="")'], font=Font(bold=True, color="FFFFFF")))

    # ---- 体裁 ----
    for col, w in {"A": 9, "B": 20, "C": 46, "D": 5, "E": 7, "F": 7, "G": 7, "H": 10, "I": 34, "J": 11, "K": 6, "L": 8, "M": 7, "N": 7, "O": 2}.items():
        ws.column_dimensions[col].width = w
    ws.column_dimensions["O"].width = 2
    ws.column_dimensions["P"].width = 2
    for col in ("A", "L", "M", "N", "O", "P"):
        ws.column_dimensions[col].hidden = True
    ws.freeze_panes = f"D{R_FIRST}"
    return {"actual_rows": actual_rows, "plan_rows": plan_rows, "chapter_rows": chapter_rows, "last": last}


def build_overview(ws, chapters):
    """全体進捗一覧。学習者の行は、A列にシート名を入れると、各シートの値を自動で集める。"""
    ws.title = "全体進捗一覧"
    ws.sheet_view.showGridLines = False
    ws["A1"] = "全体進捗一覧"
    style_cell(ws["A1"], True, size=16, color=NAVY)
    ws["A2"] = "A列にシート名を入れると、各学習者のシートから自動で集計される（講師のみ編集）。黄色のセルは入力欄。"
    ws["A2"].font = Font(size=9, color="7F7F7F")
    FIRST, LASTR, HEAD, IDROW = 24, 73, 23, 22
    n_ch = len(chapters)
    # 集約カード
    cards = [("A4", "学習者数", "B4", f'=COUNTIF($A${FIRST}:$A${LASTR},"?*")', "0"),
             ("D4", "平均進捗率", "E4", f'=IFERROR(AVERAGE($D${FIRST}:$D${LASTR}),0)', "0.0%"),
             ("G4", "遅れの学習者数", "H4", f'=COUNTIF($H${FIRST}:$H${LASTR},"遅れ")', "0")]
    for lc, label, vc, f, fmt in cards:
        ws[lc] = label
        ws[lc].font = Font(bold=True)
        ws[vc] = f
        ws[vc].number_format = fmt
        ws[vc].font = Font(bold=True, size=14, color=NAVY)
    ws["A6"] = "注意の基準（進捗差が この時間以下）"
    ws["A7"] = "遅れの基準（進捗差が この時間以下）"
    ws["C6"], ws["C7"] = -5, -18
    for c in ("C6", "C7"):
        ws[c].fill = FILL_INPUT
        ws[c].number_format = '0"h"'
    ws["D6"] = "先行の基準は、注意の基準の逆（＋5時間以上）。標準の遅れの基準＝標準の学習時間の1週間分"
    ws["D6"].font = Font(size=9, color="7F7F7F")

    # 要フォロー
    ws["A9"] = "【要フォロー】信号が「遅れ」「注意」の学習者（遅れの大きい順に最大10人）"
    ws["A9"].font = Font(bold=True, color="C00000")
    for i, h in enumerate(["順位", "学習者", "信号", "進捗差(時間)", "遅延中の項目"], 1):
        style_cell(ws.cell(10, i, h), True, FILL_HEAD)
    helper = 4 + 3 + 1  # 後で決める列（下で上書き）
    # 章ブロックの列
    c_ch0 = 14
    c_diff0 = c_ch0 + n_ch
    c_help = c_diff0 + n_ch
    keyrng = f"${L(c_help)}${FIRST}:${L(c_help)}${LASTR}"
    for k in range(1, 11):
        r = 10 + k
        ws.cell(r, 1, k)
        ws.cell(r, 2, f'=IFERROR(INDEX($A${FIRST}:$A${LASTR},MATCH(SMALL({keyrng},$A{r}),{keyrng},0)),"")')
        ws.cell(r, 3, f'=IFERROR(INDEX($H${FIRST}:$H${LASTR},MATCH(SMALL({keyrng},$A{r}),{keyrng},0)),"")')
        ws.cell(r, 4, f'=IFERROR(INDEX($G${FIRST}:$G${LASTR},MATCH(SMALL({keyrng},$A{r}),{keyrng},0)),"")').number_format = '+0.0"h";-0.0"h";0.0"h"'
        ws.cell(r, 5, f'=IFERROR(INDEX($J${FIRST}:$J${LASTR},MATCH(SMALL({keyrng},$A{r}),{keyrng},0)),"")')

    # 本表の見出し
    heads = ["学習者（シート名）", "開始日", "予定終了日", "実績進捗率", "予定進捗率", "進捗差(pt)", "進捗差(時間)", "信号",
             "完了した項目", "遅延中の項目", "最大遅延日数", "学習状況", "シート"]
    for i, h in enumerate(heads, 1):
        style_cell(ws.cell(HEAD, i, h), True, FILL_HEAD)
    ws.cell(HEAD - 1, c_ch0, "章ごとの進捗率").font = Font(bold=True)
    ws.cell(HEAD - 1, c_diff0, "章ごとの予定との差（時間）＋先行 −遅れ").font = Font(bold=True)
    for j, (cid, cname) in enumerate(chapters):
        ws.cell(IDROW, c_ch0 + j, cid)
        ws.cell(IDROW, c_diff0 + j, cid)
        for base in (c_ch0, c_diff0):
            style_cell(ws.cell(HEAD, base + j, cname.split(" ")[0]), True, FILL_HEAD, align="center")
            ws.cell(IDROW, base + j).font = Font(size=8, color="A6A6A6")
    ws.cell(HEAD, c_help, "並び替えの鍵")
    ws.cell(IDROW, 1, "章ID →").font = Font(size=8, color="A6A6A6")

    for r in range(FIRST, LASTR + 1):
        ws.cell(r, 1).fill = FILL_INPUT
        a = f"$A{r}"
        ind = lambda cell: f'INDIRECT("\'"&{a}&"\'!{cell}")'
        f = lambda cell, fmt=None: (f'=IF({a}="","",IFERROR({ind(cell)},""))', fmt)
        spec = {
            2: f("C3", "yyyy/m/d"), 3: f(SUM["end"], "yyyy/m/d"), 4: f(SUM["actual"], "0.0%"), 5: f(SUM["plan"], "0.0%"),
            6: f(SUM["diff"], "+0.0%;-0.0%;0.0%"), 7: f(SUM["diff_h"], '+0.0"h";-0.0"h";0.0"h"'),
            9: f(SUM["done"], "0"), 10: f(SUM["delayed"], "0"), 11: f(SUM["max_delay"], "0"),
        }
        for col, (formula, fmt) in spec.items():
            c = ws.cell(r, col, formula)
            if fmt:
                c.number_format = fmt
        ws.cell(r, 8, f'=IF({a}="","",IF(G{r}="","",IF(G{r}<=$C$7,"遅れ",IF(G{r}<=$C$6,"注意",IF(G{r}>=-$C$6,"先行","順調")))))')
        ws.cell(r, 12, f'=IF({a}="","",IF(D{r}="","",IF(D{r}>=1,"完了",IF(J{r}>0,"遅延中",IF(H{r}="先行","先行","予定どおり")))))')
        ws.cell(r, 13, f'=IF({a}="","",HYPERLINK("#\'"&{a}&"\'!A1","開く"))')
        for j in range(n_ch):
            idc = f"{L(c_ch0 + j)}${IDROW}"
            for base, col_name, fmt in ((c_ch0, "G", "0%"), (c_diff0, "I", '+0.0;-0.0;0.0')):
                formula = (f'=IF({a}="","",IFERROR(INDEX(INDIRECT("\'"&{a}&"\'!${col_name}${R_FIRST}:${col_name}${R_LAST}"),'
                           f'MATCH({L(base + j)}${IDROW},INDIRECT("\'"&{a}&"\'!$A${R_FIRST}:$A${R_LAST}"),0)),""))')
                ws.cell(r, base + j, formula).number_format = fmt
        ws.cell(r, c_help, f'=IF(OR(H{r}="遅れ",H{r}="注意"),G{r}+ROW()/1000000,"")').font = Font(color="BFBFBF", size=8)

    # 条件付き書式
    sig = f"H{FIRST}:H{LASTR}"
    for text, color in (("遅れ", "F4B084"), ("注意", "FFE699"), ("順調", "C6E0B4"), ("先行", "9BC2E6")):
        ws.conditional_formatting.add(sig, CellIsRule(operator="equal", formula=[f'"{text}"'], fill=PatternFill("solid", bgColor=color, fgColor=color)))
        ws.conditional_formatting.add("C11:C20", CellIsRule(operator="equal", formula=[f'"{text}"'], fill=PatternFill("solid", bgColor=color, fgColor=color)))
    ws.conditional_formatting.add(f"{L(c_ch0)}{FIRST}:{L(c_ch0 + n_ch - 1)}{LASTR}",
                                  ColorScaleRule(start_type="num", start_value=0, start_color="FFFFFF", end_type="num", end_value=1, end_color="63BE7B"))
    dr = f"{L(c_diff0)}{FIRST}:{L(c_diff0 + n_ch - 1)}{LASTR}"
    ws.conditional_formatting.add(dr, CellIsRule(operator="greaterThan", formula=["0.05"], font=Font(color="00B050", bold=True)))
    ws.conditional_formatting.add(dr, CellIsRule(operator="lessThan", formula=["-0.05"], font=Font(color="C00000", bold=True)))

    for col, w in {1: 20, 2: 11, 3: 11, 4: 11, 5: 11, 6: 11, 7: 12, 8: 8, 9: 10, 10: 10, 11: 11, 12: 12, 13: 8}.items():
        ws.column_dimensions[L(col)].width = w
    for j in range(2 * n_ch):
        ws.column_dimensions[L(c_ch0 + j)].width = 6.5
    ws.column_dimensions[L(c_help)].hidden = True
    ws.freeze_panes = f"B{FIRST}"
    return {"first": FIRST, "last": LASTR, "ch0": c_ch0, "diff0": c_diff0}


def build_xlsx(rows, path):
    wb = Workbook()
    chapters = []
    for r in rows:
        if r["章ID"].startswith("CH") and (r["章ID"], r["章名"]) not in chapters:
            chapters.append((r["章ID"], r["章名"]))
    hol_list = jp_holidays(dt.date(2026, 1, 1), dt.date(2027, 12, 31))
    ov = wb.active
    meta = build_overview(ov, chapters)
    build_curriculum_sheet(wb.create_sheet(), rows)
    build_holiday_sheet(wb.create_sheet(), hol_list)
    tpl_meta = build_learner_sheet(wb.create_sheet(), "テンプレート", rows, sample=False)
    build_learner_sheet(wb.create_sheet(), "学習者A", rows, sample=True)
    ov["A24"] = "学習者A"  # サンプルの行
    wb.save(path)
    return meta, tpl_meta


# ---------------------------------------------------------------- 03_gantt-learning.md
def build_gantt_md(rows, path):
    hol = {d for d, _ in jp_holidays(SAMPLE_START, SAMPLE_START + dt.timedelta(days=400))}
    sched = schedule(rows, SAMPLE_START, hol, rv_day="日")
    wk = week_table(rows)
    lines = ["# 長期版のガントチャート（共有用）", "",
             "- 週20時間（平日2h×5＋休日5h×2。うち週次レビュー2h）で、**22週（約5か月）**。",
             "- この図は、**開始日を 2026-11-16（月）と仮に置いた例**です。実際の日付は、スプレッドシート（`gantt-template.xlsx`）に開始日と学習時間を入れると自動で決まります（[04_gantt-spreadsheet.md](04_gantt-spreadsheet.md)）。",
             "- このファイルは `plan-master.csv` から `tools/long-term/build.py` が作ります。直接は書き換えません。", "",
             "## 凡例", "", "| 表示 | 意味 |", "|---|---|",
             "| 赤いバー（crit） | 必須 |", "| 明るいバー（active） | 推奨・発展 |", "| 灰色のバー（done） | バッファ・復習日 |", "",
             "## ガントチャート（Mermaid）", "", "```mermaid", "gantt", "    title 長期版 22週（開始日を 2026-11-16 とした例）",
             "    dateFormat YYYY-MM-DD", "    axisFormat %m/%d", "    todayMarker off"]
    cur = None
    for r, (s, e), w in zip(rows, sched, wk):
        if r["章ID"] != cur:
            cur = r["章ID"]
            lines += ["", f"    section {r['章名']}"]
        tag = {"必須": "crit, ", "推奨": "active, ", "発展": "active, ", "バッファ": "done, "}[r["区分"]]
        name = f"{r['区分']} {r['項目名']}".replace(":", "：").replace("・", "・")
        # 終了日が開始日と同じだと幅0のバーになるため、終了日を含めた日数で書く
        lines.append(f"    {name} :{tag}{s.isoformat()}, {(e - s).days + 1}d")
    lines += ["```", "", "## 週ごとの表（学習18時間＋週次レビュー2時間）", "",
              "| 週 | 学習する項目（週をまたぐ項目は、両方の週に載せる） |", "|---|---|"]
    n_weeks = max(x["end_week"] for x in wk)
    for w in range(1, n_weeks + 1):
        items = [f"{x['id']} {x['name']}（{x['kind']}・{x['hours']:g}h）" for x in wk if x["start_week"] <= w <= x["end_week"]]
        lines.append(f"| 第{w}週 | " + "<br>".join(items) + " |")
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return wk



# ---------------------------------------------------------------- 01_weekly-curriculum.md・02 の章ごとの表
CHECKPOINTS = {3: "チェックポイント0（Ch1 まとめ）", 7: "チェックポイント1（Ch2 まとめ・Java 総合課題）",
               15: "チェックポイント2（Ch7 まで）", 22: "最終レビュー・リリース PR"}
EVENT_WORDS = ("配付", "Pull Request", "Issue", "conflict", "pull", "チェックポイント", "最終レビュー", "リリース")


def build_weekly_md(rows, wk, path):
    by_id = {r["項目ID"]: r for r in rows}
    n_weeks = max(x["end_week"] for x in wk)
    out = ["# 長期版 週次カリキュラム（5か月・22週）", "",
           "- 学習時間は**週20時間**（平日2h×5日＋休日5h×2日）。うち**週次レビュー2時間、学習18時間**です。時間の配分は、学習者ごとに変えられます（スプレッドシートの入力欄。[04_gantt-spreadsheet.md](04_gantt-spreadsheet.md)）。",
           "- 内容・教材・課題・講師とのやり取りは、12週版（[原版](../plan/01_weekly-curriculum.md)）と同じです。**変わるのは、1日あたりの時間と、日程を「第N週」で表すことだけ**です。教材の中の日付（「10/16（金）」など）は、「第N週」で読み替えてください。",
           "- このファイルは `plan-master.csv` から `tools/long-term/build.py` が作ります。直接は書き換えません（直すときは plan-master.csv を直して、build.sh を実行する）。", "",
           "## 1週間の標準の使い方", "",
           "| 曜日 | 時間 | 学習の中身 |", "|---|---|---|",
           "| 月〜金 | 各2時間 | 教材を読み、手を動かす（説明 → サンプル → 小演習）。終わりの10分で、コミット・push と日報 |",
           "| 土または日（週次レビューの日） | 5時間（学習3時間＋レビュー2時間） | 課題に取り組む。レビューで、1週間のコードを説明する |",
           "| 日または土（もう一方） | 5時間 | 課題・実務形式の課題・復習・遅れの取り戻し |", "",
           "- 週次レビューの曜日は、学習者と講師の都合で土日のどちらかに決めます（学習者ごとに変えてよい。スプレッドシートの「レビューの曜日」）。",
           "- 週によって、レビューが無い（バッファ・予備）日は、その時間を学習に使います。", "",
           "## 週ごとの内容", "",
           "| 週 | 章 | 学習する項目（時間） | 区切り・講師とのやり取り |", "|---|---|---|---|"]
    for w in range(1, n_weeks + 1):
        items = [x for x in wk if x["start_week"] <= w <= x["end_week"]]
        chs = []
        for x in items:
            nm = by_id[x["id"]]["章名"]
            if nm not in chs:
                chs.append(nm)
        listing = "<br>".join(f"{x['id']} {x['name']}（{x['kind']}・{x['hours']:g}h" + ("・次の週へ続く" if x["end_week"] > w else "") + "）" for x in items)
        events = []
        if w in CHECKPOINTS:
            events.append(f"**{CHECKPOINTS[w]}**")
        for x in items:
            note = by_id[x["id"]]["備考"]
            if x["start_week"] == w and any(k in note for k in EVENT_WORDS) and "チェックポイント" not in note and "最終レビュー" not in note:
                events.append(f"{x['id']}：{note}")
        out.append(f"| 第{w}週 | {'<br>'.join(chs)} | {listing} | {'<br>'.join(events)} |")
    out += ["", "※ 第10週・第16週は、バッファ（復習と遅れの吸収）が入ります。第7週・第18週の復習日は、原版の復習日にあたります。",
            "※ 発展課題（2次元配列・EXPLAIN・@DataJpaTest など。原版では週末のバッファで行っていたもの）は、計画に入っていません。バッファの時間や、時間が余ったときに、任意で取り組みます。"]
    path.write_text("\n".join(out) + "\n", encoding="utf-8")


def chapter_table(rows, wk):
    total = sum(r["h"] for r in rows)
    lines = ["| 章 | 学習時間 | 割合 | 週 | 項目数 |", "|---|---|---|---|---|"]
    seen = []
    for r in rows:
        if r["章ID"] not in seen:
            seen.append(r["章ID"])
    for cid in seen:
        its = [r for r in rows if r["章ID"] == cid]
        ws_ = [x for x in wk if x["chapter"] == cid]
        h = sum(r["h"] for r in its)
        a, b = min(x["start_week"] for x in ws_), max(x["end_week"] for x in ws_)
        lines.append(f"| {its[0]['章名']} | {h:g}h | {h / total:.0%} | 第{a}週" + (f"〜第{b}週" if b > a else "") + f" | {len(its)} |")
    lines.append(f"| **合計** | **{total:g}h** | 100% | 第1週〜第{max(x['end_week'] for x in wk)}週 | {len(rows)} |")
    return "\n".join(lines)


def fill_markers(path, name, text):
    """02_study-plan.md の <!-- BEGIN name --> と <!-- END name --> の間を、生成した表に置き換える。"""
    if not path.exists():
        return
    s = path.read_text(encoding="utf-8")
    b, e = f"<!-- BEGIN {name} -->", f"<!-- END {name} -->"
    if b in s and e in s:
        s = s[: s.index(b) + len(b)] + "\n" + text + "\n" + s[s.index(e):]
        path.write_text(s, encoding="utf-8")


def main():
    rows = read_master()
    total = sum(r["h"] for r in rows)
    weeks = total / WEEK_STUDY_H
    assert abs(weeks - round(weeks)) < 1e-9, f"合計 {total}h が週の学習時間 {WEEK_STUDY_H}h の整数倍ではありません"
    ids = [r["項目ID"] for r in rows]
    assert len(ids) == len(set(ids)), "項目ID が重複しています"
    print(f"項目 {len(rows)}・合計 {total:g}h＝{WEEK_STUDY_H}h × {weeks:g}週")
    wk = build_gantt_md(rows, OUT / "03_gantt-learning.md")
    build_weekly_md(rows, wk, OUT / "01_weekly-curriculum.md")
    fill_markers(OUT / "02_study-plan.md", "chapters", chapter_table(rows, wk))
    build_xlsx(rows, OUT / "gantt-template.xlsx")
    dist = ROOT / "dist"
    dist.mkdir(exist_ok=True)
    (dist / "long-term-weeks.json").write_text(json.dumps(wk, ensure_ascii=False, indent=1), encoding="utf-8")
    print("作りました：gantt-template.xlsx・03_gantt-learning.md・dist/long-term-weeks.json")


if __name__ == "__main__":
    sys.exit(main())
