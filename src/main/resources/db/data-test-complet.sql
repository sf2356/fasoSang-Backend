-- ============================================================
-- FASOSANG — JEU DE DONNEES DE TEST COMPLET
-- ============================================================
-- Prerequis :
--   1. Demarrer l'application une premiere fois (ddl-auto=update
--      cree les tables), puis l'arreter ou laisser tourner.
--   2. Executer :  mysql -u root -p db_fasosang < data-test-complet.sql
--
-- MOT DE PASSE DE TOUS LES COMPTES :  password123
-- (hash bcrypt verifie : $2b$12$5krkHECQMEwfSBejR4J5kO...)
--
-- Contenu :
--   1 admin, 3 centres, 12 donneurs (8 groupes sanguins,
--   4 localites, cas eligibles / non eligibles),
--   6 campagnes (tous statuts), 5 besoins urgents,
--   ~20 dons repartis sur 8 mois, notifications.
-- ============================================================

-- ---------- (Optionnel) Nettoyage ----------
-- Decommentez pour repartir d'une base vide :
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE notification;
-- TRUNCATE TABLE don;
-- TRUNCATE TABLE besoin_urgent;
-- TRUNCATE TABLE campagne;
-- TRUNCATE TABLE donneur;
-- TRUNCATE TABLE centre_collecte;
-- TRUNCATE TABLE utilisateur;
-- SET FOREIGN_KEY_CHECKS = 1;

SET @pwd := '$2b$12$5krkHECQMEwfSBejR4J5kOEAOoxR/zQIYU8XB.BcV.9/MboibDnWS';

-- ============================================================
-- 1. UTILISATEURS
-- ============================================================

-- Admin
INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, telephone, role, actif, date_creation) VALUES
('admin@fasosang.bf',  @pwd, 'KABORE',    'Issouf',    '70000001', 'ADMIN',   true, NOW());

-- Comptes centres
INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, telephone, role, actif, date_creation) VALUES
('cnts.ouaga@fasosang.bf', @pwd, 'CNTS',  'Ouagadougou', '70000010', 'CENTRE', true, NOW()),
('crts.bobo@fasosang.bf',  @pwd, 'CRTS',  'Bobo',        '70000011', 'CENTRE', true, NOW()),
('cdt.koudougou@fasosang.bf', @pwd, 'CDT', 'Koudougou',  '70000012', 'CENTRE', true, NOW());

-- Comptes donneurs (12)
INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, telephone, role, actif, date_creation) VALUES
('awa.ouedraogo@gmail.com',    @pwd, 'OUEDRAOGO', 'Awa',       '70100001', 'DONNEUR', true, NOW()),
('issa.sawadogo@gmail.com',    @pwd, 'SAWADOGO',  'Issa',      '70100002', 'DONNEUR', true, NOW()),
('fatou.kabore@gmail.com',     @pwd, 'KABORE',    'Fatoumata', '70100003', 'DONNEUR', true, NOW()),
('adama.zongo@gmail.com',      @pwd, 'ZONGO',     'Adama',     '70100004', 'DONNEUR', true, NOW()),
('mariam.traore@gmail.com',    @pwd, 'TRAORE',    'Mariam',    '70100005', 'DONNEUR', true, NOW()),
('boureima.sanou@gmail.com',   @pwd, 'SANOU',     'Boureima',  '70100006', 'DONNEUR', true, NOW()),
('salif.dabo@gmail.com',       @pwd, 'DABO',      'Salif',     '70100007', 'DONNEUR', true, NOW()),
('aicha.compaore@gmail.com',   @pwd, 'COMPAORE',  'Aïcha',     '70100008', 'DONNEUR', true, NOW()),
('karim.nikiema@gmail.com',    @pwd, 'NIKIEMA',   'Karim',     '70100009', 'DONNEUR', true, NOW()),
('rasmata.ilboudo@gmail.com',  @pwd, 'ILBOUDO',   'Rasmata',   '70100010', 'DONNEUR', true, NOW()),
('daouda.kone@gmail.com',      @pwd, 'KONE',      'Daouda',    '70100011', 'DONNEUR', true, NOW()),
('georgette.bado@gmail.com',   @pwd, 'BADO',      'Georgette', '70100012', 'DONNEUR', true, NOW());

