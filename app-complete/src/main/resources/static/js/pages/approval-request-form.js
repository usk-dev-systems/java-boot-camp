(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("approval-request-form");
  if (!context) {
    return;
  }
  const form = document.getElementById("request-form");
  const amountField = document.getElementById("amount-field");
  const periodFields = document.getElementById("period-fields");
  const typesById = new Map();

  try {
    const requestTypes = await Api.get("/api/request-types");
    requestTypes.forEach((requestType) => {
      typesById.set(String(requestType.id), requestType);
      form.requestTypeId.append(el("option", { value: requestType.id }, requestType.name));
    });
    form.hidden = false;
  } catch (e) {
    Layout.showError(message, e);
    return;
  }

  // 選んだ申請種別に合わせて、金額と期間の入力欄を出し分ける（04-business-rules.md R-33・R-34）
  function applyType() {
    const requestType = typesById.get(form.requestTypeId.value);
    amountField.hidden = !(requestType && requestType.requiresAmount);
    periodFields.hidden = !(requestType && requestType.requiresPeriod);
  }
  form.requestTypeId.addEventListener("change", applyType);
  applyType();

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    Layout.showMessage(message, "");
    Layout.clearFieldErrors(form);
    const body = {
      requestTypeId: form.requestTypeId.value ? Number(form.requestTypeId.value) : null,
      title: form.title.value.trim(),
      content: form.content.value.trim() || null,
      amount: !amountField.hidden && form.amount.value !== "" ? Number(form.amount.value) : null,
      startDate: !periodFields.hidden ? form.startDate.value || null : null,
      endDate: !periodFields.hidden ? form.endDate.value || null : null,
    };
    try {
      const created = await Api.post("/api/approval-requests", body);
      location.href = "approval-request-detail.html?id=" + created.id;
    } catch (e) {
      Layout.showFieldErrors(form, e.fieldErrors);
      Layout.showError(message, e);
    }
  });
})();
