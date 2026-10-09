(async () => {
  const { el } = Layout;
  const context = await Layout.init("index");
  if (!context) {
    return;
  }
  const { user, authEnabled } = context;

  if (authEnabled) {
    document.getElementById("greeting").textContent = user.name + " さんのメニュー";
    document.getElementById("profile").textContent =
      user.departmentName + "・" + Layout.roleLabel(user.role) + "（社員番号 " + user.employeeCode + "）";
  } else {
    document.getElementById("profile").textContent = "ログインの機能はまだありません。すべてのメニューを表示しています。";
  }

  const ITEMS = [
    ["employees.html", "社員", "社員の一覧・詳細・登録"],
    ["departments.html", "部署", "部署の一覧・登録・編集・削除"],
    ["request-types.html", "申請種別", "経費精算・休暇などの申請種別の一覧・登録・編集・削除"],
    ["approval-request-form.html", "新規申請", "経費精算・休暇・備品購入などを申請する"],
    ["my-approval-requests.html", "自分の申請", "自分が出した申請と、その状態を見る"],
    ["pending-approval-requests.html", "承認待ち", "自分が承認・却下できる申請を見る", ["MANAGER", "ADMIN"]],
    ["expense-report.html", "経費集計", "部署ごとの経費の合計を月ごとに見る", ["ADMIN"]],
  ];
  const rows = document.getElementById("menu-list");
  ITEMS.filter(([, , , roles]) => !authEnabled || !roles || roles.includes(user.role)).forEach(([href, label, description]) => {
    rows.append(el("tr", {}, el("td", {}, el("a", { href }, label)), el("td", { className: "wrap" }, description)));
  });
})();