-- ============================================================
-- 2. CENTRES DE COLLECTE (lies aux comptes CENTRE)
-- ============================================================
INSERT INTO centre_collecte (utilisateur_id, nom, adresse, telephone, email_contact, latitude, longitude, region, province, ville, capacite_stockage, actif)
SELECT id, 'CNTS Ouagadougou', 'Avenue Kumda-Yoore, Ouagadougou', '25300000', 'cnts.ouaga@fasosang.bf', 12.37130000, -1.51970000, 'Centre', 'Kadiogo', 'Ouagadougou', 500, true
FROM utilisateur WHERE email = 'cnts.ouaga@fasosang.bf';

INSERT INTO centre_collecte (utilisateur_id, nom, adresse, telephone, email_contact, latitude, longitude, region, province, ville, capacite_stockage, actif)
SELECT id, 'CRTS Bobo-Dioulasso', 'Secteur 21, Bobo-Dioulasso', '20970000', 'crts.bobo@fasosang.bf', 11.17710000, -4.29790000, 'Hauts-Bassins', 'Houet', 'Bobo-Dioulasso', 300, true
FROM utilisateur WHERE email = 'crts.bobo@fasosang.bf';

INSERT INTO centre_collecte (utilisateur_id, nom, adresse, telephone, email_contact, latitude, longitude, region, province, ville, capacite_stockage, actif)
SELECT id, 'Centre de Koudougou', 'Route de Reo, Koudougou', '25440000', 'cdt.koudougou@fasosang.bf', 12.25260000, -2.36270000, 'Centre-Ouest', 'Boulkiemde', 'Koudougou', 120, true
FROM utilisateur WHERE email = 'cdt.koudougou@fasosang.bf';

-- ============================================================
-- 3. PROFILS DONNEURS
--    (age calcule, cas eligibles / non eligibles varies)
-- ============================================================

-- Awa : O-  (donneuse universelle), Ouagadougou, jamais donne  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'O_MOINS', 62, '1996-04-12', TIMESTAMPDIFF(YEAR, '1996-04-12', CURDATE()), true, NULL, NULL, 12.3714, -1.5197, 'Secteur 15, Ouaga 2000', 'Centre', 'Kadiogo', 'Ouagadougou', 'Ouagadougou'
FROM utilisateur WHERE email = 'awa.ouedraogo@gmail.com';

-- Issa : O+, Ouagadougou, dernier don il y a 5 mois  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'O_PLUS', 78, '1990-11-03', TIMESTAMPDIFF(YEAR, '1990-11-03', CURDATE()), true, DATE_SUB(CURDATE(), INTERVAL 5 MONTH), DATE_SUB(CURDATE(), INTERVAL 2 MONTH), 12.3650, -1.5330, 'Secteur 30, Pissy', 'Centre', 'Kadiogo', 'Ouagadougou', 'Ouagadougou'
FROM utilisateur WHERE email = 'issa.sawadogo@gmail.com';

-- Fatoumata : A+, Ouagadougou, dernier don il y a 1 MOIS  => NON ELIGIBLE (delai 3 mois)
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'A_PLUS', 58, '1998-07-21', TIMESTAMPDIFF(YEAR, '1998-07-21', CURDATE()), false, DATE_SUB(CURDATE(), INTERVAL 1 MONTH), DATE_ADD(CURDATE(), INTERVAL 2 MONTH), 12.3800, -1.4900, 'Secteur 10, Dassasgho', 'Centre', 'Kadiogo', 'Ouagadougou', 'Ouagadougou'
FROM utilisateur WHERE email = 'fatou.kabore@gmail.com';

-- Adama : A-, Bobo-Dioulasso, jamais donne  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'A_MOINS', 70, '1993-02-14', TIMESTAMPDIFF(YEAR, '1993-02-14', CURDATE()), true, NULL, NULL, 11.1771, -4.2979, 'Secteur 21', 'Hauts-Bassins', 'Houet', 'Bobo-Dioulasso', 'Bobo-Dioulasso'
FROM utilisateur WHERE email = 'adama.zongo@gmail.com';

