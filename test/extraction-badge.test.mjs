import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import test from "node:test";
import { extraireBadge } from "../src/main/webapp/assets/js/extraction-badge.js";

test("extrait les quatre champs du badge de démonstration", () => {
    const contenu = readFileSync(new URL("../docs/badge-exemple.json", import.meta.url), "utf8");
    assert.deepEqual(extraireBadge(contenu), {
        numInscription: "UA008021FS2026L1", nom: "Exemple", prenom: "Aina", niveau: "L1"
    });
});

test("conserve les zéros du numéro seul sans inventer d’identité", () => {
    assert.deepEqual(extraireBadge("  00042\n"), { numInscription: "00042", nom: "", prenom: "", niveau: "" });
});

test("lit le badge universitaire sans découper un nom composé", () => {
    assert.deepEqual(extraireBadge("  Léa Marie DU BOURG | UA000042FS2026L2\n"), {
        nomComplet: "Léa Marie DU BOURG", numInscription: "UA000042FS2026L2", nom: "", prenom: "", niveau: "L2"
    });
});

test("conserve le numéro d’un badge sans supposer son niveau", () => {
    assert.deepEqual(extraireBadge("Exemple|00042"), {
        nomComplet: "Exemple", numInscription: "00042", nom: "", prenom: "", niveau: ""
    });
});

test("accepte la clé Java et ne copie que les champs texte prévus", () => {
    const contenu = JSON.stringify({ numInscription: "A-2026/1", prenom: "  Léa ", nom: 7, presence: "Présent" });
    assert.deepEqual(extraireBadge(contenu), { numInscription: "A-2026/1", nom: "", prenom: "Léa", niveau: "" });
});

test("ne confond pas un QR quelconque ou mal formé avec un badge", () => {
    const inconnus = [null, "", "SKANEO-TEST", "https://exemple.test/42", "texte 42", "{incomplet",
        "[]", '{"nom":"Exemple"}', '{"num_inscription":42}', "1".repeat(21),
        " | 00042", "Exemple| ", "Exemple|00042|autre", "Nom2|sans-chiffre", "Exemple|12 34"];
    for (const contenu of inconnus) {
        assert.equal(extraireBadge(contenu), null, String(contenu));
    }
});
