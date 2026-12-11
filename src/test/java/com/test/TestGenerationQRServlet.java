package com.test;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import com.controller.GenerationQRServlet;
import com.service.GenerationFeuilleService.Feuille;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import javax.imageio.ImageIO;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Vérifie le parcours scan → feuille → vérification sans configuration JDBC. */
public class TestGenerationQRServlet {
    public static void main(String[] args) throws Exception {
        String precedent = System.getProperty("skaneo.database.config");
        Path dossier = Files.createTempDirectory("skaneo-servlet-");
        System.setProperty("skaneo.database.config", dossier.resolve("absent.xml").toString());
        try {
            Map<String, Object> attributs = new HashMap<>();
            Map<String, Object> memoire = new HashMap<>();
            memoire.put("examqr.csrf", "jeton-test");
            HttpSession session = substitut(HttpSession.class, (objet, methode, valeurs) -> {
                if (methode.getName().equals("getAttribute")) return memoire.get(valeurs[0]);
                if (methode.getName().equals("setAttribute")) memoire.put((String) valeurs[0], valeurs[1]);
                return null;
            });
            Map<String, String> parametres = new HashMap<>(Map.of("csrf", "jeton-test", "action", "scanner",
                    "code", "UA008021FS2026L1", "nomComplet", "Aina Exemple", "niveau", "L1"));
            RequestDispatcher dispatcher = substitut(RequestDispatcher.class, (objet, methode, valeurs) -> null);
            HttpServletRequest requete = substitut(HttpServletRequest.class, (objet, methode, valeurs) -> {
                return switch (methode.getName()) {
                    case "getSession" -> session;
                    case "getParameter" -> parametres.get(valeurs[0]);
                    case "setAttribute" -> { attributs.put((String) valeurs[0], valeurs[1]); yield null; }
                    case "getRequestDispatcher" -> {
                        if (!"/WEB-INF/views/copie-examen.jsp".equals(valeurs[0])) {
                            throw new AssertionError("Vue incorrecte");
                        }
                        yield dispatcher;
                    }
                    default -> null;
                };
            });
            int[] statut = {200};
            HttpServletResponse reponse = substitut(HttpServletResponse.class, (objet, methode, valeurs) -> {
                if (methode.getName().equals("setStatus")) statut[0] = (Integer) valeurs[0];
                return null;
            });
            new ServletTest().scanner(requete, reponse);
            Feuille feuille = (Feuille) attributs.get("feuille");
            if (statut[0] != 200 || feuille == null || attributs.containsKey("erreur")
                    || !"Aina Exemple".equals(feuille.identite()) || !"L1".equals(feuille.niveau())) {
                throw new AssertionError("La feuille doit être créée à partir du badge sans JDBC");
            }
            byte[] png = Base64.getDecoder().decode(((String) attributs.get("qrPng")).split(",", 2)[1]);
            String token = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(
                    new BufferedImageLuminanceSource(ImageIO.read(new ByteArrayInputStream(png)))))).getText();
            if (!token.equals(feuille.token())) throw new AssertionError("QR incorrect");
            parametres.put("code", token);
            attributs.clear();
            new ServletTest().scanner(requete, reponse);
            if (!feuille.equals(attributs.get("feuille"))) throw new AssertionError("Copie introuvable en session");
            parametres.put("code", "badge invalide!");
            attributs.clear();
            new ServletTest().scanner(requete, reponse);
            if (statut[0] != 400 || attributs.containsKey("feuille")) throw new AssertionError("Badge invalide accepté");
            parametres.put("csrf", "invalide");
            new ServletTest().scanner(requete, reponse);
            if (statut[0] != 403) throw new AssertionError("Formulaire invalide accepté");
            System.out.println("[OK] Sans JDBC : génération, identité, PNG décodable, vérification en session, badge et CSRF invalides");
        } finally {
            if (precedent == null) System.clearProperty("skaneo.database.config");
            else System.setProperty("skaneo.database.config", precedent);
            Files.deleteIfExists(dossier);
        }
    }

    private static <T> T substitut(Class<T> type, java.lang.reflect.InvocationHandler gestionnaire) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, gestionnaire));
    }

    private static class ServletTest extends GenerationQRServlet {
        private static final long serialVersionUID = 1L;

        @Override
        public ServletContext getServletContext() {
            return substitut(ServletContext.class, (objet, methode, valeurs) -> null);
        }

        void scanner(HttpServletRequest requete, HttpServletResponse reponse) throws Exception {
            doPost(requete, reponse);
        }
    }
}
