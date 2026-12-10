-- Données fictives pour essayer docs/badge-exemple.svg dans une base de démonstration.
-- Relancer ce script pour ouvrir l’épreuve à la date du serveur MySQL.
START TRANSACTION;

INSERT INTO etudiants (num_inscription, nom, prenom, sexe, date_naissance)
SELECT 'UA008021FS2026L1', 'Exemple', 'Aina', 'F', '2005-01-01'
WHERE NOT EXISTS (SELECT 1 FROM etudiants WHERE num_inscription = 'UA008021FS2026L1');

INSERT INTO matieres (code_matiere, nom_matiere, niveau)
SELECT 'DEMO-ALGO', 'Algorithmique', 'L1'
WHERE NOT EXISTS (SELECT 1 FROM matieres WHERE code_matiere = 'DEMO-ALGO');

INSERT INTO examens (code_matiere, date_examen, session_examen)
SELECT 'DEMO-ALGO', CURRENT_DATE, 'Démonstration'
WHERE NOT EXISTS (
    SELECT 1 FROM examens WHERE code_matiere = 'DEMO-ALGO'
      AND date_examen = CURRENT_DATE AND session_examen = 'Démonstration'
);

INSERT INTO inscriptions_examens (examen_id, num_inscription)
SELECT e.id, 'UA008021FS2026L1' FROM examens e
WHERE e.code_matiere = 'DEMO-ALGO' AND e.date_examen = CURRENT_DATE AND e.session_examen = 'Démonstration'
  AND NOT EXISTS (
      SELECT 1 FROM inscriptions_examens i WHERE i.examen_id = e.id AND i.num_inscription = 'UA008021FS2026L1'
  );

COMMIT;
