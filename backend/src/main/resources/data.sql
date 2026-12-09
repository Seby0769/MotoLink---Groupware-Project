INSERT INTO spots (id, name, description, city, latitude, longitude, created_at)
VALUES
(1, 'Lacul Roșu', 'Lac de munte, oprire clasică pe traseul spre Cheile Bicazului', 'Gheorgheni', 46.783, 25.783, now()),
(2, 'Cheile Bicazului', 'Defileu spectaculos pe DN12C, drum îngust și șerpuit', 'Bicaz', 46.8167, 25.8167, now()),
(3, 'Cheile Turzii', 'Rezervație naturală cu peretți de calcar, zonă de oprire pentru moto', 'Turda', 46.5594, 23.6767, now()),
(4, 'Cazanele Dunării', 'Sectorul îngust al Dunării, drum panoramic pe malul apei', 'Dubova', 44.6290, 22.0150, now()),
(5, 'Izvorul Muntelui', 'Lacul de acumulare Bicaz, drumuri panoramice pe mal', 'Bicaz', 46.9600, 25.9740, now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO spot_facilities (spot_id, facility)
VALUES
(1, 'MOTO_PARKING'), (1, 'CAFE'), (1, 'TOILET'),
(2, 'MOTO_PARKING'),
(3, 'MOTO_PARKING'), (3, 'CAFE'), (3, 'TOILET'),
(4, 'MOTO_PARKING'), (4, 'FUEL'),
(5, 'MOTO_PARKING'), (5, 'CAFE')
ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('spots', 'id'), (SELECT MAX(id) FROM spots));