(() => {

    "use strict";

    const root = document.documentElement;

    const themeKey = "ciphervault.dashboard.theme";

    let theme = null;

    try {

        const savedTheme =
            window.localStorage.getItem(themeKey);

        if (savedTheme === "dark" ||
            savedTheme === "light") {

            theme = savedTheme;
        }

    } catch {

        // Browser storage may be unavailable.
    }

    if (!theme) {

        theme = window.matchMedia(
            "(prefers-color-scheme: dark)"
        ).matches
            ? "dark"
            : "light";
    }

    root.dataset.theme = theme;

})();