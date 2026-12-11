import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import test from "node:test";

test("la fiche suit les lectures sans être effacée entre deux images", async (scenario) => {
    const dessin = { getImageData: () => ({ data: [], width: 1, height: 1 }) };
    for (const methode of ["drawImage", "setTransform", "clearRect", "beginPath", "moveTo", "lineTo", "closePath", "stroke"]) {
        dessin[methode] = () => {};
    }
    const element = () => ({
        dataset: {}, getContext: () => dessin, setAttribute() {},
        addEventListener(type, action) { this[type] = action; }
    });
    const vue = readFileSync(new URL("../src/main/webapp/WEB-INF/views/presence.jsp", import.meta.url), "utf8");
    const champs = Object.fromEntries(Array.from(vue.matchAll(/\bid="([\w-]+)"/g), ([, id]) => [id, element()]));
    const envois = [];
    const identiteEnvoyee = {};
    champs["scan-copie"].elements = {
        namedItem: (nom) => identiteEnvoyee[nom] ??= {}
    };
    champs["scan-copie"].requestSubmit = () => envois.push(champs["code-copie"].value);
    champs["traiter-copie"].checked = false;
    Object.assign(champs["camera-video"], { videoWidth: 640, videoHeight: 480, readyState: 2, async play() {} });
    champs["cadre-qr"].hidden = true;
    const piste = { addEventListener() {}, stop() {} };
    const flux = { getVideoTracks: () => [piste], getTracks: () => [piste] };
    const point = { x: 1, y: 1 };
    const location = { topLeftCorner: point, topRightCorner: point, bottomLeftCorner: point, bottomRightCorner: point };
    let codeQr;
    let prochaineTrame;
    const globaux = {
        document: { getElementById: (id) => champs[id], createElement: element },
        navigator: { mediaDevices: { getUserMedia: async () => flux } },
        HTMLMediaElement: { HAVE_CURRENT_DATA: 2 },
        window: {
            jsQR: () => codeQr, addEventListener() {}, cancelAnimationFrame() {},
            requestAnimationFrame(action) { prochaineTrame = action; return 1; }
        }
    };
    for (const [nom, valeur] of Object.entries(globaux)) {
        const precedent = Object.getOwnPropertyDescriptor(globalThis, nom);
        Object.defineProperty(globalThis, nom, { configurable: true, value: valeur });
        scenario.after(() => {
            if (precedent) Object.defineProperty(globalThis, nom, precedent);
            else delete globalThis[nom];
        });
    }
    await import("../src/main/webapp/assets/js/presence.js");
    await champs["camera-bouton"].click();
    function scanner(texte, temps) {
        codeQr = texte === null ? null : { data: texte, location };
        prochaineTrame(temps);
    }

    scanner("Aina Exemple|UA000042FS2026L2", 200);
    const resume = champs["camera-message"].textContent;
    assert.match(resume, /Aina Exemple.*UA000042FS2026L2.*L2/);
    assert.equal(champs["eleve-nom"].textContent, "Aina Exemple");
    assert.equal(champs["fiche-badge"].hidden, false);
    scanner(null, 1000);
    assert.equal(champs["cadre-qr"].hidden, true);
    assert.equal(champs["camera-message"].textContent, resume);
    assert.equal(champs["fiche-badge"].hidden, false);

    scanner("SKANEO-TEST", 1200);
    assert.equal(champs["fiche-badge"].hidden, true);
    assert.equal(champs["lecture-qr"].open, true);
    assert.equal(champs["contenu-qr"].textContent, "SKANEO-TEST");
    scanner("", 1400);
    assert.equal(champs["lecture-qr"].hidden, true);
    assert.match(champs["camera-message"].textContent, /sans texte/);
    scanner("00042", 1600);
    assert.equal(champs["eleve-numero"].textContent, "00042");
    assert.equal(champs["lecture-qr"].open, false);
    await champs["camera-bouton"].click();
    assert.equal(champs["contenu-qr"].textContent, "");
    assert.equal(champs["presence-statut"].textContent, "En attente d’un badge");
    assert.deepEqual(envois, []);

    champs["traiter-copie"].checked = true;
    for (const [contenu, attendu] of [
        ['{"nom":"Exemple","num_inscription":"UA008021FS2026L1"}', "UA008021FS2026L1"],
        ["Aina Exemple|UA000042FS2026L2", "UA000042FS2026L2"],
        ["00042", "00042"], ["A".repeat(43), "A".repeat(43)]
    ]) {
        await champs["camera-bouton"].click();
        scanner("SKANEO-TEST", 200);
        const avant = envois.length;
        scanner(contenu, 400);
        scanner(contenu, 600);
        assert.equal(envois.length, avant + 1);
        assert.equal(envois.at(-1), attendu);
        if (contenu.startsWith("{")) assert.equal(identiteEnvoyee.nom.value, "Exemple");
        if (contenu.includes("|")) {
            assert.equal(identiteEnvoyee.nomComplet.value, "Aina Exemple");
            assert.equal(identiteEnvoyee.niveau.value, "L2");
        }
        if (attendu.length === 43) {
            assert.equal(champs["contenu-qr"].textContent, "");
            assert.equal(identiteEnvoyee.nomComplet.value, "");
        }
        await champs["camera-bouton"].click();
    }
});
