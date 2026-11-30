
import { apiPost } from "./osszekotes.js";

/* ----------------------------------------------------------
   1. FELHASZNÁLÓ BEJELENTKEZTETÉSE
---------------------------------------------------------- */

export async function loginUser(identifier, password) {

    console.log("[LOGIN] Bejelentkezési kérés indítása.");

    const response = await apiPost("/api/auth/login", {
        identifier,
        password
    });

    /* ----------------------------------------------------------
       2. JWT TOKEN ELLENŐRZÉSE
    ---------------------------------------------------------- */

    if (!response || !response.token) {
        console.error("[LOGIN] Nem érkezett JWT token!");

        throw new Error("A backend nem küldött JWT tokent.");
    }

    const token = response.token;

    console.log("[LOGIN] JWT token megérkezett.");

    if (token.split(".").length !== 3) {
        console.error("[LOGIN] Nem megfelelő JWT formátum.");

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
        console.error("[LOGIN] A kapott JWT már lejárt.");

        throw new Error("Lejárt JWT token.");
    }

    /* ----------------------------------------------------------
       3. AKTUÁLIS FELHASZNÁLÓ ADATAI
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
            null
    };

    /* ----------------------------------------------------------
       4. BEJELENTKEZÉSI ÁLLAPOT MENTÉSE
    ---------------------------------------------------------- */

    if (!window.FORGE?.auth) {
        throw new Error("A közös bejelentkezési kezelés nem töltődött be.");
    }

    FORGE.auth.saveLogin(token, user);

    console.log("[LOGIN] Sikeres bejelentkezés.");
    console.log("[LOGIN] Felhasználó ID:", user.id);
    console.log("[LOGIN] JWT lejárat:",
        tokenData.exp
            ? new Date(tokenData.exp * 1000).toLocaleString("hu-HU")
            : "Nincs exp mező"
    );

    return response;
}

/* ----------------------------------------------------------
   5. KIJELENTKEZÉS
---------------------------------------------------------- */

export function logoutUser() {
    FORGE.auth.logout();
}

/* ----------------------------------------------------------
   6. BEJELENTKEZÉS ELLENŐRZÉSE
---------------------------------------------------------- */

export function isLoggedIn() {
    return FORGE.auth.getLoginState().heIsLogin;
}
