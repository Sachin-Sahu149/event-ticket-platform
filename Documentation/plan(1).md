# Event Ticket Booking Platform — Implementation Plan

## 1. Project Overview

Build a production-oriented **Event Ticket Booking Platform** using Java/Spring Boot with a scalable backend architecture.

The platform should support:

- Customers discovering and searching events
- Organizers creating and managing events
- Venues, sections, seats, and ticket categories
- Real-time seat availability
- Temporary seat holds
- Concurrent booking protection
- Orders and payments
- Digital ticket generation with QR codes
- Ticket validation/check-in
- Notifications
- Coupons and refunds
- Reviews and favorites
- Admin operations and analytics
- Audit logging
- Caching
- Asynchronous event processing
- Observability
- Docker-based local deployment
- Kubernetes-ready production architecture

### Recommended architecture strategy

**Do not start with microservices.**

Build the first production version as a **modular monolith** with clear domain boundaries.

Later, extract high-load modules such as:

- Payment
- Notification
- Ticketing
- Search
- Booking/Inventory

into independent services if required.

This approach keeps solo development manageable while allowing you to demonstrate microservice migration and system-design knowledge.

---

# 2. Target Technology Stack

## Backend

- Java 21+
- Spring Boot 3.x
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate
- Bean Validation
- Maven
- Lombok
- MapStruct
- OpenAPI / Swagger

## Database

Primary:

- PostgreSQL

Supporting:

- Redis

Optional later:

- Elasticsearch / OpenSearch

## Messaging

Start with:

- Spring events / transactional outbox

Then add:

- Apache Kafka

## Security

- JWT access tokens
- Refresh tokens
- BCrypt/Argon2 password hashing
- Role-based authorization
- Method-level authorization
- Rate limiting
- Idempotency

## Testing

- JUnit 5
- Mockito
- Spring Boot Test
- Testcontainers
- REST Assured or MockMvc

## DevOps

- Docker
- Docker Compose
- Nginx
- GitHub Actions
- Kubernetes
- Prometheus
- Grafana

## External integrations

Choose one initially:

- Razorpay or Stripe for payments
- SMTP provider for email
- Cloud storage for event images/ticket PDFs

---

# 3. IntelliJ Project Setup

Create the backend as a Maven Spring Boot project.

Recommended initial configuration:

```text
Group:
com.sachin

Artifact:
event-ticket-platform

Name:
event-ticket-platform

Package:
com.sachin.eventplatform

Java:
21
```

Recommended dependencies:

```text
Spring Web
Spring Security
Spring Data JPA
PostgreSQL Driver
Validation
Lombok
Actuator
Spring Cache
Redis
Flyway
OpenAPI
```

Add Kafka/Testcontainers later instead of overloading the first phase.

---

# 4. High-Level Architecture

```text
                         CLIENT
                           |
                           v
                    +-------------+
                    | Nginx / LB  |
                    +------+------+
                           |
                           v
                +----------------------+
                |   Spring Boot API    |
                |   Modular Monolith   |
                +----------------------+
                           |
       +-------------------+-------------------+
       |                   |                   |
       v                   v                   v
  PostgreSQL             Redis              Kafka
       |                   |                   |
       |                   |          +--------+--------+
       |                   |          |        |        |
       |                   |          v        v        v
       |                   |      Payment  Notification Ticket
       |                   |      Worker      Worker    Worker
       |
       +-------------------+
               |
               v
       Transactional Data
```

---

# 5. Domain Modules

Keep the backend organized by business domain rather than only by technical layer.

Recommended modules:

```text
auth
user
event
venue
inventory
booking
payment
ticket
notification
coupon
review
search
admin
audit
common
```

Each module should eventually have:

```text
controller
service
repository
entity
dto
mapper
exception
```

Avoid putting everything into one giant `controller`, `service`, or `repository` package.

---

# 6. Recommended Package Structure

```text
src/main/java/com/sachin/eventplatform

├── EventPlatformApplication.java
│
├── common/
│   ├── config/
│   ├── exception/
│   ├── response/
│   ├── security/
│   ├── util/
│   ├── constants/
│   ├── audit/
│   └── idempotency/
│
├── auth/
│   ├── controller/
│   ├── service/
│   ├── dto/
│   └── security/
│
├── user/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   └── mapper/
│
├── event/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   ├── mapper/
│   └── exception/
│
├── venue/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   └── dto/
│
├── inventory/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── lock/
│   └── dto/
│
├── booking/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   ├── state/
│   └── exception/
│
├── payment/
│   ├── controller/
│   ├── service/
│   ├── gateway/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   └── webhook/
│
├── ticket/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── qr/
│   └── pdf/
│
├── notification/
│   ├── service/
│   ├── channel/
│   ├── repository/
│   ├── entity/
│   └── worker/
│
├── coupon/
├── review/
├── search/
├── admin/
│
└── audit/
```

