INSERT INTO agences (nom, ville, adresse, telephone) VALUES
('Agence Tunis Centre', 'Tunis',  'Avenue Habib Bourguiba', '71 000 111'),
('Agence Sfax',         'Sfax',   'Route de Tunis, km 2',   '74 000 222'),
('Agence Sousse',       'Sousse', 'Boulevard de la Corniche','73 000 333'),
('Agence Bizerte',      'Bizerte','Rue de la Republique',    '72 000 444');

INSERT INTO categories (nom, description) VALUES
('Economique', 'Petites voitures peu gourmandes pour la ville'),
('SUV',        'Vehicules spacieux pour la famille et la route'),
('Luxe',       'Berlines haut de gamme'),
('Utilitaire', 'Vehicules pour le transport de marchandises');

INSERT INTO voitures (immatriculation, marque, modele, annee, prix_par_jour, disponible, agence_id, categorie_id) VALUES
('123 TU 1001', 'Peugeot',    '208',      2021,  80.0, TRUE,  1, 1),
('124 TU 1002', 'Renault',    'Clio',     2022,  75.0, TRUE,  1, 1),
('125 TU 2003', 'Kia',        'Picanto',  2023,  70.0, FALSE, 2, 1),
('126 TU 2004', 'Hyundai',    'Tucson',   2022, 150.0, TRUE,  2, 2),
('127 TU 3005', 'Dacia',      'Duster',   2021, 120.0, FALSE, 3, 2),
('128 TU 3006', 'Toyota',     'Rav4',     2023, 170.0, TRUE,  3, 2),
('129 TU 1007', 'Mercedes',   'Classe C', 2022, 300.0, TRUE,  1, 3),
('130 TU 2008', 'BMW',        'Serie 3',  2023, 320.0, TRUE,  2, 3),
('131 TU 3009', 'Volkswagen', 'Golf',     2020,  90.0, TRUE,  3, 1),
('132 TU 1010', 'Fiat',       'Tipo',     2021,  78.0, TRUE,  1, 1);

INSERT INTO clients (nom, prenom, email, telephone, numero_permis) VALUES
('Ben Salah', 'Amira',  'amira.bensalah@gmail.com',  '20 111 111', 'P-100001'),
('Trabelsi',  'Youssef','youssef.trabelsi@gmail.com','20 222 222', 'P-100002'),
('Gharbi',    'Sarra',  'sarra.gharbi@gmail.com',    '20 333 333', 'P-100003'),
('Mejri',     'Karim',  'karim.mejri@gmail.com',     '20 444 444', 'P-100004'),
('Jlassi',    'Nour',   'nour.jlassi@gmail.com',     '20 555 555', 'P-100005');

INSERT INTO locations (date_debut, date_fin, prix_total, statut, client_id, voiture_id) VALUES
('2026-12-05', '2026-12-12',  490.0, 'EN_COURS', 1, 3),
('2026-12-07', '2026-12-14',  840.0, 'EN_COURS', 2, 5),
('2026-11-10', '2026-11-15',  400.0, 'TERMINEE', 1, 1),
('2026-11-20', '2026-11-23',  450.0, 'TERMINEE', 3, 4),
('2026-12-01', '2026-12-03',  600.0, 'ANNULEE',  4, 7);

INSERT INTO paiements (montant, date_paiement, mode_paiement, location_id) VALUES
(200.0, '2026-12-05', 'CARTE',    1),
(400.0, '2026-12-07', 'ESPECES',  2),
(400.0, '2026-11-10', 'CARTE',    3),
(450.0, '2026-11-20', 'VIREMENT', 4);
