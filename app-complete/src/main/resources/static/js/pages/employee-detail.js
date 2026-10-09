(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("employees");
  if (!context) {
    return;
  }
  const id = Layout.param("id");
  if (!id) {
    Layout.showMessage(message, "表示する社員が指定されていません。社員一覧から選んでください。", "error");
    return;
  }
  try {
    const employee = await Api.get("/api/employees/" + encodeURIComponent(id));
    const fields = [
      ["社員番号", employee.employeeCode, true],
      ["氏名", employee.name],
      ["メールアドレス", employee.email],
      ["部署", employee.departmentName],
      ["ロール", Layout.roleLabel(employee.role)],
      ["入社日", Layout.date(employee.hiredOn), true],
    ];
    document.getElementById("detail").replaceChildren(
      ...fields.flatMap(([label, value, isData]) => [el("dt", {}, label), el("dd", { className: isData ? "data" : null }, value)])
    );
    document.getElementById("detail-panel").hidden = false;
  } catch (e) {
    Layout.showError(message, e);
  }
})();
