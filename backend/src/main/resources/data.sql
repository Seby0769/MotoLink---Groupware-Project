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
INSERT INTO routes (id, name, description, city, length_km, duration_minutes,
                    route_type, difficulty, road_condition, created_at)
VALUES
(1, 'Transfăgărășan', 'Drumul de munte spectaculos peste Munții Făgăraș, cu serpentine și viraje strânse', 'Curtea de Argeș', 90.0, 150, 'TWISTY', 'INTERMEDIATE', 'GOOD', now()),
(2, 'Transalpina', 'Cel mai înalt drum asfaltat din România, cu priveliști largi de creastă', 'Novaci', 140.0, 210, 'SCENIC', 'INTERMEDIATE', 'ACCEPTABLE', now()),
(3, 'Pasul Tihuța', 'Drum de trecere prin Carpații Orientali, curbe line și asfalt bun', 'Bistrița', 60.0, 80, 'FAST', 'BEGINNER', 'GOOD', now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO route_facilities (route_id, facility)
VALUES
(1, 'FUEL'), (1, 'CAFE'),
(2, 'FUEL'), (2, 'CAFE'), (2, 'TOILET'),
(3, 'FUEL'), (3, 'CAFE')
ON CONFLICT DO NOTHING;

INSERT INTO route_points (route_id, point_order, latitude, longitude)
VALUES
(1, 0, 45.4000, 24.6000),
(1, 1, 45.5000, 24.6200),
(1, 2, 45.5900, 24.6150),
(1, 3, 45.6000, 24.6100),
(1, 4, 45.6400, 24.6000),
(1, 5, 45.7000, 24.6000),
(2, 0, 45.2100, 23.9700),
(2, 1, 45.2300, 23.8900),
(2, 2, 45.3000, 23.7500),
(2, 3, 45.3400, 23.6500),
(2, 4, 45.3700, 23.5600),
(2, 5, 45.3900, 23.4800),
(3, 0, 47.0000, 24.7000),
(3, 1, 47.1000, 24.8500),
(3, 2, 47.1700, 24.9800),
(3, 3, 47.2400, 25.0500),
(3, 4, 47.3000, 25.1500),
(3, 5, 47.4000, 25.3000)
ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('routes', 'id'), (SELECT MAX(id) FROM routes));