---

# 7. Core Domain Model

The main relationship is:

```text
User
 |
 +---- Organizer
 |
 +---- Customer
 |
 +---- Admin

Organizer
 |
 +---- Event
          |
          +---- Venue
          |      |
          |      +---- Section
          |             |
          |             +---- Seat
          |
          +---- TicketType
          |
          +---- EventSeat
                   |
                   +---- SeatHold
                   |
                   +---- Booking
                          |
                          +---- Payment
                          |
                          +---- Ticket
```

---

# 8. Database Design

Use PostgreSQL.

Use UUIDs for externally exposed identifiers.

Do not expose sequential database IDs directly in public APIs if avoidable.

Recommended pattern:

```text
id              BIGSERIAL / internal PK
public_id       UUID UNIQUE
```

For a simpler implementation, UUID can be the primary key.

---

# 9. User and Authentication Schema

## users

```text
users
-------------------------
id
public_id
email
password_hash
first_name
last_name
phone
status
email_verified
created_at
updated_at
last_login_at
```

Constraints:

```text
email UNIQUE NOT NULL
phone UNIQUE
```

Possible statuses:

```text
ACTIVE
LOCKED
SUSPENDED
DELETED
```

## roles

```text
roles
-------------------------
id
name
```

Roles:

```text
CUSTOMER
ORGANIZER
ADMIN
EVENT_STAFF
```

## user_roles

```text
user_roles
-------------------------
user_id
role_id
```

---

# 10. Event Schema

## events

```text
events
-------------------------
id
public_id
organizer_id
venue_id
title
slug
description
category
language
start_time
end_time
booking_open_at
booking_close_at
status
banner_url
created_at
updated_at
version
```

Statuses:

```text
DRAFT
PUBLISHED
SOLD_OUT
CANCELLED
COMPLETED
```

Add an optimistic-lock version:

```java
@Version
private Long version;
```

---

# 11. Venue Schema

## venues

```text
venues
-------------------------
id
public_id
name
description
address_line
city
state
country
postal_code
latitude
longitude
capacity
created_at
updated_at
```

## venue_sections

```text
venue_sections
-------------------------
id
venue_id
name
section_type
capacity
```

Examples:

```text
VIP
PREMIUM
GENERAL
BALCONY
```

## seats

```text
seats
-------------------------
id
venue_section_id
seat_number
row_number
seat_type
```

Unique constraint:

```text
(venue_section_id, seat_number)
```

---

# 12. Event Inventory Schema

Do not directly use `seats` for booking.

A physical venue seat may be reused for many events.

Create an event-specific inventory.

## event_seats

```text
event_seats
-------------------------
id
event_id
seat_id
ticket_type_id
status
price
version
created_at
updated_at
```

Statuses:

```text
AVAILABLE
HELD
BOOKED
BLOCKED
```

Unique:

```text
(event_id, seat_id)
```

This table is central to concurrency control.

---

# 13. Ticket Type Schema

## ticket_types

```text
ticket_types
-------------------------
id
event_id
name
description
price
quantity
sold_quantity
max_per_user
sale_start
sale_end
status
created_at
updated_at
```

Examples:

```text
VIP
PREMIUM
GENERAL
EARLY_BIRD
STUDENT
```

---

# 14. Seat Hold Schema

## seat_holds

```text
seat_holds
-------------------------
id
public_id
event_id
user_id
expires_at
status
created_at
released_at
```

Statuses:

```text
ACTIVE
CONVERTED
EXPIRED
CANCELLED
```

## seat_hold_items

```text
seat_hold_items
-------------------------
id
hold_id
event_seat_id
```

Add indexes:

```text
seat_holds(expires_at)
seat_holds(user_id, status)
seat_hold_items(hold_id)
```

---

# 15. Booking Schema

## bookings

```text
bookings
-------------------------
id
public_id
booking_number
user_id
event_id
status
subtotal
discount_amount
tax_amount
total_amount
currency
coupon_id
expires_at
created_at
updated_at
version
```

Statuses:

```text
PENDING_PAYMENT
PAYMENT_PROCESSING
CONFIRMED
CANCELLED
EXPIRED
REFUNDED
PARTIALLY_REFUNDED
```

Unique:

```text
booking_number
```

## booking_items

```text
booking_items
-------------------------
id
booking_id
event_seat_id
ticket_type_id
seat_label
unit_price
quantity
total_price
```

Store the price snapshot.

Do not calculate historical booking price from the current ticket type.

---

# 16. Payment Schema

## payments

```text
payments
-------------------------
id
public_id
booking_id
user_id
provider
provider_payment_id
amount
currency
status
payment_method
failure_reason
created_at
updated_at
completed_at
```

Statuses:

```text
CREATED
PENDING
AUTHORIZED
SUCCESS
FAILED
CANCELLED
REFUNDED
```

Unique:

