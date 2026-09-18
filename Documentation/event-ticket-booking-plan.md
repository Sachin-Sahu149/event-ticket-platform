# Event Ticket Booking Platform — Detailed Schema & Build Plan

## Core relationship overview

```text
USER --< USER_ROLE >-- ROLE

USER (Organizer) 1 --- N EVENT N --- 1 VENUE
VENUE 1 --- N VENUE_SECTION 1 --- N SEAT

EVENT 1 --- N TICKET_TYPE
EVENT 1 --- N EVENT_SEAT N --- 1 SEAT
EVENT_SEAT N --- 1 TICKET_TYPE

USER 1 --- N SEAT_HOLD
SEAT_HOLD 1 --- N SEAT_HOLD_ITEM N --- 1 EVENT_SEAT

USER 1 --- N BOOKING
EVENT 1 --- N BOOKING
BOOKING 1 --- N BOOKING_ITEM N --- 1 EVENT_SEAT
BOOKING 1 --- N PAYMENT
BOOKING_ITEM 1 --- 1 TICKET
TICKET 1 --- N TICKET_SCAN
```

## Why EVENT_SEAT exists

A physical seat belongs to a venue, but the same venue hosts many events. Therefore never mark `seats` directly as booked.

```text
Physical Seat A1
   |
   +-- Concert → AVAILABLE
   +-- Cricket Match → BOOKED
   +-- Conference → AVAILABLE
```

Use:

```text
SEAT = permanent physical seat
EVENT_SEAT = inventory/status of that seat for one event
```

Constraints:

```text
UNIQUE(event_id, seat_id)
```

## Main schemas

### users

```text
id UUID PK
email UNIQUE
password_hash
first_name
last_name
phone
status
email_verified
created_at
updated_at
```

### roles / user_roles

```text
roles(id, name UNIQUE)
user_roles(user_id FK, role_id FK)
```

Relationship: `USER N:M ROLE`.

### venues

```text
id UUID PK
name
description
address_line
city
state
country
capacity
created_at
updated_at
```

Relationship: `VENUE 1:N VENUE_SECTION` and `VENUE 1:N EVENT`.

### venue_sections

```text
id UUID PK
venue_id FK -> venues.id
name
section_type
capacity
```

### seats

```text
id UUID PK
venue_section_id FK -> venue_sections.id
row_number
seat_number
seat_type
```

Constraint:

```text
UNIQUE(venue_section_id, row_number, seat_number)
```

### events

```text
id UUID PK
organizer_id FK -> users.id
venue_id FK -> venues.id
title
slug UNIQUE
description
category
language
start_time
end_time
booking_open_at
booking_close_at
status
banner_url
version
created_at
updated_at
```

Relationships:

```text
USER(Organizer) 1:N EVENT
VENUE 1:N EVENT
EVENT 1:N TICKET_TYPE
EVENT 1:N EVENT_SEAT
EVENT 1:N BOOKING
```

### ticket_types

```text
id UUID PK
event_id FK -> events.id
name
description
price
max_per_user
sale_start
sale_end
status
```

### event_seats

```text
id UUID PK
event_id FK -> events.id
seat_id FK -> seats.id
ticket_type_id FK -> ticket_types.id
status
price
version
created_at
updated_at
```

Statuses:

```text
AVAILABLE -> HELD -> BOOKED
HELD -> AVAILABLE (timeout)
BLOCKED
```

### seat_holds

```text
id UUID PK
event_id FK -> events.id
user_id FK -> users.id
status
expires_at
created_at
updated_at
```

### seat_hold_items

```text
id UUID PK
hold_id FK -> seat_holds.id
event_seat_id FK -> event_seats.id
```

Flow:

```text
User selects A1,A2
      ↓
Create SeatHold
      ↓
Create SeatHoldItems
      ↓
EventSeats become HELD
      ↓
10-minute expiry
      ↓
Payment success → BOOKED
Timeout → AVAILABLE
```

