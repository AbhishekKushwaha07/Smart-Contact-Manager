let currentTheme = getTheme();

changeTheme();

function changeTheme() {
  //currentTheme set to web page
  document.querySelector("html").classList.add(currentTheme);

  const themeChangeButton = document.getElementById("theme-change-button");

  themeChangeButton.addEventListener("click", (e) => {
    const oldTheme = currentTheme;

    if (currentTheme === "dark") {
      currentTheme = "light";
    } else {
      currentTheme = "dark";
    }

    setTheme(currentTheme);
    document.querySelector("html").classList.remove(oldTheme);
    document.querySelector("html").classList.add(currentTheme);

    themeChangeButton.querySelector("span").innerText =
      currentTheme === "dark" ? "dark" : "Light";
  });
}

function setTheme(theme) {
  localStorage.setItem("theme", theme);
}

function getTheme() {
  return localStorage.getItem("theme") || "light";
}
