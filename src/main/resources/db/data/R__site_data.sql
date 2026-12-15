-- =========================================================
--  Contenu du site — chargé dans TOUS les environnements (dev, Docker, serveur)
--  (spring.flyway.locations dans application.yml).
--  Ce qui doit apparaître sur le site va ici. Les comptes, commandes et autres
--  données pour tester vont dans db/testdata (profil "local" uniquement).
--  Script répétable : Flyway le rejoue quand son contenu change ;
--  ON CONFLICT DO NOTHING évite les doublons (pour modifier une ligne existante, ajouter un UPDATE).
-- =========================================================

-- Récompenses proposées par les commerces de Lille (shop_id = commerces du catalogue)
INSERT INTO reward (reward_id, city_id, shop_id, name, points_cost, is_active, vfp_only)
VALUES
    ('00000000-0000-0000-0000-000000000904',
     '00000000-0000-0000-0000-000000000102',
     '00000000-0000-0000-0000-000000000411',
     'Boisson offerte chez Meert', 100, true, false),
    ('00000000-0000-0000-0000-000000000905',
     '00000000-0000-0000-0000-000000000102',
     '00000000-0000-0000-0000-000000000412',
     'Réduction chez Notting Hill Coffee', 250, true, true)
ON CONFLICT DO NOTHING;

-- Jean Dupont (client_id 1601, voir users/db/data) : compte fidélité à Lille avec 60 points au départ.
-- ON CONFLICT DO NOTHING : le solde n'est fixé qu'à la création, ses points gagnés ou dépensés sont conservés.
INSERT INTO loyalty_account (account_id, client_id, city_id, points_balance, qr_code, is_vfp)
VALUES ('00000000-0000-0000-0000-000000001901',
        '00000000-0000-0000-0000-000000001601',
        '00000000-0000-0000-0000-000000000102',
        60,
        'LILLE-CLIENT-1601',
        false)
ON CONFLICT DO NOTHING;