-- Mariam : B+, Bobo-Dioulasso, dernier don il y a 4 mois  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'B_PLUS', 64, '1988-09-30', TIMESTAMPDIFF(YEAR, '1988-09-30', CURDATE()), true, DATE_SUB(CURDATE(), INTERVAL 4 MONTH), DATE_SUB(CURDATE(), INTERVAL 1 MONTH), 11.1800, -4.3000, 'Secteur 4, Accart-Ville', 'Hauts-Bassins', 'Houet', 'Bobo-Dioulasso', 'Bobo-Dioulasso'
FROM utilisateur WHERE email = 'mariam.traore@gmail.com';

-- Boureima : B-, Bobo-Dioulasso, s'est declare INDISPONIBLE  => NON ELIGIBLE (disponibilite)
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'B_MOINS', 82, '1985-05-05', TIMESTAMPDIFF(YEAR, '1985-05-05', CURDATE()), false, DATE_SUB(CURDATE(), INTERVAL 7 MONTH), DATE_SUB(CURDATE(), INTERVAL 4 MONTH), 11.1600, -4.2800, 'Secteur 9', 'Hauts-Bassins', 'Houet', 'Bobo-Dioulasso', 'Bobo-Dioulasso'
FROM utilisateur WHERE email = 'boureima.sanou@gmail.com';

-- Salif : AB+, Koudougou, jamais donne  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'AB_PLUS', 75, '2000-01-18', TIMESTAMPDIFF(YEAR, '2000-01-18', CURDATE()), true, NULL, NULL, 12.2526, -2.3627, 'Secteur 1', 'Centre-Ouest', 'Boulkiemde', 'Koudougou', 'Koudougou'
FROM utilisateur WHERE email = 'salif.dabo@gmail.com';

-- Aicha : AB-, Koudougou, dernier don il y a 6 mois  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'AB_MOINS', 55, '1995-12-25', TIMESTAMPDIFF(YEAR, '1995-12-25', CURDATE()), true, DATE_SUB(CURDATE(), INTERVAL 6 MONTH), DATE_SUB(CURDATE(), INTERVAL 3 MONTH), 12.2500, -2.3600, 'Secteur 6', 'Centre-Ouest', 'Boulkiemde', 'Koudougou', 'Koudougou'
FROM utilisateur WHERE email = 'aicha.compaore@gmail.com';

-- Karim : O+, Ouahigouya (Nord), dernier don il y a 2 SEMAINES => NON ELIGIBLE (delai)
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'O_PLUS', 68, '1992-08-08', TIMESTAMPDIFF(YEAR, '1992-08-08', CURDATE()), false, DATE_SUB(CURDATE(), INTERVAL 14 DAY), DATE_ADD(CURDATE(), INTERVAL 76 DAY), 13.5828, -2.4216, 'Secteur 2', 'Nord', 'Yatenga', 'Ouahigouya', 'Ouahigouya'
FROM utilisateur WHERE email = 'karim.nikiema@gmail.com';

-- Rasmata : A+, Ouahigouya, jamais donne  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'A_PLUS', 60, '1997-03-09', TIMESTAMPDIFF(YEAR, '1997-03-09', CURDATE()), true, NULL, NULL, 13.5800, -2.4200, 'Secteur 5', 'Nord', 'Yatenga', 'Ouahigouya', 'Ouahigouya'
FROM utilisateur WHERE email = 'rasmata.ilboudo@gmail.com';

-- Daouda : O-, Ouagadougou, 67 ANS  => NON ELIGIBLE (age > 65)
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'O_MOINS', 71, DATE_SUB(CURDATE(), INTERVAL 67 YEAR), 67, true, NULL, NULL, 12.3600, -1.5100, 'Secteur 22, Gounghin', 'Centre', 'Kadiogo', 'Ouagadougou', 'Ouagadougou'
FROM utilisateur WHERE email = 'daouda.kone@gmail.com';

-- Georgette : B+, Ouagadougou, dernier don il y a 8 mois  => ELIGIBLE
INSERT INTO donneur (utilisateur_id, groupe_sanguin, poids, date_naissance, age, disponible, dernier_don, prochain_don, latitude, longitude, adresse, region, province, ville, commune)
SELECT id, 'B_PLUS', 66, '1991-06-06', TIMESTAMPDIFF(YEAR, '1991-06-06', CURDATE()), true, DATE_SUB(CURDATE(), INTERVAL 8 MONTH), DATE_SUB(CURDATE(), INTERVAL 5 MONTH), 12.3900, -1.5000, 'Secteur 28, Karpala', 'Centre', 'Kadiogo', 'Ouagadougou', 'Ouagadougou'
FROM utilisateur WHERE email = 'georgette.bado@gmail.com';

