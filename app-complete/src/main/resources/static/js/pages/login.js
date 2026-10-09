(() => {
  const { el, showMessage } = Layout;
  const message = document.getElementById("message");
  const form = document.getElementById("login-form");

  const SAMPLE_ACCOUNTS = [
    ["山田 太郎", "yamada@example.com", "管理者", "人事部"],
    ["高橋 美咲", "takahashi@example.com", "上長", "人事部"],
    ["佐藤 花子", "sato@example.com", "上長", "開発部"],
    ["鈴木 一郎", "suzuki@example.com", "一般社員", "開発部"],
    ["伊藤 由美", "ito@example.com", "上長", "営業部"],
    ["田中 健太", "tanaka@example.com", "一般社員", "営業部"],
  ];

  const rows = document.getElementById("sample-accounts");
  SAMPLE_ACCOUNTS.forEach(([name, email, role, department]) => {
    const fill = el("button", { type: "button", className: "btn btn-small", onclick: () => {
      form.username.value = email;
      form.password.focus();
    } }, email);
    rows.append(el("tr", {}, el("td", {}, name), el("td", {}, fill), el("td", {}, role), el("td", {}, department)));
  });

  // ログイン後に戻る画面。外部のサイトへ飛ばされないよう、このアプリの画面名だけを受け付ける
  function nextPage() {
    const next = Layout.param("next");
    return next && /^[a-z-]+\.html(\?[\w=&%-]*)?$/.test(next) ? next : "index.html";
  }

  // CSRF トークンの Cookie を受け取っておくため、最初に1回サーバーに問い合わせる（結果は使わない）
  Api.get("/api/me").then(
    () => { location.href = nextPage(); },
    () => {}
  );

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    showMessage(message, "");
    try {
      await Api.postForm("/api/login", { username: form.username.value.trim(), password: form.password.value });
      location.href = nextPage();
    } catch (e) {
      if (e instanceof Api.ApiError && e.status === 401) {
        showMessage(message, "メールアドレスまたはパスワードが違います。", "error");
      } else if (e instanceof Api.ApiError && e.notImplemented) {
        showMessage(message, "ログインの機能はまだ実装されていません（Ch7 で作ります）。", "error");
      } else {
        showMessage(message, e.message, "error");
      }
    }
  });
})();