### bookings

```text
id UUID PK
booking_number UNIQUE
user_id FK -> users.id
event_id FK -> events.id
coupon_id FK -> coupons.id NULL
status
subtotal
discount_amount
tax_amount
total_amount
currency
expires_at
version
created_at
updated_at
```

### booking_items

```text
id UUID PK
booking_id FK -> bookings.id
event_seat_id FK -> event_seats.id
ticket_type_id FK -> ticket_types.id
seat_label
unit_price
quantity
total_price
```

Store price snapshots so historical bookings do not change if ticket prices later change.

### payments

```text
id UUID PK
booking_id FK -> bookings.id
user_id FK -> users.id
provider
provider_payment_id UNIQUE
amount
currency
status
payment_method
failure_reason
created_at
updated_at
completed_at
```

Relationship is `BOOKING 1:N PAYMENT` because failed payments may be retried.

### tickets

```text
id UUID PK
ticket_number UNIQUE
booking_id FK -> bookings.id
booking_item_id FK -> booking_items.id
event_id FK -> events.id
user_id FK -> users.id
qr_token UNIQUE
status
issued_at
checked_in_at
```

Constraint:

```text
UNIQUE(booking_item_id)
```

### ticket_scans

```text
id UUID PK
ticket_id FK -> tickets.id
event_id FK -> events.id
scanned_by FK -> users.id
device_id
result
scanned_at
```

### coupons / coupon_usages

```text
coupons(
 id, code UNIQUE, discount_type, discount_value,
 max_discount, minimum_order, usage_limit,
 per_user_limit, used_count, valid_from,
 valid_until, status
)

coupon_usages(
 id,
 coupon_id FK,
 user_id FK,
 booking_id FK,
 discount_amount,
 used_at
)
```

### reviews

```text
id UUID PK
user_id FK -> users.id
event_id FK -> events.id
booking_id FK -> bookings.id
rating
title
comment
status
created_at
updated_at
```

Constraint:

```text
UNIQUE(user_id, event_id)
```

### favorites

```text
id UUID PK
user_id FK -> users.id
event_id FK -> events.id
created_at
```

Constraint:

```text
UNIQUE(user_id, event_id)
```

### notifications

```text
id UUID PK
user_id FK -> users.id
type
channel
subject
message
status
retry_count
scheduled_at
sent_at
created_at
```

### audit_logs

```text
id UUID PK
user_id FK -> users.id NULL
action
entity_type
entity_id
old_value JSONB
new_value JSONB
ip_address
user_agent
created_at
```

---

# Database creation order

```text
1. users
2. roles
3. user_roles

4. venues
5. venue_sections
6. seats

7. events
8. ticket_types
9. event_seats

10. seat_holds
11. seat_hold_items

12. coupons
13. bookings
14. booking_items

15. payments
16. refunds

17. tickets
18. ticket_scans

19. reviews
20. favorites
21. notifications
22. audit_logs
```

---

# Phase-by-phase implementation

## Phase 0 — Foundation

Set up:

```text
Java 21
Spring Boot
Maven
PostgreSQL
Flyway
Swagger/OpenAPI
Global exception handling
Validation
Logging
Actuator
Docker Compose
```

Profiles:

```text
application.yml
application-dev.yml
application-test.yml
application-prod.yml
```

## Phase 1 — Authentication

Build:

```text
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
GET /api/v1/auth/me
```

Implement:

```text
User
Role
JWT
Refresh token
BCrypt
RBAC
Security configuration
```

## Phase 2 — Venue

Build:

```text
Venue
  ↓
Sections
  ↓
Seats
```

APIs:

```text
POST /api/v1/venues
GET /api/v1/venues/{id}
POST /api/v1/venues/{id}/sections
POST /api/v1/sections/{id}/seats
```

## Phase 3 — Events

Flow:

