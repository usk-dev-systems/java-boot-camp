"""フロントエンドの見た目を確かめるための模擬サーバー（学習者には配付しない。take.py から起動する）。

仕様書 03-api.md の形でサンプルデータを返す。環境変数 MODE で場面を切り替える。
- admin / manager / employee：Ch7 以降。それぞれ管理者・上長（開発部）・一般社員（開発部）がログイン中
- noauth：Ch5〜Ch6 の段階。認証がなく、社員の API だけが実装済み（ほかは 404）
- loggedout：Ch7 以降で、ログインしていない（API は 401）
"""
import json, os, re, sys
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlparse, parse_qs

STATIC = sys.argv[1]
MODE = os.environ.get("MODE", "admin")

DEPTS = [{"id": 1, "code": "D01", "name": "人事部", "extension": "1001"}, {"id": 2, "code": "D02", "name": "開発部", "extension": "2001"},
         {"id": 3, "code": "D03", "name": "営業部", "extension": "3001"}, {"id": 4, "code": "D04", "name": "経理部", "extension": None}]
NAMES = ["山田 太郎", "佐藤 花子", "鈴木 一郎", "高橋 美咲", "田中 健太", "伊藤 由美", "渡辺 翔", "小林 さくら", "加藤 大輔", "吉田 真由",
         "山本 隆", "中村 彩", "松本 拓也", "井上 陽子", "木村 誠", "林 美穂", "清水 健一", "山口 千尋", "森 大樹", "池田 恵",
         "橋本 直人", "阿部 優花", "石川 浩", "山下 理恵", "中島 亮", "前田 愛", "藤田 賢"]
DEPT_OF = [1, 2, 2, 1, 3, 3, 2, 2, 3, 1, 2, 3, 2, 1, 3, 2, 2, 3, 1, 2, 3, 2, 3, 1, 2, 3, 2]
ROLE_OF = {1: "ADMIN", 2: "MANAGER", 4: "MANAGER", 6: "MANAGER"}
EMPS = [{"id": i + 1, "employeeCode": "E%03d" % (i + 1), "name": n, "email": "user%d@example.com" % (i + 1), "role": ROLE_OF.get(i + 1, "EMPLOYEE"),
         "departmentId": DEPT_OF[i], "departmentName": DEPTS[DEPT_OF[i] - 1]["name"], "hiredOn": "20%02d-04-01" % (15 + i % 11)} for i, n in enumerate(NAMES)]
TYPES = [{"id": 1, "code": "EXPENSE", "name": "経費精算", "requiresAmount": True, "requiresPeriod": False},
         {"id": 2, "code": "LEAVE", "name": "休暇", "requiresAmount": False, "requiresPeriod": True},
         {"id": 3, "code": "PURCHASE", "name": "備品購入", "requiresAmount": True, "requiresPeriod": False}]
LABEL = {"APPLIED": "申請中", "APPROVED": "承認済み", "REJECTED": "却下", "WITHDRAWN": "取り下げ"}
def req(i, applicant, t, title, amount, start, end, status, applied, approver=None, comment=None, content=None):
    e = EMPS[applicant - 1]
    return {"id": i, "applicantId": applicant, "applicantName": e["name"], "departmentName": e["departmentName"], "requestTypeCode": TYPES[t-1]["code"],
            "requestTypeName": TYPES[t-1]["name"], "title": title, "content": content, "amount": amount, "startDate": start, "endDate": end,
            "status": status, "statusLabel": LABEL[status], "appliedAt": applied, "approverName": EMPS[approver-1]["name"] if approver else None,
            "decidedAt": "2026-11-26T10:00:00" if approver else None, "decisionComment": comment}
REQS = [req(1, 3, 1, "客先訪問の交通費", 3200, None, None, "APPLIED", "2026-12-01T10:00:00", content="A社訪問（往復）"),
        req(2, 3, 2, "年末の休暇", None, "2026-12-28", "2026-12-30", "APPROVED", "2026-11-20T09:30:00", 2, content="帰省のため"),
        req(4, 7, 3, "モニターの購入", 32000, None, None, "REJECTED", "2026-11-25T11:00:00", 2, "予算超過のため", "作業用の2台目のモニター"),
        req(11, 13, 1, "客先訪問の交通費", 2400, None, None, "WITHDRAWN", "2026-11-18T16:00:00"),
        req(15, 20, 3, "ノートPCの購入<script>alert(1)</script>", 180000, None, None, "APPLIED", "2026-12-08T10:00:00", content="開発用PCの入れ替え")]
