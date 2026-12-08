
/* ============================================================
   REGISZTRÁCIÓ - FORGE BUDAPEST
============================================================ */

/* ----------------------------------------------------------
   1. BACKEND KAPCSOLAT IMPORTÁLÁSA
---------------------------------------------------------- */

import { apiPost } from "../mindegyik oldalhoz/osszekotes.js";

console.log("[REGISTER] Regisztrációs modul betöltve.");

// Ezt az útvonalat ellenőrizni kell a backendben.
const REGISTER_ENDPOINT = "/api/users";

/* ----------------------------------------------------------
   2. REGISZTRÁCIÓS ŰRLAP ÉS HTML ELEMEK
---------------------------------------------------------- */

const registerForm = document.querySelector("#register-form");
const registerMessage = document.querySelector("#register-message");

const nameInput = document.querySelector("#name");
const emailInput = document.querySelector("#email");
const passwordInput = document.querySelector("#password");
const confirmPasswordInput = document.querySelector("#password2");

console.log("[REGISTER] HTML elemek:", {
    form: !!registerForm,
    message: !!registerMessage,
    name: !!nameInput,
    email: !!emailInput,
    password: !!passwordInput,
    confirmPassword: !!confirmPasswordInput
});

/* ----------------------------------------------------------
   3. HTML ELEMEK ELLENŐRZÉSE
---------------------------------------------------------- */

if (!registerForm || !registerMessage || !nameInput ||
    !emailInput || !passwordInput || !confirmPasswordInput) {

    console.error("[REGISTER] Hiányzó HTML elem! Ellenőrizd az ID-kat.");

} else {

    /* ----------------------------------------------------------
       4. REGISZTRÁCIÓS ŰRLAP ELKÜLDÉSE
    ---------------------------------------------------------- */

    registerForm.addEventListener("submit", async (event) => {
        event.preventDefault();

        console.log("[REGISTER] Regisztrációs gomb megnyomva.");

        /* ----------------------------------------------------------
           5. FELHASZNÁLÓI ADATOK BEOLVASÁSA
        ---------------------------------------------------------- */

        const username = nameInput.value.trim();
        const email = emailInput.value.trim();
        const password = passwordInput.value;
        const confirmPassword = confirmPasswordInput.value;

        const submitButton =
            registerForm.querySelector('button[type="submit"]');

        registerMessage.textContent = "";
        registerMessage.style.color = "#ff7c7c";

        /* ----------------------------------------------------------
           6. ADATOK ELLENŐRZÉSE
        ---------------------------------------------------------- */

        if (!username || !email || !password || !confirmPassword) {
            console.error("[REGISTER] Hiányzó regisztrációs adat.");

            registerMessage.textContent =
                "Minden mezőt ki kell tölteni!";
            return;
        }

        if (password.length < 8) {
            console.error("[REGISTER] Túl rövid jelszó.");

            registerMessage.textContent =
                "A jelszónak legalább 8 karakterből kell állnia!";
            return;
        }

        /* ----------------------------------------------------------
           7. JELSZAVAK EGYEZÉSÉNEK ELLENŐRZÉSE
        ---------------------------------------------------------- */

        if (password !== confirmPassword) {
            console.error("[REGISTER] A két jelszó nem egyezik.");

            registerMessage.textContent =
                "A két jelszó nem egyezik!";
            return;
        }

        /* ----------------------------------------------------------
           8. REGISZTRÁCIÓ ELKÜLDÉSE A BACKENDNEK
        ---------------------------------------------------------- */

        try {
            if (submitButton) submitButton.disabled = true;

            console.log("[REGISTER] Backend regisztráció indítása.");

            const result = await apiPost(REGISTER_ENDPOINT, {
                username,
                email,
                password
            });

            console.log("[REGISTER] Backend válasz sikeres.");
            console.log("[REGISTER] Token érkezett:", !!result?.token);

            /* ----------------------------------------------------------
               9. REGISZTRÁCIÓ ÉS BEJELENTKEZÉS ELVÁLASZTÁSA
            ---------------------------------------------------------- */

            // A regisztráció nem jelent automatikus bejelentkezést.
            // Nem mentünk JWT-t, és nem állítjuk át a heIsLogin értékét.

            console.log("[REGISTER] Regisztráció sikeres.");
            console.log("[REGISTER] Bejelentkezés külön szükséges.");

            /* ----------------------------------------------------------
               10. SIKERES REGISZTRÁCIÓ
            ---------------------------------------------------------- */

            registerMessage.style.color = "#cfff00";
            registerMessage.textContent =
                "Sikeres regisztráció! Most már bejelentkezhetsz.";

            FORGE.notify("Sikeres regisztráció!");

            registerForm.reset();

            /* ----------------------------------------------------------
               11. ÁTIRÁNYÍTÁS A BEJELENTKEZÉSHEZ
            ---------------------------------------------------------- */

            window.location.href = FORGE.url("login");

        } catch (error) {

            /* ----------------------------------------------------------
               12. HIBA MEGJELENÍTÉSE
            ---------------------------------------------------------- */

            console.error("[REGISTER] REGISZTRÁCIÓS HIBA:", error);
            console.error("[REGISTER] Hiba típusa:", error.name);
            console.error("[REGISTER] Hibaüzenet:", error.message);

            registerMessage.style.color = "#ff7c7c";
            registerMessage.textContent =
                "Sikertelen regisztráció! " + error.message;

        } finally {
            if (submitButton) submitButton.disabled = false;
        }
    });
}

            /* ----------------------------------------------------------
               13. JELSZÓ GENERÁLÁSA
            ---------------------------------------------------------- */

function generatePassword() {
    const length = 12;
    const charset = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()_+~`|}{[]:;?><,./-=";
    let password = "";
    for (let i = 0; i < length; i++) {
        password += charset.charAt(Math.floor(Math.random() * charset.length));
    }
    document.getElementById("password").value = password;
    document.getElementById("password2").value = password;
}