```text
provider_payment_id
```

---

# 17. Refund Schema

## refunds

```text
refunds
-------------------------
id
payment_id
booking_id
amount
reason
status
provider_refund_id
created_at
completed_at
```

Statuses:

```text
REQUESTED
PROCESSING
SUCCESS
FAILED
```

---

# 18. Ticket Schema

## tickets

```text
tickets
-------------------------
id
public_id
ticket_number
booking_id
booking_item_id
event_id
user_id
qr_token
status
issued_at
checked_in_at
```

Statuses:

```text
ACTIVE
USED
CANCELLED
EXPIRED
```

Unique:

```text
ticket_number
qr_token
```

Never expose raw database identifiers inside QR codes.

Use a signed or random token.

---

# 19. Ticket Check-In Schema

## ticket_scans

```text
ticket_scans
-------------------------
id
ticket_id
event_id
scanned_by
scan_type
device_id
scanned_at
result
```

Results:

```text
SUCCESS
ALREADY_USED
INVALID
CANCELLED
```

This gives you an audit trail for entry validation.

---

# 20. Coupon Schema

## coupons

```text
coupons
-------------------------
id
code
description
discount_type
discount_value
max_discount
minimum_order_amount
usage_limit
per_user_limit
used_count
valid_from
valid_until
status
```

Types:

```text
PERCENTAGE
FIXED
```

## coupon_usages

```text
coupon_usages
-------------------------
id
coupon_id
user_id
booking_id
discount_amount
used_at
```

Unique:

```text
(coupon_id, booking_id)
```

---

# 21. Notification Schema

## notifications

```text
notifications
-------------------------
id
user_id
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

Channels:

```text
EMAIL
SMS
PUSH
IN_APP
```

Statuses:

```text
PENDING
PROCESSING
SENT
FAILED
```

---

# 22. Audit Log Schema

## audit_logs

```text
audit_logs
-------------------------
id
user_id
action
entity_type
entity_id
old_value
new_value
ip_address
user_agent
created_at
```

Examples:

```text
EVENT_CREATED
EVENT_PUBLISHED
EVENT_CANCELLED
BOOKING_CREATED
PAYMENT_CONFIRMED
REFUND_REQUESTED
TICKET_CHECKED_IN
```

---

# 23. Review Schema

## reviews

```text
reviews
-------------------------
id
user_id
event_id
booking_id
rating
title
comment
status
created_at
updated_at
```

Constraint:

```text
One review per user per completed event
```

---

# 24. Favorite Schema

## favorites

```text
favorites
-------------------------
id
user_id
event_id
created_at
```

Unique:

```text
(user_id, event_id)
```

---

# 25. Important Database Indexes

Do not add indexes everywhere.

Start with query-driven indexes.

Recommended:

```text
users(email)

events(slug)
events(status, start_time)
events(city, start_time)
events(category, start_time)
events(organizer_id)

venue_sections(venue_id)
seats(venue_section_id)

event_seats(event_id, status)
event_seats(event_id, seat_id)

seat_holds(expires_at)
seat_holds(user_id, status)

bookings(user_id, created_at)
bookings(event_id, status)
bookings(booking_number)

payments(booking_id)
payments(provider_payment_id)

tickets(ticket_number)
tickets(qr_token)
tickets(event_id, status)

notifications(user_id, status)
notifications(status, scheduled_at)
```

---

# 26. State Machines

Treat important business states explicitly.

## Event

```text
DRAFT
  ↓
PUBLISHED
  ↓
SOLD_OUT
  ↓
COMPLETED

PUBLISHED → CANCELLED
```

## Seat

```text
AVAILABLE
    ↓
HELD
    ↓
BOOKED

HELD → AVAILABLE
HELD → BOOKED
```

## Booking

```text
PENDING_PAYMENT
       ↓
PAYMENT_PROCESSING
       ↓
CONFIRMED

PENDING_PAYMENT → EXPIRED
PENDING_PAYMENT → CANCELLED
CONFIRMED → REFUNDED
```

## Payment

```text
CREATED
   ↓
PENDING
   ↓
SUCCESS

PENDING → FAILED
SUCCESS → REFUNDED
```

---

# 27. Phase 0 — Project Foundation

Goal: create a clean development foundation.

Tasks:

- Create Spring Boot project in IntelliJ
- Configure Maven
- Configure Java 21
- Configure PostgreSQL
- Configure Flyway
- Configure application profiles
- Configure global exception handling
- Configure validation
- Configure logging
- Configure Swagger
- Configure Actuator

Create:

```text
application.yml
application-dev.yml
application-test.yml
application-prod.yml
```

Never commit production secrets.

Use environment variables:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
REDIS_HOST
REDIS_PASSWORD
PAYMENT_SECRET
```

Deliverable:

```text
Spring Boot application
        +
PostgreSQL
        +
Flyway
        +
Swagger
        +
Actuator
```

