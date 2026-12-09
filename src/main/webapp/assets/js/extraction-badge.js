function champTexte(valeur) {
    return typeof valeur === "string" ? valeur.trim() : "";
}

export function extraireBadge(contenu) {
    const texte = champTexte(contenu);
    let donnees;
    let nomComplet;

    if (texte.startsWith("{")) {
        try {
            donnees = JSON.parse(texte);
        } catch {
            return null;
        }
    } else {
        const champs = texte.split("|").map(champTexte);
        if (champs.length > 2 || champs.includes("")) {
            return null;
        }
        const numero = champs.pop();
        if (!/\d/.test(numero)) {
            return null;
        }
        nomComplet = champs[0];
        donnees = { num_inscription: numero };
    }

    const numInscription = champTexte(donnees.num_inscription ?? donnees.numInscription);
    if (!/^[A-Za-z0-9][A-Za-z0-9/_-]{0,19}$/.test(numInscription)) {
        return null;
    }

    const badge = {
        numInscription,
        nom: champTexte(donnees.nom),
        prenom: champTexte(donnees.prenom),
        niveau: champTexte(donnees.niveau)
    };
    if (nomComplet) {
        badge.nomComplet = nomComplet;
        const licence = /^UA\d+FS\d{4}(L[1-3])$/.exec(numInscription);
        badge.niveau = licence?.[1] ?? "";
    }
    return badge;
}
