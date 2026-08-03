-- ======================================================
-- DONNEES DE TEST FASOSANG
-- CORRECTION: adapte au nouveau schema (les profils donneur et
-- centre_collecte referencent l'utilisateur via la colonne utilisateur_id,
-- l'ancien script inserait des profils sans lien avec les utilisateurs).
-- Mot de passe de tous les comptes de test : "password123"
-- ======================================================

-- 1. Utilisateurs
INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, telephone, role, actif, date_creation)
VALUES ('donneur.test@gmail.com', '$2a$10$VQ5LvgXp2nPRa7qBj4s2lukPvRq7pGKhTqLv5rYQ5pKJhLgWYbB6S', 'Test', 'Donneur', '70123456', 'DONNEUR', true, NOW());

INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, telephone, role, actif, date_creation)
VALUES ('donneur2.test@gmail.com', '$2a$10$VQ5LvgXp2nPRa7qBj4s2lukPvRq7pGKhTqLv5rYQ5pKJhLgWYbB6S', 'Test2', 'Donneur2', '70123457', 'DONNEUR', true, NOW());

INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, telephone, role, actif, date_creation)
VALUES ('centre.test@gmail.com', '$2a$10$VQ5LvgXp2nPRa7qBj4s2lukPvRq7pGKhTqLv5rYQ5pKJhLgWYbB6S', 'Test', 'Centre', '70123458', 'CENTRE', true, NOW());

INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, telephone, role, actif, date_creation)
VALUES ('admin.test@gmail.com', '$2a$10$VQ5LvgXp2nPRa7qBj4s2lukPvRq7pGKhTqLv5rYQ5pKJhLgWYbB6S', 'Test', 'Admin', '70123459', 'ADMIN', true, NOW());

-- 2. Profils donneurs (lies aux utilisateurs par utilisateur_id)
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, adresse, region, province, ville, commune)
SELECT id, 'O_PLUS', 70, '1990-01-01', TIMESTAMPDIFF(YEAR, '1990-01-01', CURDATE()), true, 'Secteur 15', 'Centre', 'Kadiogo', 'Ouagadougou', 'Ouagadougou'
FROM utilisateur WHERE email = 'donneur.test@gmail.com';

INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, adresse, region, province, ville, commune)
SELECT id, 'A_PLUS', 65, '1985-05-15', TIMESTAMPDIFF(YEAR, '1985-05-15', CURDATE()), true, 'Secteur 30', 'Centre', 'Kadiogo', 'Ouagadougou', 'Ouagadougou'
FROM utilisateur WHERE email = 'donneur2.test@gmail.com';

-- 3. Profil centre (lie a l'utilisateur centre)
INSERT INTO centre_collecte (utilisateur_id, nom, adresse, telephone, email_contact, region, province, ville, capacite_stockage, actif)
SELECT id, 'Centre de Test Ouagadougou', 'Avenue de la Revolution, Ouagadougou', '70123458', 'centre.test@gmail.com', 'Centre', 'Kadiogo', 'Ouagadougou', 100, true
FROM utilisateur WHERE email = 'centre.test@gmail.com';

-- 4. Campagne
INSERT INTO campagne (centre_id, titre, description, date_debut, date_fin, lieu, objectif, statut, date_creation)
SELECT c.id, 'Campagne de Test', 'Campagne de don de sang pour les tests', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), 'Ouagadougou', 50, 'PLANIFIEE', NOW()
FROM centre_collecte c WHERE c.nom = 'Centre de Test Ouagadougou';

-- 5. Besoin urgent
INSERT INTO besoin_urgent (centre_id, groupe_sanguin, quantite_necessaire, urgence, description, date_creation, date_expiration, actif)
SELECT c.id, 'O_PLUS', 5, 'CRITIQUE', 'Urgence de test pour les notifications', NOW(), DATE_ADD(NOW(), INTERVAL 2 DAY), true
FROM centre_collecte c WHERE c.nom = 'Centre de Test Ouagadougou';
