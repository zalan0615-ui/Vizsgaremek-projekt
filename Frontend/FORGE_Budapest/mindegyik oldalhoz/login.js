
/* ============================================================
   FORGE BUDAPEST - FELHASZNÁLÓI ÉS ADMIN BEJELENTKEZÉS
============================================================ */

import { apiPost } from "./osszekotes.js";

/* ----------------------------------------------------------
   1. KÖZÖS JWT TOKEN FELDOLGOZÁS
---------------------------------------------------------- */

function processLogin(response, identifier, role) {

    if (!response?.token) {
        console.error("[LOGIN] Nem érkezett JWT token.");
        throw new Error("A backend nem küldött JWT tokent.");
    }

    const token = response.token;

    if (token.split(".").length !== 3) {
        throw new Error("Hibás JWT formátum.");
    }

    let tokenData;

    try {
        const payload = token.split(".")[1]
            .replace(/-/g, "+")
            .replace(/_/g, "/");

        tokenData = JSON.parse(atob(payload));

    } catch (error) {
        console.error("[LOGIN] JWT feldolgozási hiba:", error);
        throw new Error("A JWT token nem olvasható.");
    }

    if (tokenData.exp && tokenData.exp * 1000 <= Date.now()) {
        throw new Error("A kapott JWT token lejárt.");
    }

    /* ----------------------------------------------------------
       2. FELHASZNÁLÓ ADATAINAK ÖSSZEÁLLÍTÁSA
    ---------------------------------------------------------- */

    const backendUser = response.user || {};

    const user = {
        id: backendUser.id ??
            tokenData.id ??
            tokenData.userId ??
            null,

        name: backendUser.username ??
            backendUser.name ??
            tokenData.username ??
            tokenData.email ??
            tokenData.sub ??
            identifier,

        email: backendUser.email ??
            tokenData.email ??
            (identifier.includes("@") ? identifier : null),

        image: backendUser.image ??
            backendUser.imageUrl ??
            tokenData.image ??
            null,

        role: role
    };

    /* ----------------------------------------------------------
       3. TOKEN ÉS BEJELENTKEZÉSI ÁLLAPOT MENTÉSE
    ---------------------------------------------------------- */

    if (!window.FORGE?.auth) {
        throw new Error("A FORGE.auth nem található.");
    }

    FORGE.auth.saveLogin(token, user);

    console.log("[LOGIN] JWT token megérkezett.");
    console.log("[LOGIN] Bejelentkezett felhasználó ID:", user.id);
    console.log("[LOGIN] Bejelentkezés típusa:", role);
    console.log("[LOGIN] heIsLogin:", FORGE.auth.heIsLogin);

    return response;
}

/* ----------------------------------------------------------
   4. NORMÁL FELHASZNÁLÓ BEJELENTKEZÉSE
---------------------------------------------------------- */

export async function loginUser(identifier, password) {

    console.log("[USER LOGIN] Bejelentkezés indítása.");

    const response = await apiPost("/api/auth/Userlogin", {
        identifier,
        password
    });

    console.log("[USER LOGIN] Backend válasz sikeres.");

    return processLogin(response, identifier, "USER");
}

/* ----------------------------------------------------------
   5. ADMIN BEJELENTKEZÉSE
---------------------------------------------------------- */

export async function loginAdmin(identifier, password) {

    console.log("[ADMIN LOGIN] Admin bejelentkezés indítása.");

    const response = await apiPost("/api/auth/Adminlogin", {
        identifier,
        password
    });

    console.log("[ADMIN LOGIN] Backend válasz sikeres.");

    return processLogin(response, identifier, "ADMIN");
}

/* ----------------------------------------------------------
   6. KIJELENTKEZÉS
---------------------------------------------------------- */

export function logoutUser() {
    FORGE.auth.logout();
    localStorage.removeItem("forge_session");
}

/* ----------------------------------------------------------
   7. BEJELENTKEZÉS ELLENŐRZÉSE
---------------------------------------------------------- */

export function isLoggedIn() {
    return FORGE.auth.getLoginState().heIsLogin;
}
