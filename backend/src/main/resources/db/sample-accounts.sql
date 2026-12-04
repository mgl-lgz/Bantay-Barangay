INSERT INTO accounts (account_id, full_name, role) VALUES
    (1, 'Noah Serrano', 'OFFICIAL_ADMIN'),
    (2, 'Andrei Barican', 'RESIDENT'),
    (3, 'Glenn Guinoban', 'RESIDENT'),
    (4, 'Liam Buendia', 'BESU'),
    (5, 'Endrea Castillo', 'SK')
ON CONFLICT (account_id) DO NOTHING;
