```javascript
// ==========================================
// NAVBAR ACTIVE LINK
// ==========================================

const navLinks = document.querySelectorAll(".navbar nav a");

navLinks.forEach(function(link) {

    link.addEventListener("click", function() {

        navLinks.forEach(function(item) {
            item.classList.remove("active");
        });

        this.classList.add("active");

    });

});


// ==========================================
// SCROLL NAVBAR EFFECT
// ==========================================

window.addEventListener("scroll", function() {

    const navbar = document.querySelector(".navbar");

    if (window.scrollY > 50) {

        navbar.style.boxShadow =
            "0 12px 35px rgba(0,0,0,0.18)";

    } else {

        navbar.style.boxShadow =
            "0 12px 35px rgba(0,0,0,0.12)";

    }

});


// ==========================================
// MODULE CLICK
// ==========================================

const moduleLinks =
    document.querySelectorAll(".module-card a");

moduleLinks.forEach(function(link) {

    link.addEventListener("click", function(event) {

        event.preventDefault();

        const moduleName =
            this.closest(".module-card")
                .querySelector("h3")
                .innerText;

        alert(
            moduleName +
            " module will be connected with the system."
        );

    });

});


// ==========================================
// SCROLL ANIMATION
// ==========================================

const animatedElements =
    document.querySelectorAll(
        ".why-card, .module-card, .contact-card, .report-cards > div"
    );


const observer =
    new IntersectionObserver(

        function(entries) {

            entries.forEach(function(entry) {

                if (entry.isIntersecting) {

                    entry.target.style.opacity = "1";

                    entry.target.style.transform =
                        "translateY(0)";

                }

            });

        },

        {
            threshold: 0.1
        }

    );


animatedElements.forEach(function(element) {

    element.style.opacity = "0";

    element.style.transform =
        "translateY(25px)";

    element.style.transition =
        "opacity .6s ease, transform .6s ease";

    observer.observe(element);

});
```