-- ============================================================
-- 4. CAMPAGNES (tous les statuts)
-- ============================================================

-- Planifiee (future) - CNTS Ouaga
INSERT INTO campagne (centre_id, titre, description, date_debut, date_fin, lieu, objectif, statut, date_creation)
SELECT c.id, 'Grande collecte Universite Joseph Ki-Zerbo', 'Collecte annuelle sur le campus, ouverte aux etudiants et au personnel.', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 12 DAY), 'Campus UJKZ, Ouagadougou', 200, 'PLANIFIEE', NOW()
FROM centre_collecte c WHERE c.nom = 'CNTS Ouagadougou';

-- Planifiee (future) - Koudougou
INSERT INTO campagne (centre_id, titre, description, date_debut, date_fin, lieu, objectif, statut, date_creation)
SELECT c.id, 'Collecte marche central de Koudougou', 'Stand mobile devant le marche central.', DATE_ADD(NOW(), INTERVAL 20 DAY), DATE_ADD(NOW(), INTERVAL 21 DAY), 'Marche central, Koudougou', 80, 'PLANIFIEE', NOW()
FROM centre_collecte c WHERE c.nom = 'Centre de Koudougou';

-- En cours - CNTS Ouaga
INSERT INTO campagne (centre_id, titre, description, date_debut, date_fin, lieu, objectif, statut, date_creation)
SELECT c.id, 'Semaine du donneur volontaire', 'Campagne nationale en cours, tous groupes bienvenus.', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY), 'CNTS Ouagadougou', 150, 'EN_COURS', DATE_SUB(NOW(), INTERVAL 10 DAY)
FROM centre_collecte c WHERE c.nom = 'CNTS Ouagadougou';

-- En cours - Bobo
INSERT INTO campagne (centre_id, titre, description, date_debut, date_fin, lieu, objectif, statut, date_creation)
SELECT c.id, 'Bobo donne son sang', 'Caravane de collecte dans les secteurs de Bobo-Dioulasso.', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 'Place Tiefo Amoro, Bobo-Dioulasso', 100, 'EN_COURS', DATE_SUB(NOW(), INTERVAL 8 DAY)
FROM centre_collecte c WHERE c.nom = 'CRTS Bobo-Dioulasso';

-- Terminee - CNTS Ouaga (il y a 2 mois)
INSERT INTO campagne (centre_id, titre, description, date_debut, date_fin, lieu, objectif, statut, date_creation)
SELECT c.id, 'Collecte lycee Philippe Zinda Kabore', 'Campagne terminee avec succes.', DATE_SUB(NOW(), INTERVAL 65 DAY), DATE_SUB(NOW(), INTERVAL 63 DAY), 'Lycee Zinda, Ouagadougou', 60, 'TERMINEE', DATE_SUB(NOW(), INTERVAL 80 DAY)
FROM centre_collecte c WHERE c.nom = 'CNTS Ouagadougou';

-- Annulee - Bobo
INSERT INTO campagne (centre_id, titre, description, date_debut, date_fin, lieu, objectif, statut, date_creation)
SELECT c.id, 'Collecte fete du travail', 'Annulee pour cause d''intemperies.', DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(NOW(), INTERVAL 39 DAY), 'Bobo-Dioulasso', 50, 'ANNULEE', DATE_SUB(NOW(), INTERVAL 50 DAY)
FROM centre_collecte c WHERE c.nom = 'CRTS Bobo-Dioulasso';

-- ============================================================
-- 5. BESOINS URGENTS
-- ============================================================

-- CRITIQUE O- (CNTS Ouaga), expire dans 2 jours
INSERT INTO besoin_urgent (centre_id, groupe_sanguin, quantite_necessaire, urgence, description, date_creation, date_expiration, actif)
SELECT c.id, 'O_MOINS', 8, 'CRITIQUE', 'Urgence chirurgicale : accident de la route, 3 blesses graves au CHU Yalgado.', NOW(), DATE_ADD(NOW(), INTERVAL 2 DAY), true
FROM centre_collecte c WHERE c.nom = 'CNTS Ouagadougou';

