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

-- Locuri din Iasi si imprejurimi (coordonate: OpenStreetMap)
INSERT INTO spots (id, name, description, city, latitude, longitude, parking_total, parking_free,
                   parking_fee, parking_surface, parking_cctv, parking_covered, parking_updated_at, created_at)
VALUES
(6, 'Lacul Ciric', 'Punct de întâlnire lângă lac', 'Iași', 47.1880, 27.6006, 20, 12, 'Gratuit', 'Asfalt, teren plat', true, false, now(), now()),
(7, 'Parcul Copou', 'Loc de plimbare și oprire în Copou', 'Iași', 47.1789, 27.5668, NULL, NULL, NULL, NULL, NULL, NULL, NULL, now()),
(8, 'Palas', 'Punct de întâlnire în centru, cu cafenele', 'Iași', 47.1555, 27.5869, NULL, NULL, NULL, NULL, NULL, NULL, NULL, now()),
(9, 'Grădina Botanică', 'Oprire liniștită în Copou', 'Iași', 47.1851, 27.5534, NULL, NULL, NULL, NULL, NULL, NULL, NULL, now()),
(10, 'Mănăstirea Bârnova', 'Oprire pe drumul prin pădurea Bârnova', 'Bârnova', 47.0744, 27.6266, NULL, NULL, NULL, NULL, NULL, NULL, NULL, now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO spot_facilities (spot_id, facility)
VALUES
(6, 'MOTO_PARKING'), (6, 'CAFE'), (6, 'TOILET'), (6, 'CCTV'),
(8, 'CAFE'), (8, 'TOILET')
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

-- Traseele din Iasi folosite pana acum direct in script.js
INSERT INTO routes (id, name, description, city, length_km, duration_minutes,
                    route_type, difficulty, road_condition, created_at)
VALUES
(4, 'Copou - Bucium', 'Traversarea orașului, din Copou spre Bucium', 'Iași', 18.0, 30, 'TWISTY', 'INTERMEDIATE', 'GOOD', now()),
(5, 'Centru - Ciric', 'Tură scurtă din centru până la Ciric', 'Iași', 12.0, 20, 'SCENIC', 'BEGINNER', 'GOOD', now()),
(6, 'Iași - Bucium', 'Din centru spre dealurile Buciumului', 'Iași', 35.0, 50, 'TWISTY', 'ADVANCED', 'ACCEPTABLE', now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO route_facilities (route_id, facility)
VALUES
(4, 'MOTO_PARKING'), (4, 'FUEL'),
(5, 'MOTO_PARKING'), (5, 'CAFE'),
(6, 'MOTO_PARKING'), (6, 'FUEL'), (6, 'CAFE')
ON CONFLICT DO NOTHING;

INSERT INTO route_points (route_id, point_order, latitude, longitude)
VALUES
(4, 0, 47.1850, 27.5660), (4, 1, 47.1750, 27.5750), (4, 2, 47.1650, 27.5850), (4, 3, 47.1450, 27.6100),
(5, 0, 47.1585, 27.6014), (5, 1, 47.1700, 27.6100), (5, 2, 47.1850, 27.6250), (5, 3, 47.1950, 27.6350),
(6, 0, 47.1585, 27.6014), (6, 1, 47.1500, 27.6150), (6, 2, 47.1400, 27.6300), (6, 3, 47.1250, 27.6450)
ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('routes', 'id'), (SELECT MAX(id) FROM routes));
