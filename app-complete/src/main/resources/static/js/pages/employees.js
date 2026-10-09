(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("employees");
  if (!context) {
    return;
  }
  const canRegister = !context.authEnabled || context.user.role === "ADMIN";
  document.getElementById("new-link").hidden = !canRegister;

  const form = document.getElementById("search-form");
  const rows = document.getElementById("rows");
  const pager = document.getElementById("pager");
  let page = 0;

  async function load() {
    try {
      // 名前検索（F02）とページング（F06）を作る前は、サーバーがこのパラメーターを無視して全員を返す
      const data = await Api.get("/api/employees", { name: form.name.value.trim(), page, size: 20 });
      const { content, pageData } = Layout.toPage(data);
      rows.replaceChildren();
      if (content.length === 0) {
        rows.append(el("tr", {}, el("td", { colspan: "5", className: "empty" }, "該当する社員はいません。")));
      }
      content.forEach((employee) => {
        rows.append(el("tr", {
          className: "clickable",
          onclick: () => { location.href = "employee-detail.html?id=" + employee.id; },
        },
        el("td", { className: "data" }, el("a", { href: "employee-detail.html?id=" + employee.id }, employee.employeeCode)),
        el("td", {}, employee.name),
        el("td", {}, employee.departmentName),
        el("td", {}, Layout.roleLabel(employee.role)),
        el("td", { className: "data" }, Layout.date(employee.hiredOn))));
      });
      Layout.renderPager(pager, pageData, (next) => { page = next; load(); });
    } catch (e) {
      Layout.showError(message, e);
    }
  }

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    page = 0;
    load();
  });
  load();
})();
