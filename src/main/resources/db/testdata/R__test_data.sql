-- Données locales uniquement : activer le profil Spring "local".
-- Le client_id vient de users/R__test_data.sql ; 501 est son user_id, 601 son client_id.

INSERT INTO loyalty_account
    (account_id, client_id, city_id, points_balance, qr_code, wallet_balance, is_vfp)
VALUES
    ('00000000-0000-0000-0000-000000000901',
     '00000000-0000-0000-0000-000000000601',
     '00000000-0000-0000-0000-000000000102',
     150,
     'LOCAL-LILLE-CLIENT-601',
     0,
     false)
ON CONFLICT DO NOTHING;

INSERT INTO points_transaction
    (points_transaction_id, account_id, transaction_type_id, points, shop_id, date_transaction)
SELECT '00000000-0000-0000-0000-000000000902',
       '00000000-0000-0000-0000-000000000901',
       transaction_type_id,
       200,
       '00000000-0000-0000-0000-000000000411',
       '2026-01-10T12:00:00Z'
FROM transaction_type
WHERE name = 'EARN'
ON CONFLICT DO NOTHING;

INSERT INTO points_transaction
    (points_transaction_id, account_id, transaction_type_id, points, shop_id, date_transaction)
SELECT '00000000-0000-0000-0000-000000000903',
       '00000000-0000-0000-0000-000000000901',
       transaction_type_id,
       -50,
       '00000000-0000-0000-0000-000000000412',
       '2026-01-12T12:00:00Z'
FROM transaction_type
WHERE name = 'REDEEM'
ON CONFLICT DO NOTHING;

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
