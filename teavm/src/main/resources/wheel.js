// Locks the scroll wheel while playing (so you dont on scroll page by mistake)
window.addEventListener("wheel", function(e) {
    e.preventDefault();
}, { passive: false });