ME = {"admin": EMPS[0], "manager": EMPS[1], "employee": EMPS[2]}.get(MODE)

def page(items, q):
    p = int(q.get("page", ["0"])[0]); s = int(q.get("size", ["20"])[0])
    return {"content": items[p*s:(p+1)*s], "page": p, "size": s, "totalElements": len(items), "totalPages": (len(items) + s - 1) // s}

class H(SimpleHTTPRequestHandler):
    def __init__(self, *a, **k): super().__init__(*a, directory=STATIC, **k)
    def log_message(self, *a): pass
    def send_json(self, code, body):
        data = json.dumps(body, ensure_ascii=False).encode()
        self.send_response(code); self.send_header("Content-Type", "application/json"); self.send_header("Content-Length", str(len(data))); self.end_headers(); self.wfile.write(data)
    def not_found(self): self.send_json(404, {"timestamp": "x", "status": 404, "error": "Not Found", "path": self.path})
    def do_GET(self):
        u = urlparse(self.path); q = parse_qs(u.query); p = u.path
        if not p.startswith("/api/"): return super().do_GET()
        if MODE == "loggedout": return self.send_json(401, {"status": 401, "message": "ログインしてください", "fieldErrors": []})
        if MODE == "noauth" and not p.startswith("/api/employees"): return self.not_found()
        if p == "/api/me": return self.send_json(200, ME)
        if p == "/api/employees":
            items = [e for e in EMPS if q.get("name", [""])[0] in e["name"]]
            return self.send_json(200, items if MODE == "noauth" else page(items, q))
        m = re.fullmatch(r"/api/employees/(\d+)", p)
        if m: return self.send_json(200, EMPS[int(m[1]) - 1])
        if p == "/api/departments": return self.send_json(200, DEPTS)
        if p == "/api/request-types": return self.send_json(200, TYPES)
        if p == "/api/approval-requests/mine":
            mine = [r for r in REQS if r["applicantId"] == ME["id"]] if MODE == "employee" else REQS
            return self.send_json(200, page([r for r in mine if not q.get("status") or r["status"] == q["status"][0]], q))
        if p == "/api/approval-requests/pending":
            if MODE == "employee": return self.send_json(403, {"status": 403, "message": "この操作を行う権限がありません", "fieldErrors": []})
            return self.send_json(200, page([r for r in REQS if r["status"] == "APPLIED" and r["applicantId"] != ME["id"]], q))
        m = re.fullmatch(r"/api/approval-requests/(\d+)/histories", p)
        if m: return self.send_json(200, [{"actedAt": "2026-11-20T09:30:00", "actorName": "鈴木 一郎", "action": "APPLY", "actionLabel": "申請", "comment": None},
                                          {"actedAt": "2026-11-20T17:00:00", "actorName": "佐藤 花子", "action": "APPROVE", "actionLabel": "承認", "comment": "了解しました"}])
        m = re.fullmatch(r"/api/approval-requests/(\d+)", p)
        if m:
            r = [x for x in REQS if x["id"] == int(m[1])]
            return self.send_json(200, r[0]) if r else self.send_json(404, {"status": 404, "message": "申請（ID: %s）が見つかりません" % m[1], "fieldErrors": []})
        if p == "/api/reports/monthly-expenses": return self.send_json(200, [{"departmentName": "営業部", "count": 1, "totalAmount": 25000}, {"departmentName": "開発部", "count": 2, "totalAmount": 13800}])
        return self.not_found()
    def do_POST(self):
        if MODE == "loggedout": return self.send_json(401, {"status": 401, "message": "ログインしてください", "fieldErrors": []})
        if urlparse(self.path).path == "/api/departments":
            return self.send_json(400, {"status": 400, "message": "入力内容に誤りがあります", "fieldErrors": [{"field": "name", "message": "部署名を入力してください"}]})
        return self.not_found()

ThreadingHTTPServer(("0.0.0.0", int(os.environ.get("PORT", "8765"))), H).serve_forever()
