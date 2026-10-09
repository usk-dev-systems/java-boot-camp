(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("request-types");
  if (!context) {
    return;
  }
  // 登録・編集・削除は管理者だけ（最終的な判定はサーバーが行う）
  const canEdit = !context.authEnabled || context.user.role === "ADMIN";

  const form = document.getElementById("request-type-form");
  const rows = document.getElementById("rows");
  const headRow = document.getElementById("head-row");
  const submitButton = document.getElementById("submit-button");
  const cancelButton = document.getElementById("cancel-button");
  let editingId = null;

  const yesNo = (value) => (value ? "必要" : "不要");

  function resetForm() {
    editingId = null;
    form.reset();
    Layout.clearFieldErrors(form);
    document.getElementById("form-title").textContent = "申請種別を登録";
    submitButton.textContent = "登録する";
    cancelButton.hidden = true;
  }

  function startEdit(requestType) {
    editingId = requestType.id;
    form.code.value = requestType.code;
    form.name.value = requestType.name;
    form.requiresAmount.checked = Boolean(requestType.requiresAmount);
    form.requiresPeriod.checked = Boolean(requestType.requiresPeriod);
    Layout.clearFieldErrors(form);
    document.getElementById("form-title").textContent = "申請種別を編集：" + requestType.name;
    submitButton.textContent = "更新する";
    cancelButton.hidden = false;
    form.code.focus();
  }

  function actionsCell(requestType) {
    const cell = el("td", {});
    const showButtons = () => {
      cell.replaceChildren(el("div", { className: "actions" },
        el("button", { type: "button", className: "btn btn-small", onclick: () => startEdit(requestType) }, "編集"),
        el("button", { type: "button", className: "btn btn-small btn-danger", onclick: showConfirm }, "削除")));
    };
    // 何を消すのかが分かるよう、確認の文に申請種別の名前を入れる
    const showConfirm = () => {
      cell.replaceChildren(el("div", { className: "confirm-inline" },
        el("span", {}, "「" + requestType.name + "」を削除しますか？"),
        el("button", { type: "button", className: "btn btn-small btn-danger-solid", onclick: () => remove(requestType) }, "削除する"),
        el("button", { type: "button", className: "btn btn-small", onclick: showButtons }, "やめる")));
    };
    showButtons();
    return cell;
  }

  async function remove(requestType) {
    try {
      await Api.del("/api/request-types/" + requestType.id);
      Layout.showMessage(message, "「" + requestType.name + "」を削除しました。", "success");
      if (editingId === requestType.id) {
        resetForm();
      }
      load();
    } catch (e) {
      Layout.showError(message, e);
    }
  }

  async function load() {
    try {
      const requestTypes = await Api.get("/api/request-types");
      if (canEdit && headRow.children.length === 4) {
        headRow.append(el("th", { scope: "col" }, "操作"));
      }
      rows.replaceChildren();
      if (requestTypes.length === 0) {
        rows.append(el("tr", {}, el("td", { colspan: "5", className: "empty" }, "申請種別はまだ登録されていません。")));
      }
      requestTypes.forEach((requestType) => {
        rows.append(el("tr", {},
          el("td", { className: "data" }, requestType.code),
          el("td", {}, requestType.name),
          el("td", {}, yesNo(requestType.requiresAmount)),
          el("td", {}, yesNo(requestType.requiresPeriod)),
          canEdit ? actionsCell(requestType) : null));
      });
      document.getElementById("form-section").hidden = !canEdit;
    } catch (e) {
      Layout.showError(message, e);
    }
  }

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    Layout.clearFieldErrors(form);
    const body = {
      code: form.code.value.trim(),
      name: form.name.value.trim(),
      requiresAmount: form.requiresAmount.checked,
      requiresPeriod: form.requiresPeriod.checked,
    };
    try {
      if (editingId === null) {
        const created = await Api.post("/api/request-types", body);
        Layout.showMessage(message, "「" + created.name + "」を登録しました。", "success");
      } else {
        const updated = await Api.post("/api/request-types/" + editingId + "/update", body);
        Layout.showMessage(message, "「" + updated.name + "」を更新しました。", "success");
      }
      resetForm();
      load();
    } catch (e) {
      Layout.showFieldErrors(form, e.fieldErrors);
      Layout.showError(message, e);
    }
  });
  cancelButton.addEventListener("click", resetForm);

  load();
})();