```text
Organizer
   ↓
Choose Venue
   ↓
Create Event
   ↓
Create Ticket Types
   ↓
Generate EVENT_SEAT records
   ↓
Publish Event
```

## Phase 4 — Seat Inventory

API:

```text
GET /api/v1/events/{eventId}/seats
```

Return:

```text
seat label
section
ticket type
price
status
```

## Phase 5 — Seat Holds

Core flow:

```text
AVAILABLE
   ↓
User requests hold
   ↓
Lock/check availability
   ↓
Create hold
   ↓
HELD
   ↓
10 minutes
   ├── Payment success → BOOKED
   └── Expired → AVAILABLE
```

## Phase 6 — Booking

```text
Seat Hold
   ↓
Validate hold
   ↓
Calculate amount
   ↓
Apply coupon
   ↓
Create booking
   ↓
PENDING_PAYMENT
```

## Phase 7 — Concurrency

Critical test:

```text
100 concurrent users
        ↓
Try same event seat
        ↓
Expected: exactly 1 success
```

Progressively use:

```text
Database constraints
Optimistic locking
Pessimistic locking where justified
Redis coordination later
```

PostgreSQL remains the source of truth.

## Phase 8 — Payment

Use an abstraction:

```text
PaymentGateway
 ├── MockPaymentGateway
 └── RazorpayPaymentGateway
```

Flow:

```text
Booking
   ↓
Create payment
   ↓
Customer pays
   ↓
Webhook
   ↓
Verify signature
   ↓
Update payment
   ↓
Confirm booking
```

## Phase 9 — Idempotency

Protect:

```text
POST /bookings
POST /payments
POST /refunds
```

Use:

```text
Idempotency-Key
```

## Phase 10 — Tickets

```text
Payment success
   ↓
Booking confirmed
   ↓
Create one ticket per booking item
   ↓
Generate QR token
```

## Phase 11 — Check-in

Use atomic update:

```text
UPDATE tickets
SET status='USED', checked_in_at=NOW()
WHERE id=? AND status='ACTIVE'
```

Only one concurrent scan can succeed.

## Phase 12 — Redis

Use for:

```text
Seat hold coordination
Caching
Rate limiting
Popular events
```

Never use Redis as the only permanent booking database.

## Phase 13 — Transactional Outbox

```text
Booking DB transaction
   ├── update booking
   └── create outbox event
           ↓
       Outbox worker
           ↓
         Kafka
```

## Phase 14 — Kafka

Topics:

```text
booking.events
payment.events
ticket.events
notification.events
```

Async workers:

```text
Ticket generation
Notifications
Search indexing
```

## Phase 15 — Remaining features

Add:

```text
Coupons
Refunds
Reviews
Favorites
Search
Admin APIs
Audit logs
```

## Phase 16 — Production readiness

```text
Redis caching
Rate limiting
Prometheus
Grafana
OpenTelemetry
Structured logging
Testcontainers
Docker
GitHub Actions
Kubernetes
```

---

# Recommended exact build order

```text
1. Foundation
2. Authentication
3. Venue → Sections → Seats
4. Event
5. Ticket Types
6. Event Seats
7. Seat Availability API
8. Seat Hold
9. Booking
10. Concurrency tests
11. Mock Payment
12. Real Payment + Webhook
13. Idempotency
14. Ticket + QR
15. Check-in
16. Redis
17. Outbox
18. Kafka
19. Notifications
20. Coupons/Refunds
21. Search/Admin
22. Monitoring
23. Docker/CI/CD/Kubernetes
```

# Final engineering principle

Build in this order:

```text
Correctness
   ↓
Testing
   ↓
Performance
   ↓
Scalability
   ↓
Distributed architecture
```

The core project story is:

```text
EVENT
  ↓
EVENT_SEAT INVENTORY
  ↓
CONCURRENCY-SAFE SEAT HOLD
  ↓
BOOKING
  ↓
PAYMENT
  ↓
TICKET
  ↓
CHECK-IN
```
