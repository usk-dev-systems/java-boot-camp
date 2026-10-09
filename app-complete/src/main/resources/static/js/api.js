/*
 * API を呼ぶ共通の部品（Ch4・Ch7 で読む）
 *
 * - fetch で API を呼び、JSON を受け取る
 * - GET 以外のときは、Cookie「XSRF-TOKEN」の値をヘッダー「X-XSRF-TOKEN」に入れて送る（CSRF 対策）
 * - 失敗したときは ApiError を投げる。画面側は catch して showError で表示する
 */
const Api = (() => {
  class ApiError extends Error {
    constructor(status, body) {
      super(messageFor(status, body));
      this.status = status;
      this.body = body;
      this.fieldErrors = body && Array.isArray(body.fieldErrors) ? body.fieldErrors : [];
    }

    // サーバーにその API がまだ無い（パスが存在しない）ときの 404 か
    get notImplemented() {
      return this.status === 404 && !isAppErrorBody(this.body);
    }
  }

  // このアプリの GlobalExceptionHandler が返すエラーの形（03-api.md の ErrorResponse）か
  function isAppErrorBody(body) {
    return body !== null && typeof body === "object" && Array.isArray(body.fieldErrors);
  }

  function messageFor(status, body) {
    if (status === 0) {
      return "サーバーに接続できません。アプリが起動しているか確認してください。";
    }
    if (isAppErrorBody(body) && body.message) {
      return body.message;
    }
    switch (status) {
      case 400:
        return "入力内容に誤りがあります。";
      case 401:
        return "ログインしてください。";
      case 403:
        return "この操作を行う権限がありません。";
      case 404:
        return "この機能はまだ実装されていません（404）。";
      case 409:
        return "ほかのデータと矛盾するため、処理できませんでした。";
      default:
        return "システムエラーが発生しました（" + status + "）。";
    }
  }

  function csrfToken() {
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]*)/);
    return match ? decodeURIComponent(match[1]) : null;
  }

  async function request(method, path, body, options = {}) {
    const headers = { Accept: "application/json" };
    let payload;
    if (body !== undefined && body !== null) {
      if (options.form) {
        headers["Content-Type"] = "application/x-www-form-urlencoded";
        payload = new URLSearchParams(body);
      } else {
        headers["Content-Type"] = "application/json";
        payload = JSON.stringify(body);
      }
    }
    if (method !== "GET") {
      const token = csrfToken();
      if (token) {
        headers["X-XSRF-TOKEN"] = token;
      }
    }

    let response;
    try {
      response = await fetch(path, { method, headers, body: payload, credentials: "same-origin" });
    } catch (e) {
      throw new ApiError(0, null);
    }

    const text = await response.text();
    let data = null;
    if (text) {
      try {
        data = JSON.parse(text);
      } catch (e) {
        // JSON でない応答（HTML のエラーページなど）は、本文を使わずにステータスコードで判断する
        data = null;
      }
    }
    if (!response.ok) {
      throw new ApiError(response.status, data);
    }
    return data;
  }

  // クエリ文字列を組み立てる。空の値は付けない
  function withQuery(path, params) {
    const query = new URLSearchParams();
    Object.entries(params || {}).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== "") {
        query.append(key, value);
      }
    });
    const text = query.toString();
    return text ? path + "?" + text : path;
  }

  return {
    ApiError,
    get: (path, params) => request("GET", withQuery(path, params)),
    post: (path, body) => request("POST", path, body === undefined ? {} : body),
    postForm: (path, fields) => request("POST", path, fields, { form: true }),
    del: (path) => request("DELETE", path),
  };
})();