---

# 28. Phase 1 — Authentication and Authorization

Implement:

- User registration
- Login
- Password hashing
- JWT access token
- Refresh token
- Logout
- Role-based authorization
- Current-user endpoint
- Password reset
- Email verification

APIs:

```text
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
GET  /api/v1/auth/me
```

Roles:

```text
CUSTOMER
ORGANIZER
ADMIN
EVENT_STAFF
```

Deliverable:

A secure authentication system.

---

# 29. Phase 2 — User Management

Implement:

- Profile
- Update profile
- Phone
- Email
- Preferences
- Account status
- Organizer profile

APIs:

```text
GET   /api/v1/users/me
PUT   /api/v1/users/me
GET   /api/v1/users/me/bookings
GET   /api/v1/users/me/tickets
```

---

# 30. Phase 3 — Venue Management

Admin/organizer capabilities:

- Create venue
- Update venue
- Add sections
- Add seats
- Block seats
- Configure seating layout

APIs:

```text
POST /api/v1/venues
GET  /api/v1/venues/{id}
PUT  /api/v1/venues/{id}

POST /api/v1/venues/{id}/sections
POST /api/v1/sections/{id}/seats
```

Test:

- Duplicate seat numbers
- Invalid capacity
- Section capacity exceeding venue capacity

---

# 31. Phase 4 — Event Management

Implement:

- Create event
- Draft
- Update
- Publish
- Cancel
- Complete
- Event image
- Category
- Schedule
- Venue association

APIs:

```text
POST   /api/v1/events
GET    /api/v1/events
GET    /api/v1/events/{id}
PUT    /api/v1/events/{id}
POST   /api/v1/events/{id}/publish
POST   /api/v1/events/{id}/cancel
```

Add pagination:

```text
?page=0&size=20
```

Add filtering:

```text
?category=MUSIC
&city=Delhi
&from=2026-09-01
&to=2026-09-30
```

---

# 32. Phase 5 — Event Inventory

When an event is created:

```text
Venue Seats
     ↓
Create Event Seats
     ↓
Assign Ticket Types
     ↓
Set Price
     ↓
AVAILABLE
```

Implement:

- Event seat creation
- Ticket types
- Pricing
- Seat blocking
- Availability API

Example:

```text
GET /api/v1/events/{eventId}/seats
```

Response should show:

```text
seatNumber
section
price
status
```

Do not expose sensitive internal inventory data.

---

# 33. Phase 6 — Seat Hold System

This is the first major backend challenge.

Flow:

```text
User selects A1,A2
        ↓
Check availability
        ↓
Acquire lock
        ↓
Create hold
        ↓
Mark seats HELD
        ↓
TTL = 10 minutes
```

Redis:

```text
seat:hold:{eventId}:{seatId}
```

Value:

```text
holdId
```

TTL:

```text
600 seconds
```

Database remains the source of truth.

Redis is an acceleration and coordination layer, not your permanent booking database.

---

# 34. Phase 7 — Booking Engine

Implement:

```text
POST /api/v1/bookings/preview
POST /api/v1/bookings
GET  /api/v1/bookings/{id}
POST /api/v1/bookings/{id}/cancel
GET  /api/v1/bookings
```

Booking creation:

```text
Validate user
     ↓
Validate event
     ↓
Validate seat hold
     ↓
Validate coupon
     ↓
Calculate price
     ↓
Begin transaction
     ↓
Lock event seats
     ↓
Create booking
     ↓
Create booking items
     ↓
Change seats → BOOKED/PENDING
     ↓
Create payment
     ↓
Commit
```

---

# 35. Phase 8 — Concurrency Control

This phase is critical.

Test:

```text
100 concurrent requests
          ↓
same event
          ↓
same seat
```

Expected:

```text
1 successful reservation
99 rejected
```

Implement progressively:

### Level 1

Database unique constraints.

### Level 2

Optimistic locking:

```java
@Version
private Long version;
```

### Level 3

Pessimistic locking where appropriate:

```sql
SELECT ...
FOR UPDATE
```

### Level 4

Redis distributed lock / atomic reservation.

Do not blindly use distributed locks everywhere.

Document why each lock exists.

---

# 36. Phase 9 — Payment

Implement payment abstraction:

```java
interface PaymentGateway {
    PaymentResult createPayment(...);
    PaymentResult verifyPayment(...);
    RefundResult refund(...);
}
```

Then:

```text
StripePaymentGateway
RazorpayPaymentGateway
MockPaymentGateway
```

This allows testing without a real provider.

Flow:

```text
Booking
   ↓
Payment Intent
   ↓
Frontend payment
   ↓
Provider
   ↓
Webhook
   ↓
Verify signature
   ↓
Idempotency check
   ↓
Update payment
   ↓
Confirm booking
```

---

# 37. Phase 10 — Idempotency

