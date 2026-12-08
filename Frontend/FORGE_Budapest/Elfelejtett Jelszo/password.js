
/* ============================================================
   ELFELEJTETT JELSZÓ - FORGE BUDAPEST
============================================================ */

/* ----------------------------------------------------------
   1. BACKEND KAPCSOLAT IMPORTÁLÁSA
---------------------------------------------------------- */

import { apiPost } from "../mindegyik oldalhoz/osszekotes.js";

console.log("[PASSWORD] Jelszó-visszaállító modul betöltve.");

/* ----------------------------------------------------------
   2. BACKEND API VÉGPONTOK
---------------------------------------------------------- */

// Ezeket a végpontokat a backendnek is támogatnia kell.

const FORGOT_ENDPOINT = "/api/auth/forgot-password";
const RESET_ENDPOINT = "/api/auth/reset-password";

/* ----------------------------------------------------------
   3. HTML ELEMEK
---------------------------------------------------------- */

const forgotForm = document.querySelector("#forgot-form");
const resetForm = document.querySelector("#reset-form");

const emailInput = document.querySelector("#reset-email");
const newPasswordInput = document.querySelector("#new-password");
const confirmPasswordInput = document.querySelector("#confirm-password");

const forgotMessage = document.querySelector("#forgot-message");
const resetMessage = document.querySelector("#reset-message");

const sendButton = document.querySelector("#send-reset");
const saveButton = document.querySelector("#save-password");

/* ----------------------------------------------------------
   4. HTML ELEMEK ELLENŐRZÉSE
---------------------------------------------------------- */

console.log("[PASSWORD] HTML elemek:", {
    forgotForm: !!forgotForm,
    resetForm: !!resetForm,
    email: !!emailInput,
    newPassword: !!newPasswordInput,
    confirmPassword: !!confirmPasswordInput
});

/* ----------------------------------------------------------
   5. ÜZENET MEGJELENÍTÉSE
---------------------------------------------------------- */

function showMessage(element, message, success = false) {

    if (!element) return;

    element.textContent = message;

    element.classList.remove("success", "error");
    element.classList.add(success ? "success" : "error");
}

/* ----------------------------------------------------------
   6. VISSZAÁLLÍTÓ TOKEN ELLENŐRZÉSE
---------------------------------------------------------- */

const params = new URLSearchParams(window.location.search);
const resetToken = params.get("token");

if (resetToken) {

    console.log("[PASSWORD] Visszaállító token található a linkben.");

    if (forgotForm) forgotForm.hidden = true;
    if (resetForm) resetForm.hidden = false;

    // A token ne maradjon a böngésző címsorában.
    window.history.replaceState(
        null,
        "",
        window.location.pathname
    );

} else {

    console.log("[PASSWORD] E-mailes visszaállítás mód.");

    if (forgotForm) forgotForm.hidden = false;
    if (resetForm) resetForm.hidden = true;
}

/* ----------------------------------------------------------
   7. VISSZAÁLLÍTÓ E-MAIL KÉRÉSE
---------------------------------------------------------- */

if (forgotForm && emailInput && forgotMessage) {

    forgotForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        const email = emailInput.value.trim();

        showMessage(forgotMessage, "");

        if (!email || !emailInput.checkValidity()) {

            showMessage(
                forgotMessage,
                "Adj meg egy érvényes e-mail-címet!"
            );

            return;
        }

        /* ----------------------------------------------------------
           8. E-MAIL KÜLDÉSÉNEK KÉRÉSE A BACKENDTŐL
        ---------------------------------------------------------- */

        try {

            if (sendButton) sendButton.disabled = true;

            console.log("[PASSWORD] Visszaállítási kérés indítása.");

            await apiPost(FORGOT_ENDPOINT, {
                email
            });

            /* ----------------------------------------------------------
               9. SIKERES VISSZAJELZÉS
            ---------------------------------------------------------- */

            showMessage(
                forgotMessage,
                "Ha létezik ilyen e-mail-címmel fiók, " +
                "megkapod a visszaállító hivatkozást.",
                true
            );

            console.log("[PASSWORD] A backend elfogadta a kérést.");

        } catch (error) {

            /* ----------------------------------------------------------
               10. HIBAKEZELÉS
            ---------------------------------------------------------- */

            console.error("[PASSWORD] E-mail kérési hiba:", error);

            showMessage(
                forgotMessage,
                "A visszaállítási kérést nem sikerült elküldeni. " +
                "Próbáld újra később!"
            );

        } finally {

            if (sendButton) sendButton.disabled = false;
        }
    });
}

/* ----------------------------------------------------------
   11. ÚJ JELSZÓ MENTÉSE
---------------------------------------------------------- */

if (resetForm && newPasswordInput &&
    confirmPasswordInput && resetMessage) {

    resetForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        const password = newPasswordInput.value;
        const confirmPassword = confirmPasswordInput.value;

        showMessage(resetMessage, "");

        /* ----------------------------------------------------------
           12. JELSZAVAK ELLENŐRZÉSE
        ---------------------------------------------------------- */

        if (!resetToken) {

            showMessage(
                resetMessage,
                "Hiányzik a visszaállító token. " +
                "Kérj új visszaállító linket!"
            );

            return;
        }

        if (password.length < 8) {

            showMessage(
                resetMessage,
                "A jelszónak legalább 8 karakterből kell állnia!"
            );

            return;
        }

        if (password !== confirmPassword) {

            showMessage(
                resetMessage,
                "A két jelszó nem egyezik meg!"
            );

            return;
        }

        /* ----------------------------------------------------------
           13. ÚJ JELSZÓ ELKÜLDÉSE A BACKENDNEK
        ---------------------------------------------------------- */

        try {

            if (saveButton) saveButton.disabled = true;

            console.log("[PASSWORD] Új jelszó mentésének indítása.");

            await apiPost(RESET_ENDPOINT, {
                token: resetToken,
                newPassword: password
            });

            /* ----------------------------------------------------------
               14. SIKERES JELSZÓMÓDOSÍTÁS
            ---------------------------------------------------------- */

            showMessage(
                resetMessage,
                "Sikeresen módosítottad a jelszavad! " +
                "Most már bejelentkezhetsz.",
                true
            );

            newPasswordInput.value = "";
            confirmPasswordInput.value = "";

            if (saveButton) saveButton.disabled = true;

            console.log("[PASSWORD] Jelszó módosítva.");

        } catch (error) {

            /* ----------------------------------------------------------
               15. HIBAKEZELÉS
            ---------------------------------------------------------- */

            console.error("[PASSWORD] Jelszó módosítási hiba:", error);

            showMessage(
                resetMessage,
                "Nem sikerült módosítani a jelszót. " +
                "Lehet, hogy a link lejárt vagy már felhasználták."
            );

        } finally {

            if (saveButton && !resetMessage.classList.contains("success")) {
                saveButton.disabled = false;
            }
        }
    });
}