-- ELEVE A+ (CNTS Ouaga), expire dans 5 jours
INSERT INTO besoin_urgent (centre_id, groupe_sanguin, quantite_necessaire, urgence, description, date_creation, date_expiration, actif)
SELECT c.id, 'A_PLUS', 5, 'ELEVE', 'Stock A+ en dessous du seuil de securite.', NOW(), DATE_ADD(NOW(), INTERVAL 5 DAY), true
FROM centre_collecte c WHERE c.nom = 'CNTS Ouagadougou';

-- NORMAL B+ (Bobo), expire dans 10 jours
INSERT INTO besoin_urgent (centre_id, groupe_sanguin, quantite_necessaire, urgence, description, date_creation, date_expiration, actif)
SELECT c.id, 'B_PLUS', 3, 'NORMAL', 'Reconstitution du stock B+ avant la periode des fetes.', NOW(), DATE_ADD(NOW(), INTERVAL 10 DAY), true
FROM centre_collecte c WHERE c.nom = 'CRTS Bobo-Dioulasso';

-- CRITIQUE AB- (Koudougou), expire demain
INSERT INTO besoin_urgent (centre_id, groupe_sanguin, quantite_necessaire, urgence, description, date_creation, date_expiration, actif)
SELECT c.id, 'AB_MOINS', 2, 'CRITIQUE', 'Patiente en hemorragie post-partum, groupe rare.', NOW(), DATE_ADD(NOW(), INTERVAL 1 DAY), true
FROM centre_collecte c WHERE c.nom = 'Centre de Koudougou';

-- EXPIRE + INACTIF (pour tester la tache planifiee / les filtres)
INSERT INTO besoin_urgent (centre_id, groupe_sanguin, quantite_necessaire, urgence, description, date_creation, date_expiration, actif)
SELECT c.id, 'O_PLUS', 4, 'ELEVE', 'Ancien besoin, deja expire.', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), false
FROM centre_collecte c WHERE c.nom = 'CNTS Ouagadougou';

-- ============================================================
-- 6. DONS (~20, repartis sur 8 mois -> evolution mensuelle)
--    Astuce : jointure donneur <- utilisateur par email,
--    centre par nom, campagne par titre.
-- ============================================================

-- Issa (O+) : 3 dons realises (8, 6 et 5 mois)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, pouls, temperature, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 8 MONTH), 450, 122, 80, 72, 36.8, 14.5, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 8 MONTH), DATE_SUB(NOW(), INTERVAL 8 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'issa.sawadogo@gmail.com' AND c.nom = 'CNTS Ouagadougou';

INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, pouls, temperature, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 6 MONTH), 450, 118, 78, 70, 36.6, 14.2, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 6 MONTH), DATE_SUB(NOW(), INTERVAL 6 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'issa.sawadogo@gmail.com' AND c.nom = 'CNTS Ouagadougou';

INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, pouls, temperature, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 5 MONTH), 470, 120, 79, 68, 36.7, 14.8, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 5 MONTH), DATE_SUB(NOW(), INTERVAL 5 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'issa.sawadogo@gmail.com' AND c.nom = 'CNTS Ouagadougou';

-- Fatoumata (A+) : 2 dons dont 1 recent (1 mois, la rend non eligible)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, pouls, temperature, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 5 MONTH), 430, 115, 75, 74, 36.9, 13.6, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 5 MONTH), DATE_SUB(NOW(), INTERVAL 5 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'fatou.kabore@gmail.com' AND c.nom = 'CNTS Ouagadougou';

INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, pouls, temperature, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, cam.id, DATE_SUB(NOW(), INTERVAL 1 MONTH), 450, 119, 76, 71, 36.5, 13.9, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 1 MONTH), DATE_SUB(NOW(), INTERVAL 1 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
LEFT JOIN campagne cam ON cam.titre = 'Collecte lycee Philippe Zinda Kabore'
WHERE u.email = 'fatou.kabore@gmail.com' AND c.nom = 'CNTS Ouagadougou';

-- Mariam (B+) : 2 dons a Bobo (7 et 4 mois)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, pouls, temperature, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 7 MONTH), 450, 124, 82, 69, 36.4, 13.2, 'REALISE', 'crts.bobo@fasosang.bf', DATE_SUB(NOW(), INTERVAL 7 MONTH), DATE_SUB(NOW(), INTERVAL 7 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'mariam.traore@gmail.com' AND c.nom = 'CRTS Bobo-Dioulasso';

INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, pouls, temperature, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 4 MONTH), 440, 121, 80, 73, 36.6, 13.5, 'REALISE', 'crts.bobo@fasosang.bf', DATE_SUB(NOW(), INTERVAL 4 MONTH), DATE_SUB(NOW(), INTERVAL 4 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'mariam.traore@gmail.com' AND c.nom = 'CRTS Bobo-Dioulasso';

-- Boureima (B-) : 1 don (7 mois)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 7 MONTH), 450, 'REALISE', 'crts.bobo@fasosang.bf', DATE_SUB(NOW(), INTERVAL 7 MONTH), DATE_SUB(NOW(), INTERVAL 7 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'boureima.sanou@gmail.com' AND c.nom = 'CRTS Bobo-Dioulasso';

-- Aicha (AB-) : 1 don a Koudougou (6 mois)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, taux_hemoglobine, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 6 MONTH), 420, 12.9, 'REALISE', 'cdt.koudougou@fasosang.bf', DATE_SUB(NOW(), INTERVAL 6 MONTH), DATE_SUB(NOW(), INTERVAL 6 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'aicha.compaore@gmail.com' AND c.nom = 'Centre de Koudougou';

-- Karim (O+) : 2 dons dont 1 tres recent (14 jours)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 5 MONTH), 450, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 5 MONTH), DATE_SUB(NOW(), INTERVAL 5 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'karim.nikiema@gmail.com' AND c.nom = 'CNTS Ouagadougou';

INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, cam.id, DATE_SUB(NOW(), INTERVAL 14 DAY), 450, 117, 77, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 14 DAY)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
LEFT JOIN campagne cam ON cam.titre = 'Semaine du donneur volontaire'
WHERE u.email = 'karim.nikiema@gmail.com' AND c.nom = 'CNTS Ouagadougou';