Implement idempotency for:

```text
POST /payments
POST /bookings
POST /refunds
```

Client sends:

```text
Idempotency-Key: UUID
```

Store:

```text
idempotency_keys
-------------------------
id
key
user_id
request_hash
response_status
response_body
created_at
expires_at
```

If the same request is retried:

```text
Same key
   ↓
Return previous result
```

This protects against:

- Double clicks
- Network retries
- Client retries
- Gateway retries

---

# 38. Phase 11 — Transactional Outbox

Before introducing Kafka, implement an outbox.

Schema:

```text
outbox_events
-------------------------
id
aggregate_type
aggregate_id
event_type
payload
status
created_at
processed_at
retry_count
```

Example:

```text
BOOKING_CONFIRMED
PAYMENT_SUCCESS
TICKET_CREATED
EVENT_CANCELLED
```

Flow:

```text
DB Transaction
      |
      +-- Booking
      |
      +-- Outbox Event
             ↓
        Outbox Worker
             ↓
           Kafka
```

This prevents the classic problem:

```text
DB committed
but Kafka message failed
```

---

# 39. Phase 12 — Kafka

Introduce Kafka after the core system works.

Topics:

```text
booking.events
payment.events
ticket.events
notification.events
event.events
```

Example:

```text
payment.events
      ↓
BOOKING_PAYMENT_SUCCESS
      ↓
Ticket Consumer
      ↓
Generate Ticket

Notification Consumer
      ↓
Send Email
```

Use:

- Consumer groups
- Retry topics
- Dead-letter topics
- Event versioning

---

# 40. Phase 13 — Ticket Generation

After successful booking:

```text
Booking Confirmed
        ↓
Generate Ticket
        ↓
Generate QR
        ↓
Generate PDF
        ↓
Store PDF
        ↓
Send notification
```

QR token should be:

```text
random + signed
```

Do not encode sensitive personal data into QR.

API:

```text
GET /api/v1/tickets/{id}
GET /api/v1/tickets/{id}/download
```

---

# 41. Phase 14 — Ticket Validation

Event staff scans QR.

Flow:

```text
QR
 ↓
Extract token
 ↓
Verify signature
 ↓
Find ticket
 ↓
Check status
 ↓
Check event
 ↓
Atomic update
 ↓
CHECKED_IN
```

Concurrency problem:

Two scanners may scan the same ticket simultaneously.

Use an atomic update:

```sql
UPDATE tickets
SET status = 'USED',
    checked_in_at = NOW()
WHERE id = ?
  AND status = 'ACTIVE';
```

If affected rows = 1:

```text
SUCCESS
```

If 0:

```text
ALREADY USED / INVALID
```

---

# 42. Phase 15 — Notification System

Implement asynchronous notifications.

Events:

```text
USER_REGISTERED
BOOKING_CONFIRMED
PAYMENT_FAILED
TICKET_ISSUED
BOOKING_CANCELLED
REFUND_COMPLETED
EVENT_CANCELLED
```

Channels:

```text
EMAIL
SMS
PUSH
IN_APP
```

Use retry:

```text
Attempt 1
   ↓ failure
Attempt 2
   ↓ failure
Attempt 3
   ↓ failure
DLQ
```

---

# 43. Phase 16 — Search

Start with PostgreSQL.

Search:

```text
title
description
city
category
language
start_time
```

Then add Elasticsearch/OpenSearch if needed.

Architecture:

```text
PostgreSQL
     ↓
Event Changed
     ↓
Kafka
     ↓
Search Indexer
     ↓
Elasticsearch
```

Search API:

```text
GET /api/v1/search/events?q=concert
```

---

# 44. Phase 17 — Coupons

Implement:

- Percentage discount
- Fixed discount
- Minimum order
- Maximum discount
- Expiry
- Usage limit
- Per-user limit

Important:

Coupon validation must happen inside the correct transaction boundary to prevent overuse under concurrency.

---

# 45. Phase 18 — Cancellation and Refunds

Booking cancellation:

```text
CONFIRMED
    ↓
Cancellation policy
    ↓
Refund calculation
    ↓
Refund request
    ↓
Payment provider
    ↓
Refund success
    ↓
Booking REFUNDED
```

Release inventory correctly.

Do not permanently delete financial records.

Use status transitions.

---

# 46. Phase 19 — Reviews and Favorites

Implement:

```text
POST /events/{id}/reviews
GET  /events/{id}/reviews

POST /events/{id}/favorite
DELETE /events/{id}/favorite
```

Rules:

- Only eligible customers can review
- One review per completed event
- Rating 1–5
- Moderation support

---

# 47. Phase 20 — Admin Dashboard APIs

Create APIs for:

```text
GET /api/v1/admin/dashboard
GET /api/v1/admin/events
GET /api/v1/admin/bookings
GET /api/v1/admin/payments
GET /api/v1/admin/refunds
GET /api/v1/admin/users
GET /api/v1/admin/audit-logs
```

