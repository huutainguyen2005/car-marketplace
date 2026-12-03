# Entity Relationship Diagram

```mermaid
erDiagram
    users ||--o{ vehicle_listings : "owns"
    users ||--o{ favorites : "saves"
    users ||--o{ inquiries : "sends (buyer)"
    users ||--o{ inquiries : "receives (seller)"

    car_brands ||--o{ car_models : "has"
    car_brands ||--o{ vehicle_listings : "categorizes"
    car_models ||--o{ vehicle_listings : "categorizes"

    vehicle_listings ||--o{ listing_images : "contains"
    vehicle_listings ||--o{ favorites : "saved in"
    vehicle_listings ||--o{ inquiries : "receives"

    users {
        uuid id PK
        varchar clerk_user_id UK
        varchar email
        varchar full_name
        text avatar_url
        varchar phone
        varchar location
        text bio
        varchar role "USER | ADMIN"
        varchar status "ACTIVE | SUSPENDED | DELETED"
        timestamptz created_at
        timestamptz updated_at
    }

    car_brands {
        uuid id PK
        varchar name UK
        varchar slug UK
        text logo_url
        timestamptz created_at
    }

    car_models {
        uuid id PK
        uuid brand_id FK
        varchar name
        varchar slug
        timestamptz created_at
    }

    vehicle_listings {
        uuid id PK
        uuid owner_id FK
        uuid brand_id FK
        uuid model_id FK
        varchar title
        varchar trim
        int manufacturing_year
        numeric price "VND"
        int mileage
        varchar transmission "MANUAL | AUTOMATIC | CVT | OTHER"
        varchar fuel_type "PETROL | DIESEL | ELECTRIC | HYBRID | OTHER"
        varchar body_type "SEDAN | SUV | HATCHBACK | PICKUP | COUPE | MPV | CONVERTIBLE | OTHER"
        varchar condition "NEW | USED"
        varchar exterior_color
        int seats
        int doors
        varchar province
        varchar district
        text description
        varchar status "DRAFT | PENDING | ACTIVE | REJECTED | SOLD | ARCHIVED"
        text rejection_reason
        bigint view_count
        timestamptz published_at
        timestamptz created_at
        timestamptz updated_at
    }

    listing_images {
        uuid id PK
        uuid listing_id FK
        varchar storage_public_id
        text image_url
        int position
        timestamptz created_at
    }

    favorites {
        uuid id PK
        uuid user_id FK
        uuid listing_id FK
        timestamptz created_at
    }

    inquiries {
        uuid id PK
        uuid listing_id FK
        uuid buyer_id FK
        uuid seller_id FK
        text message
        varchar contact_phone
        varchar status "PENDING | RESPONDED | CLOSED"
        timestamptz created_at
        timestamptz updated_at
    }

    clerk_webhook_events {
        uuid id PK
        varchar clerk_event_id UK
        varchar event_type
        timestamptz processed_at
        timestamptz created_at
    }
```

