-- Development-only demo seed data (not executed in production profile)
INSERT INTO users (id, clerk_user_id, email, full_name, phone, location, bio, role, status)
VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'user_demo_seller_01', 'seller.demo@carmarketplace.local', 'Nguyen Minh Tuan', '0901234567', 'Ho Chi Minh City', 'Verified used car seller in HCMC.', 'USER', 'ACTIVE'),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'user_demo_buyer_01', 'buyer.demo@carmarketplace.local', 'Tran Thu Ha', '0907654321', 'Ha Noi', 'Looking for a reliable family SUV.', 'USER', 'ACTIVE'),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', 'user_demo_admin_01', 'admin.demo@carmarketplace.local', 'Platform Admin', '0900000000', 'Ho Chi Minh City', 'Marketplace moderation administrator.', 'ADMIN', 'ACTIVE')
ON CONFLICT (clerk_user_id) DO NOTHING;

INSERT INTO vehicle_listings (
    id, owner_id, brand_id, model_id, title, trim, manufacturing_year, price, mileage,
    transmission, fuel_type, body_type, condition, exterior_color, seats, doors,
    province, district, description, status, view_count, published_at
)
VALUES
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1',
        '11111111-1111-1111-1111-111111111101',
        '22222222-2222-2222-2222-222222222103',
        'Toyota Corolla Cross 1.8V 2023 - Well Maintained',
        '1.8V',
        2023,
        785000000,
        18500,
        'CVT',
        'PETROL',
        'SUV',
        'USED',
        'Pearl White',
        5,
        5,
        'Ho Chi Minh City',
        'District 7',
        'Single-owner Toyota Corolla Cross 1.8V with full authorized dealership service history. Original paint, no flood or collision.',
        'ACTIVE',
        42,
        NOW() - INTERVAL '3 days'
    ),
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1',
        '11111111-1111-1111-1111-111111111103',
        '22222222-2222-2222-2222-222222222302',
        'Mazda CX-5 2.0 Premium 2024 - Like New',
        '2.0 Premium',
        2024,
        829000000,
        6200,
        'AUTOMATIC',
        'PETROL',
        'SUV',
        'USED',
        'Soul Red Crystal',
        5,
        5,
        'Ha Noi',
        'Cau Giay',
        'Mazda CX-5 2.0 Premium with Bose audio, HUD, and full ADAS safety package. Ready for immediate transfer.',
        'ACTIVE',
        27,
        NOW() - INTERVAL '1 day'
    ),
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb3',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1',
        '11111111-1111-1111-1111-111111111107',
        '22222222-2222-2222-2222-222222222702',
        'VinFast VF 8 Plus AWD 2024 - Battery Included',
        'Plus AWD',
        2024,
        1050000000,
        9000,
        'AUTOMATIC',
        'ELECTRIC',
        'SUV',
        'USED',
        'Jet Black',
        5,
        5,
        'Da Nang',
        'Hai Chau',
        'VinFast VF 8 Plus AWD with battery ownership included, panoramic sunroof, and full warranty.',
        'ACTIVE',
        19,
        NOW() - INTERVAL '12 hours'
    )
ON CONFLICT (id) DO NOTHING;