Metrics:

```text
Total users
Total organizers
Active events
Tickets sold
Gross revenue
Refund amount
Failed payments
Booking conversion
Top events
```

---

# 48. Phase 21 — Caching

Use Redis for:

```text
Event details
Popular events
Categories
Venue layouts
Availability snapshots
Rate limiting
Seat holds
```

Example:

```text
event:{eventId}
popular-events
venue:{venueId}
```

Use cache invalidation after writes.

Never allow stale cache to override booking correctness.

Database remains authoritative.

---

# 49. Phase 22 — Rate Limiting

Protect:

```text
/login
/register
/search
/seat-hold
/payment
/qr-validation
```

Example:

```text
10 login attempts / minute / IP
```

For distributed deployments use Redis-backed rate limiting.

---

# 50. Phase 23 — Observability

Add:

## Logs

Structured JSON logs:

```text
timestamp
traceId
userId
requestId
endpoint
status
duration
```

## Metrics

Prometheus:

```text
http_requests_total
http_request_duration
booking_success_total
booking_failure_total
payment_success_total
payment_failure_total
seat_hold_total
ticket_scan_total
```

## Dashboards

Grafana:

```text
API health
Latency
Error rate
Booking throughput
Payment success rate
Kafka lag
Redis health
Database connections
```

---

# 51. Phase 24 — Distributed Tracing

Add OpenTelemetry.

Trace:

```text
HTTP Request
   ↓
Booking Service
   ↓
PostgreSQL
   ↓
Kafka
   ↓
Ticket Service
   ↓
Notification Service
```

This becomes especially valuable once Kafka and multiple services are introduced.

---

# 52. Phase 25 — Testing Strategy

## Unit Tests

Test:

- Pricing
- Coupon calculation
- Booking state transitions
- Refund calculation
- Event validation
- Ticket validation

## Integration Tests

Use Testcontainers:

```text
PostgreSQL
Redis
Kafka
```

Test:

- Booking transaction
- Payment webhook
- Seat hold expiration
- Kafka consumer
- Ticket validation

## Concurrency Tests

Very important.

Example:

```text
100 threads
     ↓
same event
     ↓
same seat
```

Assert:

```text
successful bookings = 1
```

This should be one of your flagship tests.

---

# 53. Phase 26 — Docker

Create:

```text
Dockerfile
docker-compose.yml
```

Local stack:

```text
Spring Boot
PostgreSQL
Redis
Kafka
Zookeeper/Kafka-compatible setup
Prometheus
Grafana
```

Example architecture:

```text
docker compose
    |
    +-- api
    +-- postgres
    +-- redis
    +-- kafka
    +-- prometheus
    +-- grafana
```

---

# 54. Phase 27 — CI/CD

GitHub Actions:

```text
Push
 ↓
Compile
 ↓
Unit Tests
 ↓
Integration Tests
 ↓
Build Docker Image
 ↓
Security Scan
 ↓
Push Image
 ↓
Deploy
```

Add:

- Maven dependency cache
- Test reports
- Docker image tags
- Environment-based deployment

---

# 55. Phase 28 — Kubernetes

Kubernetes components:

```text
Deployment
Service
Ingress
ConfigMap
Secret
HorizontalPodAutoscaler
```

Architecture:

```text
Internet
   ↓
Ingress
   ↓
API Service
   ↓
Spring Boot Pods
   |
   +--- PostgreSQL
   +--- Redis
   +--- Kafka
```

For a portfolio project, managed cloud databases can be used instead of running PostgreSQL/Kafka inside Kubernetes.

---

# 56. API Versioning

Use:

```text
/api/v1/...
```

Do not expose internal service methods directly.

Use DTOs:

```text
Request DTO
    ↓
Controller
    ↓
Service
    ↓
Domain/Entity
    ↓
Repository
```

Never expose JPA entities directly from controllers.

---

# 57. Standard API Response

For success:

```json
{
  "success": true,
  "data": {},
  "message": "Booking created successfully",
  "timestamp": "2026-08-18T20:30:00Z",
  "traceId": "..."
}
```

For errors:

```json
{
  "success": false,
  "error": {
    "code": "SEAT_ALREADY_BOOKED",
    "message": "One or more selected seats are no longer available"
  },
  "timestamp": "2026-08-18T20:30:00Z",
  "traceId": "..."
}
```

---

# 58. Error Handling

Create:

```text
GlobalExceptionHandler
```

Custom exceptions:

```text
ResourceNotFoundException
ValidationException
UnauthorizedException
ForbiddenException
SeatUnavailableException
SeatHoldExpiredException
BookingException
PaymentException
DuplicateResourceException
IdempotencyConflictException
```

Business error codes:

