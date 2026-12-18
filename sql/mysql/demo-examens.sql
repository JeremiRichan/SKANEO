-- Données de démonstration ExamQR (à remplacer par le vrai planning des examens).
-- Les épreuves sont créées pour la date du jour (CURRENT_DATE) afin que le scan badge fonctionne maintenant.
-- Relancer ce script pour rouvrir les épreuves à la date du serveur MariaDB/MySQL.

START TRANSACTION;

-- Étudiants (fictifs)
INSERT INTO etudiants (num_inscription, nom, prenom, sexe, date_naissance) VALUES
('UA008021FS2026L1', 'Exemple', 'Aina', 'F', '2005-01-01'),
('UA001122FS2026L1', 'Rakoto', 'Miora', 'F', '2005-03-12'),
('UA003344FS2026L2', 'Randria', 'Toky', 'M', '2004-07-25')
ON DUPLICATE KEY UPDATE nom = VALUES(nom), prenom = VALUES(prenom);

-- Matières
INSERT INTO matieres (code_matiere, nom_matiere, niveau) VALUES
('DEMO-ALGO', 'Algorithmique', 'L1'),
('DEMO-WEB',  'Développement Web', 'L1'),
('DEMO-BDD',  'Bases de données', 'L2')
ON DUPLICATE KEY UPDATE nom_matiere = VALUES(nom_matiere), niveau = VALUES(niveau);

-- Épreuves du jour (planning de démonstration)
INSERT INTO examens (code_matiere, date_examen, session_examen)
SELECT 'DEMO-ALGO', CURRENT_DATE, 'Session normale'
WHERE NOT EXISTS (
  SELECT 1 FROM examens WHERE code_matiere='DEMO-ALGO' AND date_examen=CURRENT_DATE AND session_examen='Session normale'
);
INSERT INTO examens (code_matiere, date_examen, session_examen)
SELECT 'DEMO-WEB', CURRENT_DATE, 'Session normale'
WHERE NOT EXISTS (
  SELECT 1 FROM examens WHERE code_matiere='DEMO-WEB' AND date_examen=CURRENT_DATE AND session_examen='Session normale'
);
INSERT INTO examens (code_matiere, date_examen, session_examen)
SELECT 'DEMO-BDD', CURRENT_DATE, 'Session normale'
WHERE NOT EXISTS (
  SELECT 1 FROM examens WHERE code_matiere='DEMO-BDD' AND date_examen=CURRENT_DATE AND session_examen='Session normale'
);

-- Inscriptions aux épreuves (qui passe quelle épreuve aujourd'hui)
INSERT INTO inscriptions_examens (examen_id, num_inscription)
SELECT e.id, 'UA008021FS2026L1' FROM examens e
WHERE e.code_matiere='DEMO-ALGO' AND e.date_examen=CURRENT_DATE AND e.session_examen='Session normale'
ON DUPLICATE KEY UPDATE num_inscription = VALUES(num_inscription);

INSERT INTO inscriptions_examens (examen_id, num_inscription)
SELECT e.id, 'UA008021FS2026L1' FROM examens e
WHERE e.code_matiere='DEMO-WEB' AND e.date_examen=CURRENT_DATE AND e.session_examen='Session normale'
ON DUPLICATE KEY UPDATE num_inscription = VALUES(num_inscription);

INSERT INTO inscriptions_examens (examen_id, num_inscription)
SELECT e.id, 'UA001122FS2026L1' FROM examens e
WHERE e.code_matiere='DEMO-WEB' AND e.date_examen=CURRENT_DATE AND e.session_examen='Session normale'
ON DUPLICATE KEY UPDATE num_inscription = VALUES(num_inscription);

INSERT INTO inscriptions_examens (examen_id, num_inscription)
SELECT e.id, 'UA003344FS2026L2' FROM examens e
WHERE e.code_matiere='DEMO-BDD' AND e.date_examen=CURRENT_DATE AND e.session_examen='Session normale'
ON DUPLICATE KEY UPDATE num_inscription = VALUES(num_inscription);

COMMIT;
