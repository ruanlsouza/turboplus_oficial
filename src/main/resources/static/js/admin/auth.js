
const AUTH_KEY = "turboPlusAdminAuth";

// Verifica se existe autenticação
function adminAutenticado() {
    return localStorage.getItem(AUTH_KEY) === "true";
}

// Protege as páginas administrativas
function protegerPaginaAdmin() {
    if (!adminAutenticado()) {
        window.location.replace("/admin/login");
    }
}

// Impede que administrador autenticado volte ao login
function verificarLoginAdmin() {
    if (adminAutenticado()) {
        window.location.replace("/admin/dashboard");
    }
}

// Realiza login
function realizarLoginAdmin() {
    localStorage.setItem(AUTH_KEY, "true");
}

// Realiza logout
function sairAdmin() {
    localStorage.removeItem(AUTH_KEY);
    sessionStorage.clear();

    window.location.replace("/admin/login");
}