```text
EVENT_NOT_FOUND
EVENT_NOT_BOOKABLE
SEAT_NOT_AVAILABLE
SEAT_HOLD_EXPIRED
BOOKING_NOT_FOUND
PAYMENT_FAILED
PAYMENT_ALREADY_PROCESSED
TICKET_ALREADY_USED
COUPON_EXPIRED
COUPON_LIMIT_REACHED
```

---

# 59. Important Business Rules

Document these before implementation.

## Booking

- User cannot book an expired event
- User cannot exceed ticket limit
- User cannot book blocked seats
- Held seats expire
- Payment timeout expires booking
- Cancelled events cannot be booked

## Payment

- Payment webhook must be idempotent
- Never trust frontend payment status
- Verify provider signature
- Never mark payment successful based only on frontend response

## Tickets

- One ticket per booking item
- Ticket must belong to event
- Cancelled/refunded ticket cannot enter
- Used ticket cannot be reused

## Organizer

- Organizer can only modify owned events
- Published events have restricted modifications

---

# 60. Critical Transaction Boundaries

Be deliberate with `@Transactional`.

Examples:

```java
@Transactional
public Booking createBooking(...) {
    ...
}
```

Within the transaction:

```text
Validate
Lock inventory
Create booking
Create booking items
Create payment record
Create outbox event
Commit
```

Do not make external HTTP payment calls while holding a long database transaction.

Better:

```text
DB transaction
    ↓
Create payment intent
    ↓
Commit
    ↓
External payment
    ↓
Webhook
    ↓
Short DB transaction
```

---

# 61. Booking Flow — Final Architecture

```text
                    USER
                     |
                     v
              Select Event
                     |
                     v
              Select Seats
                     |
                     v
              Seat Hold API
                     |
          +----------+----------+
          |                     |
      Redis Lock           PostgreSQL
          |                     |
          +----------+----------+
                     |
                     v
               Hold Created
                     |
                     v
                Checkout
                     |
                     v
              Create Booking
                     |
                     v
             Payment Gateway
                     |
                     v
                Webhook
                     |
                     v
             Verify Payment
                     |
                     v
          Booking Confirmation
                     |
              +------+------+
              |             |
              v             v
           Kafka         PostgreSQL
              |
       +------+------+ 
       |             |
       v             v
   Ticket Worker  Notification
       |             Worker
       v             |
    QR Ticket        Email
```

---

# 62. Seat Concurrency Architecture

This is the most important system-design component.

```text
Request A ─────┐
Request B ─────┼──> Seat Hold Service
Request C ─────┘
                    |
                    v
              Redis Atomic Lock
                    |
                    v
              PostgreSQL Lock
                    |
             +------+------+
             |             |
          AVAILABLE       HELD
             |             |
             v             v
           HOLD          REJECT
```

The database must ultimately guarantee correctness.

Redis should improve coordination and reduce contention, but should not be the sole source of booking truth.

---

# 63. Booking Sequence to Implement First

Do not build everything simultaneously.

First achieve this:

```text
Register
   ↓
Login
   ↓
Browse Event
   ↓
View Seats
   ↓
Hold Seat
   ↓
Create Booking
   ↓
Mock Payment
   ↓
Confirm Booking
   ↓
Generate Ticket
   ↓
Validate QR
```

Once this works end-to-end, add Kafka, Redis improvements, real payments, notifications, search, analytics, and Kubernetes.

---

# 64. Development Order

Recommended order:

```text
Phase 0  Foundation
   ↓
Phase 1  Authentication
   ↓
Phase 2  Users
   ↓
Phase 3  Venues
   ↓
Phase 4  Events
   ↓
Phase 5  Inventory
   ↓
Phase 6  Seat Holds
   ↓
Phase 7  Booking
   ↓
Phase 8  Concurrency
   ↓
Phase 9  Payment
   ↓
Phase 10 Idempotency
   ↓
Phase 11 Outbox
   ↓
Phase 12 Kafka
   ↓
Phase 13 Tickets
   ↓
Phase 14 Check-in
   ↓
Phase 15 Notifications
   ↓
Phase 16 Search
   ↓
Phase 17 Coupons
   ↓
Phase 18 Refunds
   ↓
Phase 19 Reviews
   ↓
Phase 20 Admin
   ↓
Phase 21 Caching
   ↓
Phase 22 Rate Limiting
   ↓
Phase 23 Observability
   ↓
Phase 24 Tracing
   ↓
Phase 25 Testing
   ↓
Phase 26 Docker
   ↓
Phase 27 CI/CD
   ↓
Phase 28 Kubernetes
```

---

# 65. Git Branch Strategy

Use:

```text
main
develop
feature/auth
feature/users
feature/events
feature/venues
feature/inventory
feature/booking
feature/payment
feature/ticket
feature/notification
feature/kafka
feature/search
feature/admin
feature/observability
```

Commit examples:

