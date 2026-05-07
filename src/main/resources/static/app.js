const state = {
  token: localStorage.getItem("token"),
  user: JSON.parse(localStorage.getItem("user") || "null"),
  table: null,
  categories: [],
  menu: [],
  cart: new Map(),
};

const API_BASE_URL = (window.RESTAURANT_API_BASE_URL || "").replace(/\/$/, "");

const money = new Intl.NumberFormat("en-TZ", {
  style: "currency",
  currency: "TZS",
  maximumFractionDigits: 0,
});

const els = {
  sessionLabel: document.querySelector("#sessionLabel"),
  logoutButton: document.querySelector("#logoutButton"),
  loginForm: document.querySelector("#loginForm"),
  loginMessage: document.querySelector("#loginMessage"),
  tableForm: document.querySelector("#tableForm"),
  tableInput: document.querySelector("#tableInput"),
  tableStatus: document.querySelector("#tableStatus"),
  categoryFilter: document.querySelector("#categoryFilter"),
  menuList: document.querySelector("#menuList"),
  cartList: document.querySelector("#cartList"),
  cartCount: document.querySelector("#cartCount"),
  cartTotal: document.querySelector("#cartTotal"),
  customerNote: document.querySelector("#customerNote"),
  placeOrderButton: document.querySelector("#placeOrderButton"),
  orderMessage: document.querySelector("#orderMessage"),
  refreshStaffButton: document.querySelector("#refreshStaffButton"),
  staffContent: document.querySelector("#staffContent"),
};

function authHeaders() {
  return state.token ? { Authorization: `Bearer ${state.token}` } : {};
}

async function api(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    throw new Error(data?.message || `Request failed (${response.status})`);
  }

  return data;
}

function setMessage(element, message = "", type = "") {
  element.textContent = message;
  element.className = `message ${type}`.trim();
}

function normalizeTableInput(value) {
  return value.trim().toUpperCase();
}

function updateSession() {
  if (state.user && state.token) {
    els.sessionLabel.textContent = `${state.user.username} (${state.user.role})`;
    els.logoutButton.classList.remove("hidden");
  } else {
    els.sessionLabel.textContent = "Not logged in";
    els.logoutButton.classList.add("hidden");
  }
}

async function loadMenu() {
  els.menuList.textContent = "Loading menu...";
  const [categories, menu] = await Promise.all([
    api("/api/customer/menu/categories"),
    api("/api/customer/menu/items"),
  ]);

  state.categories = categories;
  state.menu = menu;
  renderCategories();
  renderMenu();
}

function renderCategories() {
  els.categoryFilter.innerHTML = '<option value="">All categories</option>';
  state.categories.forEach((category) => {
    const option = document.createElement("option");
    option.value = String(category.id);
    option.textContent = category.name;
    els.categoryFilter.append(option);
  });
}

function renderMenu() {
  const categoryId = els.categoryFilter.value;
  const items = categoryId
    ? state.menu.filter((item) => String(item.categoryId) === categoryId)
    : state.menu;

  els.menuList.innerHTML = "";

  if (!items.length) {
    els.menuList.className = "menu-list empty";
    els.menuList.textContent = "No available menu items.";
    return;
  }

  els.menuList.className = "menu-list";
  items.forEach((item) => {
    const row = document.createElement("article");
    row.className = "menu-item";
    row.innerHTML = `
      <div>
        <h4>${item.name}</h4>
        <p>${item.description || item.categoryName || ""}</p>
        <div class="meta">${item.categoryName || "Menu"}</div>
      </div>
      <div class="stack">
        <span class="price">${money.format(Number(item.price || 0))}</span>
        <button type="button" data-add="${item.id}">Add</button>
      </div>
    `;
    els.menuList.append(row);
  });
}

function cartQuantity(itemId) {
  return state.cart.get(Number(itemId))?.quantity || 0;
}

function changeCart(itemId, delta) {
  const item = state.menu.find((entry) => entry.id === Number(itemId));
  if (!item) return;

  const current = state.cart.get(item.id) || { item, quantity: 0 };
  current.quantity += delta;

  if (current.quantity <= 0) {
    state.cart.delete(item.id);
  } else {
    state.cart.set(item.id, current);
  }

  renderCart();
}

function renderCart() {
  const rows = [...state.cart.values()];
  const count = rows.reduce((sum, row) => sum + row.quantity, 0);
  const total = rows.reduce((sum, row) => sum + Number(row.item.price || 0) * row.quantity, 0);

  els.cartCount.textContent = `${count} item${count === 1 ? "" : "s"}`;
  els.cartTotal.textContent = money.format(total);
  els.placeOrderButton.disabled = !state.table || count === 0;
  els.cartList.innerHTML = "";

  if (!rows.length) {
    els.cartList.className = "cart-list empty";
    els.cartList.textContent = "Choose items from the menu.";
    return;
  }

  els.cartList.className = "cart-list";
  rows.forEach(({ item, quantity }) => {
    const row = document.createElement("div");
    row.className = "cart-row";
    row.innerHTML = `
      <div>
        <strong>${item.name}</strong>
        <div class="meta">${money.format(Number(item.price || 0) * quantity)}</div>
      </div>
      <div class="quantity" aria-label="${item.name} quantity">
        <button type="button" data-dec="${item.id}">-</button>
        <span>${quantity}</span>
        <button type="button" data-inc="${item.id}">+</button>
      </div>
    `;
    els.cartList.append(row);
  });
}

