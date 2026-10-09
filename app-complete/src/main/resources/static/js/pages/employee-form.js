(async () => {
  const { el } = Layout;
  const message = document.getElementById("message");
  const context = await Layout.init("employees", { roles: ["ADMIN"] });
  if (!context) {
    return;
  }
  const form = document.getElementById("employee-form");

  // 部署の API（Ch6）がまだ無いときは、部署 ID を数字で入力してもらう
  try {
    const departments = await Api.get("/api/departments");
    departments.forEach((department) => {
      form.departmentId.append(el("option", { value: department.id }, department.code + " " + department.name));
    });
  } catch (e) {
    if (e instanceof Api.ApiError && e.notImplemented) {
      const input = el("input", { id: "departmentId", name: "departmentId", type: "number", min: "1", step: "1", inputmode: "numeric", required: true });
      form.departmentId.replaceWith(input);
      document.getElementById("department-hint").hidden = false;
    } else {
      Layout.showError(message, e);
    }
  }

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    Layout.showMessage(message, "");
    Layout.clearFieldErrors(form);
    const body = {
      employeeCode: form.employeeCode.value.trim(),
      name: form.name.value.trim(),
      email: form.email.value.trim(),
      password: form.password.value,
      role: form.role.value || null,
      departmentId: form.departmentId.value ? Number(form.departmentId.value) : null,
      hiredOn: form.hiredOn.value || null,
    };
    try {
      const created = await Api.post("/api/employees", body);
      location.href = "employee-detail.html?id=" + created.id;
    } catch (e) {
      Layout.showFieldErrors(form, e.fieldErrors);
      Layout.showError(message, e);
    }
  });
})();
