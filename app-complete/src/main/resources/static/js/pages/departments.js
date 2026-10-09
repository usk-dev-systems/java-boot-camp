(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("departments");
  if (!context) {
    return;
  }
  // 登録・編集・削除は管理者だけ（最終的な判定はサーバーが行う）
  const canEdit = !context.authEnabled || context.user.role === "ADMIN";

  const form = document.getElementById("department-form");
  const rows = document.getElementById("rows");
  const headRow = document.getElementById("head-row");
  const submitButton = document.getElementById("submit-button");
  const cancelButton = document.getElementById("cancel-button");
  let editingId = null;
  let hasExtension = false;

  function resetForm() {
    editingId = null;
    form.reset();
    Layout.clearFieldErrors(form);
    document.getElementById("form-title").textContent = "部署を登録";
    submitButton.textContent = "登録する";
    cancelButton.hidden = true;
  }

  function startEdit(department) {
    editingId = department.id;
    form.code.value = department.code;
    form.name.value = department.name;
    form.extension.value = department.extension || "";
    Layout.clearFieldErrors(form);
    document.getElementById("form-title").textContent = "部署を編集：" + department.name;
    submitButton.textContent = "更新する";
    cancelButton.hidden = false;
    form.code.focus();
  }

  function actionsCell(department) {
    const cell = el("td", {});
    const showButtons = () => {
      cell.replaceChildren(el("div", { className: "actions" },
        el("button", { type: "button", className: "btn btn-small", onclick: () => startEdit(department) }, "編集"),
        el("button", { type: "button", className: "btn btn-small btn-danger", onclick: showConfirm }, "削除")));
    };
    // 何を消すのかが分かるよう、確認の文に部署名を入れる
    const showConfirm = () => {
      cell.replaceChildren(el("div", { className: "confirm-inline" },
        el("span", {}, "「" + department.name + "」を削除しますか？"),
        el("button", { type: "button", className: "btn btn-small btn-danger-solid", onclick: () => remove(department) }, "削除する"),
        el("button", { type: "button", className: "btn btn-small", onclick: showButtons }, "やめる")));
    };
    showButtons();
    return cell;
  }

  async function remove(department) {
    try {
      await Api.del("/api/departments/" + department.id);
      Layout.showMessage(message, "「" + department.name + "」を削除しました。", "success");
      if (editingId === department.id) {
        resetForm();
      }
      load();
    } catch (e) {
      Layout.showError(message, e);
    }
  }

  async function load() {
    try {
      const departments = await Api.get("/api/departments");
      // 内線番号（F07）を追加した後は、一覧と入力欄に内線番号を出す
      hasExtension = departments.some((department) => Object.prototype.hasOwnProperty.call(department, "extension"));
      document.getElementById("extension-field").hidden = !hasExtension;
      headRow.replaceChildren(
        el("th", { scope: "col" }, "部署コード"),
        el("th", { scope: "col" }, "部署名"),
        hasExtension ? el("th", { scope: "col" }, "内線番号") : null,
        canEdit ? el("th", { scope: "col" }, "操作") : null);
      rows.replaceChildren();
      if (departments.length === 0) {
        rows.append(el("tr", {}, el("td", { colspan: "4", className: "empty" }, "部署はまだ登録されていません。")));
      }
      departments.forEach((department) => {
        rows.append(el("tr", {},
          el("td", { className: "data" }, department.code),
          el("td", {}, department.name),
          hasExtension ? el("td", { className: "data" }, department.extension || "") : null,
          canEdit ? actionsCell(department) : null));
      });
      document.getElementById("form-section").hidden = !canEdit;
    } catch (e) {
      Layout.showError(message, e);
    }
  }

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    Layout.clearFieldErrors(form);
    const body = { code: form.code.value.trim(), name: form.name.value.trim() };
    if (hasExtension) {
      body.extension = form.extension.value.trim() || null;
    }
    try {
      if (editingId === null) {
        const created = await Api.post("/api/departments", body);
        Layout.showMessage(message, "「" + created.name + "」を登録しました。", "success");
      } else {
        const updated = await Api.post("/api/departments/" + editingId + "/update", body);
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
