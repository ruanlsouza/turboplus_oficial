
// Turbo Plus - Interações do hotsite

document.addEventListener("DOMContentLoaded", function () {

    // Fecha o menu mobile ao clicar em uma seção
    const menuLinks = document.querySelectorAll(
        "#menuPublico .nav-link"
    );

    const menuCollapse = document.getElementById("menuPublico");

    menuLinks.forEach(link => {

        link.addEventListener("click", function () {

            if (
                menuCollapse &&
                menuCollapse.classList.contains("show")
            ) {
                bootstrap.Collapse
                    .getOrCreateInstance(menuCollapse)
                    .hide();
            }

        });

    });

});
