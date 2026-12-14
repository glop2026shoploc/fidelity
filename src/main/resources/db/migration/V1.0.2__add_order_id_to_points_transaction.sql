-- Commande du service commande à l'origine du mouvement de points : autre base, pas de FK.
-- Nullable : les mouvements créés avant ce champ (et les données de test) n'ont pas de commande.
ALTER TABLE points_transaction ADD COLUMN order_id uuid;

-- Une commande ne débite (ou ne crédite) les points qu'une seule fois, même si l'appel est rejoué
ALTER TABLE points_transaction
    ADD CONSTRAINT uq_points_transaction_order_type UNIQUE (order_id, transaction_type_id);
