(() => {
    "use strict";

    const root = document.documentElement;
    const themeKey = "ciphervault.dashboard.theme";
    const systemDark = window.matchMedia("(prefers-color-scheme: dark)");
    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

    // Only the color preference goes into local storage.
    let savedTheme = null;
    try {
        const value = window.localStorage.getItem(themeKey);
        if (value === "light" || value === "dark") {
            savedTheme = value;
        }
    } catch {
        // Storage may be unavailable in a restricted browser.
    }

    function systemTheme() {
        return systemDark.matches ? "dark" : "light";
    }

    root.dataset.theme = savedTheme || systemTheme();

    document.addEventListener("DOMContentLoaded", () => {
        const themeButton = document.getElementById("theme-toggle");
        const greeting = document.getElementById("salutation");
        const art = document.getElementById("vault-art");
        const motionButton = document.getElementById("motion-toggle");
        const animatedSrc = art.getAttribute("src");
        let paused = false;

        function showTheme(theme) {
            root.dataset.theme = theme;
            const dark = theme === "dark";
            themeButton.setAttribute("aria-pressed", String(dark));
            themeButton.title = dark ? "Switch to light mode" : "Switch to dark mode";
        }

        showTheme(root.dataset.theme);
        themeButton.hidden = false;
        themeButton.addEventListener("click", () => {
            savedTheme = root.dataset.theme === "dark" ? "light" : "dark";
            showTheme(savedTheme);
            try {
                window.localStorage.setItem(themeKey, savedTheme);
            } catch {
                // The theme still works for this page.
            }
        });

        systemDark.addEventListener("change", () => {
            if (!savedTheme) {
                showTheme(systemTheme());
            }
        });

        function updateGreeting() {
            const hour = new Date().getHours();
            if (hour < 12) {
                greeting.textContent = "Good morning";
            } else if (hour < 18) {
                greeting.textContent = "Good afternoon";
            } else {
                greeting.textContent = "Good evening";
            }
        }

        updateGreeting();
        window.setInterval(updateGreeting, 60000);

        function updateMotion() {
            const still = paused || reducedMotion.matches;
            const src = still ? art.dataset.static : animatedSrc;
            if (art.getAttribute("src") !== src) {
                art.setAttribute("src", src);
            }
            motionButton.hidden = reducedMotion.matches;
            motionButton.dataset.paused = String(paused);
            motionButton.title = paused ? "Play seal animation" : "Pause seal animation";
            motionButton.setAttribute("aria-label", motionButton.title);
        }

        updateMotion();
        motionButton.addEventListener("click", () => {
            paused = !paused;
            updateMotion();
        });
        reducedMotion.addEventListener("change", updateMotion);
    });
})();

/* ==========================================
   DAY 7 — FILE DELETE CONFIRMATION
   ========================================== */

(() => {

    "use strict";

    document.addEventListener("DOMContentLoaded", () => {

        const dialog =
            document.getElementById("delete-dialog");

        const form =
            document.getElementById("delete-form");

        const fileIdInput =
            document.getElementById("delete-file-id");

        const fileNameDisplay =
            document.getElementById("delete-file-name");

        const cancelButton =
            document.getElementById("cancel-delete");

        const confirmButton =
            document.getElementById("confirm-delete");

        const deleteButtons =
            document.querySelectorAll(".cv-delete-button");

        // Verify required elements exist
        if (!dialog ||
            !form ||
            !fileIdInput ||
            !fileNameDisplay ||
            !cancelButton ||
            !confirmButton ||
            typeof dialog.showModal !== "function") {

            return;
        }

        let activeButton = null;

        // Handle delete button clicks
        deleteButtons.forEach((button) => {

            button.hidden = false;

            button.addEventListener("click", () => {

                const fileId = button.dataset.fileId;

                const row = button.closest("tr");

                const fileName =
                    row?.querySelector(".cv-file-name")
                        ?.textContent.trim();

                if (!fileId ||
                    !/^[1-9][0-9]{0,18}$/.test(fileId) ||
                    !fileName) {

                    return;
                }

                activeButton = button;

                // Set selected file details
                fileIdInput.value = fileId;

                fileNameDisplay.textContent = fileName;

                confirmButton.disabled = false;

                confirmButton.textContent = "Delete file";

                // Open confirmation dialog
                dialog.showModal();

                cancelButton.focus();
            });
        });

        // Cancel deletion
        cancelButton.addEventListener("click", () => {

            dialog.close();
        });

        // Reset dialog after closing
        dialog.addEventListener("close", () => {

            fileIdInput.value = "";

            fileNameDisplay.textContent = "";

            confirmButton.disabled = false;

            confirmButton.textContent = "Delete file";

            if (activeButton) {

                activeButton.focus();

                activeButton = null;
            }
        });

        // Prevent duplicate form submissions
        form.addEventListener("submit", (event) => {

            if (!dialog.open ||
                !fileIdInput.value ||
                confirmButton.disabled) {

                event.preventDefault();

                return;
            }

            confirmButton.disabled = true;

            confirmButton.textContent = "Deleting...";
        });

        // Reset state when returning through browser history
        window.addEventListener("pageshow", () => {

            if (dialog.open) {

                dialog.close();
            }

            confirmButton.disabled = false;

            confirmButton.textContent = "Delete file";
        });
    });

})();