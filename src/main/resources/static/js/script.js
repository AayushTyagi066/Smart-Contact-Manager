document.addEventListener("DOMContentLoaded", function () {

    const toggle = document.getElementById("themeToggle");

    // Load saved theme
    const savedTheme = localStorage.getItem("theme");

    if (savedTheme === "dark") {
        document.body.classList.add("dark-mode");
        toggle.classList.replace("bi-moon-fill", "bi-sun-fill");
    }

    // Toggle click
    toggle.addEventListener("click", function () {
        document.body.classList.toggle("dark-mode");

        const isDark = document.body.classList.contains("dark-mode");

        toggle.classList.toggle("bi-moon-fill", !isDark);
        toggle.classList.toggle("bi-sun-fill", isDark);

        localStorage.setItem("theme", isDark ? "dark" : "light");
    });

});


/* Typing Effect */
const text = "Manage Your Contacts Smartly & Securely";
let i = 0;
let typingSpeed = 100;

function typeEffect() {
    const el = document.getElementById("typing-text");
    if (!el) return;

    if (i < text.length) {
        el.innerHTML += text.charAt(i);
        i++;
        setTimeout(typeEffect, typingSpeed);
    }
}

document.addEventListener("DOMContentLoaded", typeEffect);