CREATE TABLE users (
    id UUID PRIMARY KEY,
    clerk_user_id VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255),
    full_name VARCHAR(255),
    avatar_url TEXT,
    phone VARCHAR(50),
    location VARCHAR(255),
    bio TEXT,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DELETED'))
);

CREATE TABLE car_brands (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    logo_url TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE car_models (
    id UUID PRIMARY KEY,
    brand_id UUID NOT NULL REFERENCES car_brands(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_car_models_brand_slug UNIQUE (brand_id, slug)
);

CREATE TABLE vehicle_listings (
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL REFERENCES users(id),
    brand_id UUID NOT NULL REFERENCES car_brands(id),
    model_id UUID NOT NULL REFERENCES car_models(id),
    title VARCHAR(255) NOT NULL,
    trim VARCHAR(150),
    manufacturing_year INT NOT NULL,
    price NUMERIC(18, 0) NOT NULL,
    mileage INT NOT NULL DEFAULT 0,
    transmission VARCHAR(30) NOT NULL,
    fuel_type VARCHAR(30) NOT NULL,
    body_type VARCHAR(30) NOT NULL,
    condition VARCHAR(20) NOT NULL,
    exterior_color VARCHAR(60),
    seats INT,
    doors INT,
    province VARCHAR(100) NOT NULL,
    district VARCHAR(100),
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    rejection_reason TEXT,
    view_count BIGINT NOT NULL DEFAULT 0,
    published_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_listings_price CHECK (price > 0),
    CONSTRAINT chk_listings_mileage CHECK (mileage >= 0),
    CONSTRAINT chk_listings_year CHECK (manufacturing_year BETWEEN 1950 AND 2100),
    CONSTRAINT chk_listings_transmission CHECK (transmission IN ('MANUAL', 'AUTOMATIC', 'CVT', 'OTHER')),
    CONSTRAINT chk_listings_fuel_type CHECK (fuel_type IN ('PETROL', 'DIESEL', 'ELECTRIC', 'HYBRID', 'OTHER')),
    CONSTRAINT chk_listings_body_type CHECK (body_type IN ('SEDAN', 'SUV', 'HATCHBACK', 'PICKUP', 'COUPE', 'MPV', 'CONVERTIBLE', 'OTHER')),
    CONSTRAINT chk_listings_condition CHECK (condition IN ('NEW', 'USED')),
    CONSTRAINT chk_listings_status CHECK (status IN ('DRAFT', 'PENDING', 'ACTIVE', 'REJECTED', 'SOLD', 'ARCHIVED'))
);

CREATE TABLE listing_images (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL REFERENCES vehicle_listings(id) ON DELETE CASCADE,
    storage_public_id VARCHAR(255) NOT NULL,
    image_url TEXT NOT NULL,
    position INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE favorites (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    listing_id UUID NOT NULL REFERENCES vehicle_listings(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_favorites_user_listing UNIQUE (user_id, listing_id)
);

CREATE TABLE inquiries (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL REFERENCES vehicle_listings(id) ON DELETE CASCADE,
    buyer_id UUID NOT NULL REFERENCES users(id),
    seller_id UUID NOT NULL REFERENCES users(id),
    message TEXT NOT NULL,
    contact_phone VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_inquiries_status CHECK (status IN ('PENDING', 'RESPONDED', 'CLOSED'))
);

CREATE TABLE clerk_webhook_events (
    id UUID PRIMARY KEY,
    clerk_event_id VARCHAR(255) NOT NULL UNIQUE,
    event_type VARCHAR(100) NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_car_models_brand_id ON car_models(brand_id);
CREATE INDEX idx_listings_status_published ON vehicle_listings(status, published_at DESC);
CREATE INDEX idx_listings_brand_model ON vehicle_listings(brand_id, model_id);
CREATE INDEX idx_listings_price ON vehicle_listings(price);
CREATE INDEX idx_listings_year ON vehicle_listings(manufacturing_year);
CREATE INDEX idx_listings_owner ON vehicle_listings(owner_id);
CREATE INDEX idx_listings_province ON vehicle_listings(province);
CREATE INDEX idx_listing_images_listing_pos ON listing_images(listing_id, position);
CREATE INDEX idx_favorites_user ON favorites(user_id);
CREATE INDEX idx_inquiries_buyer ON inquiries(buyer_id);
CREATE INDEX idx_inquiries_seller ON inquiries(seller_id);
CREATE INDEX idx_inquiries_listing ON inquiries(listing_id);