async function useTable(value) {
  const input = normalizeTableInput(value);
  if (!input) return;

  els.tableStatus.textContent = "Checking table...";
  els.tableStatus.className = "status";
  setMessage(els.orderMessage);

  const path = input.startsWith("QR-")
    ? `/api/customer/tables/qr/${encodeURIComponent(input)}`
    : `/api/customer/tables/number/${encodeURIComponent(input)}`;

  const table = await api(path);
  state.table = table;
  els.tableInput.value = table.tableNumber;
  els.tableStatus.textContent = `${table.tableNumber} ready`;
  els.tableStatus.className = "status ok";
  renderCart();
}

async function placeOrder() {
  if (!state.table || !state.cart.size) return;

  els.placeOrderButton.disabled = true;
  setMessage(els.orderMessage, "Sending order...");

  const payload = {
    tableNumber: state.table.tableNumber,
    qrCode: state.table.qrCode,
    customerNote: els.customerNote.value.trim(),
    items: [...state.cart.values()].map(({ item, quantity }) => ({
      menuItemId: item.id,
      quantity,
    })),
  };

  const order = await api("/api/customer/orders", {
    method: "POST",
    body: JSON.stringify(payload),
  });

  state.cart.clear();
  els.customerNote.value = "";
  renderCart();
  setMessage(els.orderMessage, `Order ${order.orderNumber} placed successfully.`, "success");
}

async function login(formData) {
  const result = await api("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({
      username: formData.get("username"),
      password: formData.get("password"),
    }),
  });

  state.token = result.token;
  state.user = { username: result.username, role: result.role };
  localStorage.setItem("token", state.token);
  localStorage.setItem("user", JSON.stringify(state.user));
  updateSession();
  setMessage(els.loginMessage, "Login successful.", "success");
  await loadStaffData();
}

async function loadStaffData() {
  if (!state.token || !state.user) {
    els.staffContent.className = "staff-content empty";
    els.staffContent.textContent = "Login to see staff data.";
    return;
  }

  els.staffContent.className = "staff-content empty";
  els.staffContent.textContent = "Loading staff data...";

  const role = state.user.role;
  const endpoints = {
    ADMIN: "/api/dashboard/summary",
    CASHIER: "/api/dashboard/summary",
    WAITER: "/api/waiter/orders/new",
    CHEF: "/api/kitchen/orders/new",
  };

  const path = endpoints[role];
  if (!path) {
    els.staffContent.textContent = "No staff view for this role.";
    return;
  }

  const data = await api(path, {
    headers: authHeaders(),
  });

  renderStaffData(role, data);
}

function renderStaffData(role, data) {
  els.staffContent.innerHTML = "";
  els.staffContent.className = "staff-content";

  if (Array.isArray(data)) {
    if (!data.length) {
      els.staffContent.className = "staff-content empty";
      els.staffContent.textContent = "No orders right now.";
      return;
    }

    data.slice(0, 8).forEach((order) => {
      const row = document.createElement("div");
      row.className = "staff-row";
      row.innerHTML = `
        <div>
          <strong>${order.orderNumber}</strong>
          <div class="meta">${order.tableNumber} - ${order.status}</div>
        </div>
        <span class="price">${money.format(Number(order.totalAmount || 0))}</span>
      `;
      els.staffContent.append(row);
    });
    return;
  }

  Object.entries(data).forEach(([key, value]) => {
    const row = document.createElement("div");
    row.className = "staff-row";
    row.innerHTML = `
      <span>${key.replace(/([A-Z])/g, " $1").trim()}</span>
      <strong>${typeof value === "number" ? value.toLocaleString() : value}</strong>
    `;
    els.staffContent.append(row);
  });
}

els.loginForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  setMessage(els.loginMessage, "Logging in...");
  try {
    await login(new FormData(event.currentTarget));
  } catch (error) {
    setMessage(els.loginMessage, error.message, "error");
  }
});

els.logoutButton.addEventListener("click", () => {
  state.token = null;
  state.user = null;
  localStorage.removeItem("token");
  localStorage.removeItem("user");
  updateSession();
  loadStaffData();
});

els.tableForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    await useTable(els.tableInput.value);
  } catch (error) {
    state.table = null;
    els.tableStatus.textContent = error.message;
    els.tableStatus.className = "status bad";
    renderCart();
  }
});

els.categoryFilter.addEventListener("change", renderMenu);

els.menuList.addEventListener("click", (event) => {
  const button = event.target.closest("button[data-add]");
  if (button) changeCart(button.dataset.add, 1);
});

els.cartList.addEventListener("click", (event) => {
  const inc = event.target.closest("button[data-inc]");
  const dec = event.target.closest("button[data-dec]");
  if (inc) changeCart(inc.dataset.inc, 1);
  if (dec) changeCart(dec.dataset.dec, -1);
});

els.placeOrderButton.addEventListener("click", async () => {
  try {
    await placeOrder();
  } catch (error) {
    setMessage(els.orderMessage, error.message, "error");
    renderCart();
  }
});

els.refreshStaffButton.addEventListener("click", async () => {
  try {
    await loadStaffData();
  } catch (error) {
    els.staffContent.className = "staff-content empty";
    els.staffContent.textContent = error.message;
  }
});

const params = new URLSearchParams(window.location.search);
const tableFromUrl = params.get("table") || params.get("tableNumber") || params.get("qrCode");

updateSession();
loadMenu().catch((error) => {
  els.menuList.className = "menu-list empty";
  els.menuList.textContent = error.message;
});
loadStaffData().catch(() => {});
if (tableFromUrl) {
  useTable(tableFromUrl).catch((error) => {
    els.tableStatus.textContent = error.message;
    els.tableStatus.className = "status bad";
  });
}
