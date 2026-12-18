-- Inscrit TOUS les étudiants de la base aux épreuves du jour (démo).
-- À exécuter après demo-emploi-du-temps.sql (qui vide les tables d'examen).
-- Crée une épreuve du jour par matière, puis inscrit chaque étudiant à l'épreuve de son niveau.
-- Les étudiants dont le niveau n'a pas de matière (ex. L3/M1/M2 sans matière) sont inscrits
-- à toutes les épreuves du jour (fallback démo) pour que le scan fonctionne quand même.

START TRANSACTION;
DELETE FROM copie_examen;
DELETE FROM inscriptions_examens;
DELETE FROM creneaux_examens;
DELETE FROM examens;

-- Une épreuve du jour par matière (liée aux matières réelles)
INSERT INTO examens (code_matiere, date_examen, session_examen)
SELECT code_matiere, CURRENT_DATE, 'Session normale' FROM matieres;

-- Inscrire chaque étudiant (L1/L2/L3...) à l'épreuve des matières de son niveau
INSERT INTO inscriptions_examens (examen_id, num_inscription)
SELECT e.id, et.num_inscription
FROM examens e
JOIN matieres m ON m.code_matiere = e.code_matiere
JOIN etudiants et ON RIGHT(et.num_inscription, 2) = m.niveau;

-- Fallback : tout étudiant sans aucune inscription aujourd'hui -> inscrit à toutes les épreuves du jour
INSERT INTO inscriptions_examens (examen_id, num_inscription)
SELECT e.id, et.num_inscription
FROM examens e
JOIN etudiants et
  ON NOT EXISTS (
    SELECT 1 FROM inscriptions_examens i2
    JOIN examens e2 ON e2.id = i2.examen_id AND e2.date_examen = CURRENT_DATE
    WHERE i2.num_inscription = et.num_inscription
  )
WHERE e.date_examen = CURRENT_DATE;

COMMIT;