```text
feat(auth): implement JWT authentication
feat(event): add event publishing
feat(inventory): implement event seat inventory
feat(booking): implement booking workflow
feat(booking): add optimistic locking
feat(payment): add payment webhook handling
feat(ticket): generate QR tickets
feat(notification): add async email notifications
```

---

# 66. What Not to Do

Avoid:

```text
❌ Microservices from day one
❌ One giant service class
❌ Controllers containing business logic
❌ Exposing JPA entities directly
❌ Storing passwords directly
❌ Trusting frontend payment success
❌ Using Redis as the only booking database
❌ Holding DB transactions during external API calls
❌ Hard deleting financial records
❌ No idempotency
❌ No concurrency testing
❌ Adding Kafka before understanding transactions
❌ Adding Kubernetes before the application works locally
```

---

# 67. Definition of Done

The project should not be considered complete merely because CRUD APIs work.

Final backend should demonstrate:

- Secure authentication
- RBAC
- REST API design
- PostgreSQL schema design
- JPA/Hibernate
- Transactions
- Optimistic/pessimistic locking
- Concurrent seat booking protection
- Redis
- Idempotency
- Transactional outbox
- Kafka
- Async processing
- Payment integration
- Webhook processing
- Ticket generation
- QR validation
- Notifications
- Search
- Rate limiting
- Caching
- Audit logging
- Unit testing
- Integration testing
- Concurrency testing
- Docker
- CI/CD
- Monitoring
- Kubernetes readiness

---

# 68. First Milestone

Start with only these modules:

```text
common
auth
user
venue
event
inventory
```

Database:

```text
users
roles
user_roles
venues
venue_sections
seats
events
ticket_types
event_seats
```

First successful flow:

```text
Organizer
   ↓
Create Venue
   ↓
Create Sections
   ↓
Create Seats
   ↓
Create Event
   ↓
Publish Event
   ↓
Customer
   ↓
Browse Event
   ↓
View Seat Map
```

Do not start payment/Kafka/Kubernetes yet.

---

# 69. Second Milestone

Add:

```text
inventory
seat_holds
booking
```

Then achieve:

```text
Customer
   ↓
Select seats
   ↓
Hold for 10 minutes
   ↓
Create booking
```

Then run concurrency tests.

---

# 70. Third Milestone

Add:

```text
payment
idempotency
outbox
ticket
```

Achieve:

```text
Seat Hold
   ↓
Booking
   ↓
Payment
   ↓
Confirmation
   ↓
Ticket
```

---

# 71. Fourth Milestone

Add:

```text
Kafka
notifications
refunds
coupons
check-in
```

---

# 72. Fifth Milestone

Add:

```text
Redis caching
search
rate limiting
audit
metrics
tracing
```

---

# 73. Final Portfolio Architecture

The final architecture should be explainable as:

```text
                        CLIENT
                           |
                           v
                    LOAD BALANCER
                           |
                           v
                   SPRING BOOT API
                           |
      +--------------------+--------------------+
      |                    |                    |
      v                    v                    v
 PostgreSQL              Redis                Kafka
      |                    |                    |
      |                    |          +---------+---------+
      |                    |          |         |         |
      |                    |          v         v         v
      |                    |      Payment   Ticket    Notification
      |                    |       Worker   Worker      Worker
      |                    |
      |                    +---- Cache
      |                    +---- Seat Hold
      |                    +---- Rate Limit
      |
      +---- Users
      +---- Events
      +---- Venues
      +---- Inventory
      +---- Bookings
      +---- Payments
      +---- Tickets
      +---- Audit
      |
      v
   Outbox
      |
      v
    Kafka
      |
      v
Async Consumers

Observability:
Spring Actuator
      +
Prometheus
      +
Grafana
      +
OpenTelemetry
```

---

# 74. The Main Engineering Story

When presenting this project in an interview, focus on the problems rather than saying:

> "I built an event booking CRUD application."

Instead explain:

> "I designed a scalable event ticketing platform where seat inventory is event-specific and protected against concurrent booking. I used transactional database operations, optimistic/pessimistic locking where appropriate, Redis for temporary seat holds and caching, idempotency for payment/booking retries, and a transactional outbox with Kafka for reliable asynchronous processing. Ticket generation, notifications, and other non-critical operations are processed asynchronously."

That is the engineering story this project should be built around.

---

# 75. Immediate Next Step

Start only with:

```text
1. Create IntelliJ Maven project
2. Configure Java 21
3. Configure PostgreSQL
4. Add Flyway
5. Create common package
6. Create auth module
7. Create user module
8. Create initial database migration
9. Implement registration
10. Implement login/JWT
11. Add Swagger
12. Add global exception handling
13. Write tests
```

After authentication is stable, move to:

```text
Venue → Event → Inventory → Seat Hold → Booking
```

The **seat-hold + booking + concurrency** subsystem should be treated as the core engineering challenge of the project.
