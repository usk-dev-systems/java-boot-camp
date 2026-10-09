(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("expense-report", { roles: ["ADMIN"] });
  if (!context) {
    return;
  }
  const form = document.getElementById("filter-form");
  const rows = document.getElementById("rows");

  const today = new Date();
  form.month.value = today.getFullYear() + "-" + String(today.getMonth() + 1).padStart(2, "0");

  async function load() {
    Layout.showMessage(message, "");
    try {
      const summaries = await Api.get("/api/reports/monthly-expenses", { month: form.month.value });
      rows.replaceChildren();
      if (summaries.length === 0) {
        rows.append(el("tr", {}, el("td", { colspan: "3", className: "empty" }, "この月に承認された経費はありません。")));
        return;
      }
      let totalCount = 0;
      let totalAmount = 0;
      summaries.forEach((summary) => {
        totalCount += summary.count;
        totalAmount += summary.totalAmount;
        rows.append(el("tr", {},
          el("td", {}, summary.departmentName),
          el("td", { className: "data num" }, summary.count + "件"),
          el("td", { className: "data num" }, Layout.yen(summary.totalAmount))));
      });
      rows.append(el("tr", {},
        el("th", { scope: "row" }, "合計"),
        el("td", { className: "data num" }, totalCount + "件"),
        el("td", { className: "data num" }, Layout.yen(totalAmount))));
    } catch (e) {
      Layout.showError(message, e);
    }
  }

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    load();
  });
  load();
})();
