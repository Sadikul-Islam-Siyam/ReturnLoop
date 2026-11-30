const API = "/api/v1";
const TOKEN_KEY = "returnloop_token";
const USER_KEY = "returnloop_user";

function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

function getUser() {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch (_e) {
    return null;
  }
}

function saveSession(authResponse) {
  if (!authResponse) return;
  if (authResponse.accessToken) {
    localStorage.setItem(TOKEN_KEY, authResponse.accessToken);
  }
  if (authResponse.user) {
    localStorage.setItem(USER_KEY, JSON.stringify(authResponse.user));
  }
}

function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

async function api(path, { method = "GET", body } = {}) {
  const headers = { Accept: "application/json" };
  const token = getToken();
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  const res = await fetch(`${API}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined
  });

  if (res.status === 204) {
    return null;
  }

  let data = null;
  const text = await res.text();
  if (text) {
    try {
      data = JSON.parse(text);
    } catch (_e) {
      data = { detail: text };
    }
  }

  if (!res.ok) {
    let msg = (data && (data.detail || data.title || data.message)) || `HTTP ${res.status}`;
    if (data && data.errors && typeof data.errors === "object") {
      const fieldMsgs = Object.entries(data.errors)
        .map(([field, err]) => `${field}: ${err}`)
        .join("; ");
      if (fieldMsgs) {
        msg = `${msg} (${fieldMsgs})`;
      }
    }
    throw new Error(msg);
  }

  return data;
}

async function fetchBlob(path) {
  const headers = {};
  const token = getToken();
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }
  const res = await fetch(`${API}${path}`, { headers });
  if (!res.ok) {
    throw new Error(`Failed to load resource (HTTP ${res.status})`);
  }
  return await res.blob();
}

function requireRole(expectedRole) {
  const token = getToken();
  const user = getUser();
  if (!token || !user) {
    window.location.href = "/index.html";
    return null;
  }
  if (expectedRole && user.role !== expectedRole) {
    window.location.href = "/index.html";
    return null;
  }
  return user;
}

async function logout() {
  try {
    await api("/auth/logout", { method: "POST" });
  } catch (_e) {
    // Ignore logout errors when clearing client state
  }
  clearSession();
  window.location.href = "/index.html";
}

function showMessage(elementId, text, isError = false) {
  const el = document.getElementById(elementId);
  if (!el) return;
  if (!text) {
    el.style.display = "none";
    el.textContent = "";
    return;
  }
  el.textContent = text;
  el.className = isError ? "alert alert-error" : "alert alert-success";
  el.style.display = "block";
}

function formatMoney(n) {
  const num = Number(n ?? 0);
  return `৳ ${num.toFixed(2)}`;
}

function formatDate(iso) {
  if (!iso) return "—";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString("en-GB", {
    year: "numeric",
    month: "short",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  });
}
