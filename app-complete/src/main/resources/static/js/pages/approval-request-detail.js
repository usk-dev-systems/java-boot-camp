(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("my-approval-requests");
  if (!context) {
    return;
  }
  const { user, authEnabled } = context;
  const id = Layout.param("id");
  if (!id) {
    Layout.showMessage(message, "表示する申請が指定されていません。一覧から選んでください。", "error");
    return;
  }
  const basePath = "/api/approval-requests/" + encodeURIComponent(id);
  const decisionForm = document.getElementById("decision-form");

  function renderDetail(request) {
    const fields = [
      ["状態", Layout.statusBadge(request.status, request.statusLabel)],
      ["申請種別", request.requestTypeName],
      ["件名", request.title],
      ["申請者", request.applicantName + "（" + request.departmentName + "）"],
      ["申請日時", Layout.dateTime(request.appliedAt), true],
      request.amount !== null && request.amount !== undefined ? ["金額", Layout.yen(request.amount), true] : null,
      request.startDate ? ["期間", Layout.period(request.startDate, request.endDate), true] : null,
      ["内容・理由", request.content || "（なし）"],
      request.approverName ? ["承認・却下した人", request.approverName] : null,
      request.decidedAt ? ["承認・却下の日時", Layout.dateTime(request.decidedAt), true] : null,
      request.decisionComment ? ["コメント", request.decisionComment] : null,
    ].filter(Boolean);
    document.getElementById("detail").replaceChildren(
      ...fields.flatMap(([label, value, isData]) => [el("dt", {}, label), el("dd", { className: isData ? "data" : null }, value)])
    );
    document.getElementById("detail-panel").hidden = false;
  }

  // ボタンを出すかどうかの目安（04-business-rules.md R-20・R-21・R-44）。最終的な判定は必ずサーバーが行う
  function canDecide(request) {
    if (request.status !== "APPLIED") {
      return false;
    }
    if (!authEnabled) {
      return true;
    }
    if (user.id === request.applicantId) {
      return false;
    }
    return user.role === "ADMIN" || (user.role === "MANAGER" && user.departmentName === request.departmentName);
  }

  function canWithdraw(request) {
    return request.status === "APPLIED" && (!authEnabled || user.id === request.applicantId);
  }

  function renderWithdraw(request) {
    const section = document.getElementById("withdraw-section");
    const actions = document.getElementById("withdraw-actions");
    section.hidden = !canWithdraw(request);
    const showButton = () => {
      actions.replaceChildren(el("button", { type: "button", className: "btn btn-danger", onclick: showConfirm }, "この申請を取り下げる"));
    };
    const showConfirm = () => {
      actions.replaceChildren(el("div", { className: "confirm-inline" },
        el("span", {}, "「" + request.title + "」を取り下げますか？"),
        el("button", { type: "button", className: "btn btn-small btn-danger-solid", onclick: () => act("withdraw", null, "取り下げました。") }, "取り下げる"),
        el("button", { type: "button", className: "btn btn-small", onclick: showButton }, "やめる")));
    };
    showButton();
  }

  async function loadHistories() {
    const section = document.getElementById("history-section");
    try {
      const histories = await Api.get(basePath + "/histories");
      const rows = document.getElementById("history-rows");
      rows.replaceChildren();
      histories.forEach((history) => {
        rows.append(el("tr", {},
          el("td", { className: "data" }, Layout.dateTime(history.actedAt)),
          el("td", {}, history.actorName),
          el("td", {}, history.actionLabel || history.action),
          el("td", { className: "wrap" }, history.comment || "")));
      });
      section.hidden = histories.length === 0;
    } catch (e) {
      // 承認履歴（F18）は発展課題なので、API がまだ無ければ何も表示しない
      section.hidden = true;
      if (!(e instanceof Api.ApiError && e.notImplemented)) {
        Layout.showError(message, e);
      }
    }
  }

  async function act(action, body, doneText) {
    Layout.clearFieldErrors(decisionForm);
    try {
      await Api.post(basePath + "/" + action, body);
      await load();
      Layout.showMessage(message, doneText, "success");
    } catch (e) {
      Layout.showFieldErrors(decisionForm, e.fieldErrors);
      Layout.showError(message, e);
    }
  }

  async function load() {
    try {
      const request = await Api.get(basePath);
      renderDetail(request);
      document.getElementById("decision-section").hidden = !canDecide(request);
      renderWithdraw(request);
      loadHistories();
    } catch (e) {
      Layout.showError(message, e);
    }
  }

  document.getElementById("approve-button").addEventListener("click", () =>
    act("approve", { comment: decisionForm.comment.value.trim() || null }, "承認しました。"));
  document.getElementById("reject-button").addEventListener("click", () =>
    act("reject", { comment: decisionForm.comment.value.trim() || null }, "却下しました。"));

  load();
})();