-- Georgette (B+) : 1 don (8 mois)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 8 MONTH), 460, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 8 MONTH), DATE_SUB(NOW(), INTERVAL 8 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'georgette.bado@gmail.com' AND c.nom = 'CNTS Ouagadougou';

-- Dons avec statuts varies (pour tester les filtres par statut)
-- Don EN_ATTENTE (Awa, campagne en cours)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, statut, date_creation)
SELECT d.id, c.id, cam.id, NOW(), 450, 'EN_ATTENTE', NOW()
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
LEFT JOIN campagne cam ON cam.titre = 'Semaine du donneur volontaire'
WHERE u.email = 'awa.ouedraogo@gmail.com' AND c.nom = 'CNTS Ouagadougou';

-- Don ANNULE (Adama, tension trop elevee)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, pression_systolique, pression_diastolique, observations, statut, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 2 MONTH), 0, 165, 100, 'Don annule : hypertension detectee lors du controle.', 'ANNULE', DATE_SUB(NOW(), INTERVAL 2 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'adama.zongo@gmail.com' AND c.nom = 'CRTS Bobo-Dioulasso';

-- Don REPORTE (Salif, a jeun non respecte)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, observations, statut, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 1 MONTH), 0, 'Reporte : le donneur n''avait pas mange depuis la veille.', 'REPORTE', DATE_SUB(NOW(), INTERVAL 1 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'salif.dabo@gmail.com' AND c.nom = 'Centre de Koudougou';

-- Quelques dons supplementaires pour etoffer l'evolution mensuelle (mois 2 et 3)
INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 3 MONTH), 450, 'REALISE', 'cnts.ouaga@fasosang.bf', DATE_SUB(NOW(), INTERVAL 3 MONTH), DATE_SUB(NOW(), INTERVAL 3 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'georgette.bado@gmail.com' AND c.nom = 'CNTS Ouagadougou';

INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 2 MONTH), 440, 'REALISE', 'crts.bobo@fasosang.bf', DATE_SUB(NOW(), INTERVAL 2 MONTH), DATE_SUB(NOW(), INTERVAL 2 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'adama.zongo@gmail.com' AND c.nom = 'CRTS Bobo-Dioulasso';

INSERT INTO don (donneur_id, centre_id, campagne_id, date_don, volume_ml, statut, valide_par, date_validation, date_creation)
SELECT d.id, c.id, NULL, DATE_SUB(NOW(), INTERVAL 2 MONTH), 450, 'REALISE', 'cdt.koudougou@fasosang.bf', DATE_SUB(NOW(), INTERVAL 2 MONTH), DATE_SUB(NOW(), INTERVAL 2 MONTH)
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id, centre_collecte c
WHERE u.email = 'salif.dabo@gmail.com' AND c.nom = 'Centre de Koudougou';

-- ============================================================
-- 7. NOTIFICATIONS (pour awa.ouedraogo et issa.sawadogo)
-- ============================================================

-- Awa (O-) : notification URGENT non lue (liee au besoin critique O-)
INSERT INTO notification (donneur_id, besoin_urgent_id, campagne_id, sujet, message, type, date_envoi, lu)
SELECT d.id, b.id, NULL,
       '🚨 URGENT: Besoin de sang O-',
       'Bonjour Awa OUEDRAOGO,\n\nUn besoin urgent de sang de groupe O- a ete signale par le centre CNTS Ouagadougou.\n\nQuantite necessaire: 8 unites\nNiveau d''urgence: critique\n\nSi vous etes disponible, veuillez vous rendre au centre le plus proche.\n\nMerci pour votre generosite !\nL''equipe FasoSang',
       'URGENT', NOW(), false
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id
JOIN besoin_urgent b ON b.groupe_sanguin = 'O_MOINS' AND b.actif = true
WHERE u.email = 'awa.ouedraogo@gmail.com'
LIMIT 1;

-- Awa : rappel de campagne non lu
INSERT INTO notification (donneur_id, besoin_urgent_id, campagne_id, sujet, message, type, date_envoi, lu)
SELECT d.id, NULL, c.id,
       '📅 Rappel: Campagne "Grande collecte Universite Joseph Ki-Zerbo"',
       'Bonjour Awa OUEDRAOGO,\n\nNous vous rappelons la campagne de don de sang "Grande collecte Universite Joseph Ki-Zerbo".\n\nLieu: Campus UJKZ, Ouagadougou\n\nVotre participation est precieuse pour sauver des vies.\n\nL''equipe FasoSang',
       'RAPPEL', DATE_SUB(NOW(), INTERVAL 1 DAY), false
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id
JOIN campagne c ON c.titre = 'Grande collecte Universite Joseph Ki-Zerbo'
WHERE u.email = 'awa.ouedraogo@gmail.com';

-- Awa : information deja lue
INSERT INTO notification (donneur_id, sujet, message, type, date_envoi, lu)
SELECT d.id,
       'ℹ️ Bienvenue sur FasoSang',
       'Bonjour Awa,\n\nVotre compte donneur a bien ete cree. Merci de rejoindre la communaute des donneurs de sang du Burkina Faso !\n\nL''equipe FasoSang',
       'INFO', DATE_SUB(NOW(), INTERVAL 5 DAY), true
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id
WHERE u.email = 'awa.ouedraogo@gmail.com';

-- Issa : rappel lu
INSERT INTO notification (donneur_id, campagne_id, sujet, message, type, date_envoi, lu)
SELECT d.id, c.id,
       '📅 Rappel: Campagne "Semaine du donneur volontaire"',
       'Bonjour Issa SAWADOGO,\n\nLa campagne "Semaine du donneur volontaire" est en cours au CNTS Ouagadougou. Vous etes eligible au don !\n\nL''equipe FasoSang',
       'RAPPEL', DATE_SUB(NOW(), INTERVAL 2 DAY), true
FROM donneur d JOIN utilisateur u ON u.id = d.utilisateur_id
JOIN campagne c ON c.titre = 'Semaine du donneur volontaire'
WHERE u.email = 'issa.sawadogo@gmail.com';

-- ============================================================
-- VERIFICATION RAPIDE
-- ============================================================
SELECT 'utilisateurs' AS tbl, COUNT(*) AS total FROM utilisateur
UNION ALL SELECT 'centres', COUNT(*) FROM centre_collecte
UNION ALL SELECT 'donneurs', COUNT(*) FROM donneur
UNION ALL SELECT 'campagnes', COUNT(*) FROM campagne
UNION ALL SELECT 'besoins_urgents', COUNT(*) FROM besoin_urgent
UNION ALL SELECT 'dons', COUNT(*) FROM don
UNION ALL SELECT 'notifications', COUNT(*) FROM notification;
