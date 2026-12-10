document.getElementById("imprimer-feuille").addEventListener("click", function () {
    window.print();
});

// La sélection de note sert à l’aperçu et à l’impression.
document.getElementById("notation-feuille").addEventListener("submit", function (event) {
    event.preventDefault();
});
