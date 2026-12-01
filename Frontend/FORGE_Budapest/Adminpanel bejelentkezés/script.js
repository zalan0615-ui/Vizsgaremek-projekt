
/* ============================================================
   ADMIN BEJELENTKEZÉS - FORGE BUDAPEST
============================================================ */

/* ----------------------------------------------------------
   1. ADMIN BEJELENTKEZÉS IMPORTÁLÁSA
---------------------------------------------------------- */

import { loginAdmin } from "../mindegyik oldalhoz/login.js";

console.log("[ADMIN LOGIN] Admin modul betöltve.");

/* ----------------------------------------------------------
   2. HTML ELEMEK KIVÁLASZTÁSA
---------------------------------------------------------- */

const adminForm = document.querySelector("#admin-login");
const adminName = document.querySelector("#admin-name");
const adminPassword = document.querySelector("#admin-password");
const adminError = document.querySelector("#admin-error");
const showPassword = document.querySelector(".show-password");

console.log("[ADMIN LOGIN] HTML elemek:", {
    form: !!adminForm,
    username: !!adminName,
    password: !!adminPassword,
    error: !!adminError
});

/* ----------------------------------------------------------
   3. JELSZÓ MEGJELENÍTÉSE
---------------------------------------------------------- */

if (showPassword && adminPassword) {

    showPassword.addEventListener("click", () => {

        adminPassword.type =
            adminPassword.type === "password"
                ? "text"
                : "password";

    });

} else {
    console.warn("[ADMIN LOGIN] Jelszó megjelenítő gomb hiányzik.");
}

/* ----------------------------------------------------------
   4. ADMIN BEJELENTKEZÉSI ŰRLAP
---------------------------------------------------------- */

if (adminForm && adminName && adminPassword && adminError) {

    adminForm.addEventListener("submit", async (event) => {
        event.preventDefault();

        console.log("[ADMIN LOGIN] Bejelentkezési gomb megnyomva.");

        const identifier = adminName.value.trim();
        const password = adminPassword.value;

        const submitButton =
            adminForm.querySelector('button[type="submit"]');

        adminError.textContent = "";

        /* ----------------------------------------------------------
           5. ADATOK ELLENŐRZÉSE
        ---------------------------------------------------------- */

        if (!identifier || !password) {

            console.error("[ADMIN LOGIN] Hiányzó bejelentkezési adat.");

            adminError.textContent =
                "Minden mezőt ki kell tölteni!";

            return;
        }

        /* ----------------------------------------------------------
           6. ADMIN BACKEND MEGHÍVÁSA
        ---------------------------------------------------------- */

        try {
            if (submitButton) submitButton.disabled = true;

            console.log("[ADMIN LOGIN] POST /api/auth/Adminlogin");

            const result = await loginAdmin(identifier, password);

            console.log("[ADMIN LOGIN] Backend bejelentkezés sikeres.");
            console.log("[ADMIN LOGIN] Token érkezett:", !!result?.token);

            /* ----------------------------------------------------------
               7. JWT ÉS BEJELENTKEZÉSI ÁLLAPOT ELLENŐRZÉSE
            ---------------------------------------------------------- */

            if (!result?.token) {
                throw new Error("Nem érkezett JWT token.");
            }

            const state = FORGE.auth.refreshLogin();

            if (!state.heIsLogin) {
                throw new Error("A bejelentkezési állapot nem aktív.");
            }

            console.log("[ADMIN LOGIN] heIsLogin:", state.heIsLogin);
            console.log("[ADMIN LOGIN] Admin felhasználó:", state.user);

            /* ----------------------------------------------------------
               8. ADMIN MUNKAMENET MENTÉSE
            ---------------------------------------------------------- */

            FORGE.store.set("session", {
                name: state.user.name,
                role: "ADMIN"
            });

            console.log("[ADMIN LOGIN] Admin munkamenet elmentve.");

            /* ----------------------------------------------------------
               9. ADMINPANEL MEGNYITÁSA
            ---------------------------------------------------------- */

            FORGE.notify("Sikeres admin bejelentkezés!");

            console.log("[ADMIN LOGIN] Átirányítás az adminpanelre.");

            window.location.href = FORGE.url("admin");

        } catch (error) {

            /* ----------------------------------------------------------
               10. HIBAKEZELÉS
            ---------------------------------------------------------- */

            console.error("[ADMIN LOGIN] BEJELENTKEZÉSI HIBA:", error);
            console.error("[ADMIN LOGIN] Hiba típusa:", error.name);
            console.error("[ADMIN LOGIN] Hibaüzenet:", error.message);

            adminError.textContent =
                "Sikertelen admin bejelentkezés! " + error.message;

        } finally {
            if (submitButton) submitButton.disabled = false;
        }
    });

} else {
    console.error("[ADMIN LOGIN] Hiányzó HTML elem.");
}
