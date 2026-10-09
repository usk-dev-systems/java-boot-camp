/*
 * すべての画面で使う部品（上部のメニュー、表示の整形、メッセージ、入力エラーの表示）
 *
 * 画面に出すデータは、必ず textContent で入れる（HTML として解釈させない）。
 * 申請の件名などにスクリプトが書かれていても、動かないようにするため。
 */
const Layout = (() => {
  const ROLE_LABELS = { EMPLOYEE: "一般社員", MANAGER: "上長", ADMIN: "管理者" };
  const STATUS_LABELS = { APPLIED: "申請中", APPROVED: "承認済み", REJECTED: "却下", WITHDRAWN: "取り下げ" };

  const MENU = [
    { page: "index", href: "index.html", label: "メニュー" },
    { page: "employees", href: "employees.html", label: "社員" },
    { page: "departments", href: "departments.html", label: "部署" },
    { page: "request-types", href: "request-types.html", label: "申請種別" },
    { page: "approval-request-form", href: "approval-request-form.html", label: "新規申請" },
    { page: "my-approval-requests", href: "my-approval-requests.html", label: "自分の申請" },
    { page: "pending-approval-requests", href: "pending-approval-requests.html", label: "承認待ち", roles: ["MANAGER", "ADMIN"] },
    { page: "expense-report", href: "expense-report.html", label: "経費集計", roles: ["ADMIN"] },
  ];

  // 要素を作る小さな道具。子に文字列を渡すと textContent として入る
  function el(tag, attrs, ...children) {
    const node = document.createElement(tag);
    Object.entries(attrs || {}).forEach(([key, value]) => {
      if (value === undefined || value === null || value === false) {
        return;
      }
      if (key === "className") {
        node.className = value;
      } else if (key.startsWith("on") && typeof value === "function") {
        node.addEventListener(key.slice(2), value);
      } else {
        node.setAttribute(key, value === true ? "" : value);
      }
    });
    children.flat().forEach((child) => {
      if (child === undefined || child === null || child === false) {
        return;
      }
      node.append(child instanceof Node ? child : document.createTextNode(String(child)));
    });
    return node;
  }

  function roleLabel(role) {
    return ROLE_LABELS[role] || role || "";
  }

  function yen(amount) {
    if (amount === null || amount === undefined) {
      return "";
    }
    return Number(amount).toLocaleString("ja-JP") + "円";
  }

  // "2026-12-01" → "2026/12/01"
  function date(value) {
    return value ? String(value).slice(0, 10).replaceAll("-", "/") : "";
  }

  // "2026-12-01T10:00:00" → "2026/12/01 10:00"
  function dateTime(value) {
    if (!value) {
      return "";
    }
    const text = String(value);
    return date(text) + " " + text.slice(11, 16);
  }

  function period(start, end) {
    if (!start) {
      return "";
    }
    return start === end || !end ? date(start) : date(start) + "〜" + date(end);
  }

  function statusBadge(status, label) {
    return el("span", { className: "badge badge-" + String(status || "").toLowerCase() }, label || STATUS_LABELS[status] || status);
  }

  function param(name) {
    return new URLSearchParams(location.search).get(name);
  }

  // メッセージを表示する。kind は "error" / "success" / "info"
  function showMessage(container, text, kind) {
    container.replaceChildren();
    if (!text) {
      container.hidden = true;
      return;
    }
    container.hidden = false;
    container.append(el("div", { className: "message message-" + (kind || "info"), role: kind === "error" ? "alert" : "status" }, text));
  }

  // API のエラーを表示する。401 のときはログイン画面へ移る
  function showError(container, error) {
    if (error instanceof Api.ApiError && error.status === 401) {
      goToLogin();
      return;
    }
    showMessage(container, error.message || String(error), "error");
  }

  function goToLogin() {
    const next = location.pathname.split("/").pop() + location.search;
    location.href = "login.html?next=" + encodeURIComponent(next);
  }

  // 入力欄ごとのエラーを表示する（03-api.md の fieldErrors）
  function showFieldErrors(form, fieldErrors) {
    clearFieldErrors(form);
    (fieldErrors || []).forEach((error) => {
      const input = form.querySelector('[name="' + error.field + '"]');
      const holder = form.querySelector('[data-error-for="' + error.field + '"]');
      if (input) {
        input.setAttribute("aria-invalid", "true");
      }
      if (holder) {
        holder.textContent = error.message;
        holder.hidden = false;
      }
    });
  }

  function clearFieldErrors(form) {
    form.querySelectorAll("[aria-invalid]").forEach((input) => input.removeAttribute("aria-invalid"));
    form.querySelectorAll("[data-error-for]").forEach((holder) => {
      holder.textContent = "";
      holder.hidden = true;
    });
  }

  // ページ送り。page は 0 から数える
  function renderPager(container, pageData, onMove) {
    container.replaceChildren();
    if (!pageData || pageData.totalPages <= 1) {
      container.hidden = !pageData;
      if (pageData) {
        container.append(el("span", {}, "全 " + pageData.totalElements + " 件"));
      }
      return;
    }
    container.hidden = false;
    const first = pageData.page * pageData.size + 1;
    const last = Math.min((pageData.page + 1) * pageData.size, pageData.totalElements);
    container.append(
      el("button", { type: "button", className: "btn btn-small", disabled: pageData.page === 0, onclick: () => onMove(pageData.page - 1) }, "前へ"),
      el("span", { className: "data" }, first + "〜" + last + " 件目 ／ 全 " + pageData.totalElements + " 件"),
      el("button", { type: "button", className: "btn btn-small", disabled: pageData.page + 1 >= pageData.totalPages, onclick: () => onMove(pageData.page + 1) }, "次へ")
    );
  }

  // 一覧の API は、ページングを入れる前は配列、入れた後は PageResponse を返す。どちらでも表示できるようにそろえる
  function toPage(data) {
    if (Array.isArray(data)) {
      return { content: data, pageData: null };
    }
    return { content: data && Array.isArray(data.content) ? data.content : [], pageData: data };
  }

  function renderHeader(user, authEnabled, currentPage) {
    const header = document.getElementById("app-header");
    if (!header) {
      return;
    }
    const nav = el("nav", { className: "app-nav", "aria-label": "メニュー" });
    MENU.filter((item) => !authEnabled || !item.roles || item.roles.includes(user.role)).forEach((item) => {
      nav.append(el("a", { href: item.href, "aria-current": item.page === currentPage ? "page" : null }, item.label));
    });

    const userArea = el("div", { className: "app-user" });
    if (authEnabled) {
      userArea.append(
        el("span", {}, user.name + "（" + roleLabel(user.role) + "）"),
        el("button", { type: "button", className: "btn btn-small", onclick: logout }, "ログアウト")
      );
    } else {
      userArea.append(el("span", {}, "認証なし（Ch7 で追加）"));
    }

    header.replaceChildren(
      el("div", { className: "app-header-inner" }, el("a", { href: "index.html", className: "app-name" }, "申請管理システム"), nav, userArea)
    );
  }

  async function logout() {
    try {
      await Api.post("/api/logout");
    } finally {
      location.href = "login.html";
    }
  }

  // 権限がない画面では、見出しとメッセージ以外（絞り込みの欄や空の表）を隠す
  function hidePageContent() {
    const main = document.querySelector("main");
    if (!main) {
      return;
    }
    Array.from(main.children).forEach((child) => {
      if (!child.classList.contains("page-title") && child.id !== "message") {
        child.hidden = true;
      }
    });
  }

  /*
   * 画面の最初に呼ぶ。ログイン中の社員を取得して、上部のメニューを表示する。
   *
   * - /api/me が 200：ログイン中。{ user, authEnabled: true } を返す
   * - /api/me が 404（まだ作られていない）：Ch5〜Ch6 の「認証なし」の段階。{ user: null, authEnabled: false } を返す
   * - /api/me が 401：ログインしていないので、ログイン画面へ移る
   * - roles を指定した画面で、ロールが足りないとき：メッセージを出して null を返す（最終的な判定はサーバーが行う）
   */
  async function init(currentPage, options = {}) {
    let user = null;
    let authEnabled = false;
    try {
      user = await Api.get("/api/me");
      authEnabled = true;
    } catch (e) {
      if (e instanceof Api.ApiError && e.status === 401) {
        goToLogin();
        return null;
      }
      if (!(e instanceof Api.ApiError && e.notImplemented)) {
        renderHeader(null, false, currentPage);
        const container = document.getElementById("message");
        if (container) {
          showError(container, e);
        }
        return null;
      }
    }
    renderHeader(user, authEnabled, currentPage);

    if (authEnabled && options.roles && !options.roles.includes(user.role)) {
      const container = document.getElementById("message");
      if (container) {
        showMessage(container, "この画面を表示する権限がありません。", "error");
      }
      hidePageContent();
      return null;
    }
    return { user, authEnabled };
  }

  return {
    el,
    init,
    roleLabel,
    yen,
    date,
    dateTime,
    period,
    statusBadge,
    param,
    showMessage,
    showError,
    showFieldErrors,
    clearFieldErrors,
    renderPager,
    toPage,
    ROLE_LABELS,
    STATUS_LABELS,
  };
})();
