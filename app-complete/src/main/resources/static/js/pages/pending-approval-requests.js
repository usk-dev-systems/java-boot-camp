(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("pending-approval-requests", { roles: ["MANAGER", "ADMIN"] });
  if (!context) {
    return;
  }
  const form = document.getElementById("filter-form");
  const rows = document.getElementById("rows");
  const pager = document.getElementById("pager");
  let page = 0;

  try {
    const requestTypes = await Api.get("/api/request-types");
    requestTypes.forEach((requestType) => {
      form.requestTypeCode.append(el("option", { value: requestType.code }, requestType.name));
    });
  } catch (e) {
    Layout.showError(message, e);
  }

  async function load() {
    try {
      const data = await Api.get("/api/approval-requests/pending", { requestTypeCode: form.requestTypeCode.value, page, size: 20 });
      const { content, pageData } = Layout.toPage(data);
      rows.replaceChildren();
      if (content.length === 0) {
        rows.append(el("tr", {}, el("td", { colspan: "6", className: "empty" }, "承認待ちの申請はありません。")));
      }
      content.forEach((request) => {
        const href = "approval-request-detail.html?id=" + request.id;
        rows.append(el("tr", { className: "clickable", onclick: () => { location.href = href; } },
          el("td", { className: "data" }, Layout.dateTime(request.appliedAt)),
          el("td", {}, request.applicantName),
          el("td", {}, request.departmentName),
          el("td", {}, request.requestTypeName),
          el("td", { className: "wrap" }, el("a", { href }, request.title)),
          el("td", { className: "data num" }, request.amount !== null && request.amount !== undefined ? Layout.yen(request.amount) : Layout.period(request.startDate, request.endDate))));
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
