# Dokumentasi API Futsal (PHP + MySQL)

## Ringkasan
Backend ini menggunakan PHP native + MySQL (`mysqli`) dan komunikasi JSON untuk Android Studio.

## File Inti
- SQL database: `sewa_lapangan_futsal.sql`
- Koneksi DB: `koneksi.php`
- Helper response JSON: `api_utils.php`
- Halaman test endpoint: `index.php`

## Base URL Contoh
`http://localhost/freddyfazbear/`

## Format Response Umum
```json
{
  "success": true,
  "message": "Pesan",
  "data": {}
}
```

## Endpoint Tersedia

### 1) Auth
- `POST Login.php`

Body minimal:
```json
{ "email": "budi@futsal.test" }
```
Opsional:
```json
{ "email": "budi@futsal.test", "name": "Budi Santoso" }
```

### 2) Bookings (CRUD)
- `GET ListBookings.php`
- `GET DetailBookings.php?booking_id=1`
- `POST TambahBookings.php`
- `POST/PUT EditBookings.php`
- `POST/DELETE HapusBookings.php`

Contoh tambah booking:
```json
{
  "user_id": 2,
  "slot_id": 2,
  "play_date": "2026-04-01"
}
```

### 3) Fields (CRUD admin master)
- `GET ListFields.php`
- `GET DetailFields.php?field_id=1`
- `POST TambahFields.php`
- `POST/PUT EditFields.php`
- `POST/DELETE HapusFields.php`

Contoh tambah field:
```json
{
  "name": "Lapangan C",
  "type": "Rumput Sintetis",
  "location": "Gedung Barat",
  "price_per_hour": 200000,
  "is_active": 1
}
```

### 4) Timeslots (CRUD admin master)
- `GET ListTimeslots.php`
- `GET DetailTimeslots.php?slot_id=1`
- `POST TambahTimeslots.php`
- `POST/PUT EditTimeslots.php`
- `POST/DELETE HapusTimeslots.php`

Contoh tambah timeslot:
```json
{
  "field_id": 1,
  "date": "2026-04-02",
  "start_time": "18:00:00",
  "end_time": "19:00:00",
  "status": "available"
}
```

### 5) Payments (CRUD admin master)
- `GET ListPayments.php`
- `GET DetailPayments.php?payment_id=1`
- `POST TambahPayments.php`
- `POST/PUT EditPayments.php`
- `POST/DELETE HapusPayments.php`

Contoh tambah payment:
```json
{
  "booking_id": 1,
  "method": "transfer",
  "amount": 150000,
  "status": "success",
  "paid_at": "2026-03-30 10:05:00"
}
```

### 6) Reviews (CRUD admin master)
- `GET ListReviews.php`
- `GET DetailReviews.php?review_id=1`
- `POST TambahReviews.php`
- `POST/PUT EditReviews.php`
- `POST/DELETE HapusReviews.php`

Contoh tambah review:
```json
{
  "user_id": 2,
  "field_id": 1,
  "rating": 5,
  "comment": "Sangat bagus"
}
```

## Struktur Database

### users
- `user_id` (PK)
- `name`
- `email` (unique)
- `phone`
- `role`

### fields
- `field_id` (PK)
- `name`
- `type`
- `location`
- `price_per_hour`
- `is_active`

### timeslots
- `slot_id` (PK)
- `field_id` (FK -> fields)
- `date`, `start_time`, `end_time`
- `status`
- unique (`field_id`,`date`,`start_time`,`end_time`)

### bookings
- `booking_id` (PK)
- `user_id` (FK -> users)
- `field_id` (FK -> fields)
- `slot_id` (FK -> timeslots, unique)
- `booking_date`, `play_date`
- `total_price`
- `payment_status`, `booking_status`

### payments
- `payment_id` (PK)
- `booking_id` (FK -> bookings, unique)
- `method`, `amount`, `status`, `paid_at`

### reviews
- `review_id` (PK)
- `user_id` (FK -> users)
- `field_id` (FK -> fields)
- `rating` (1..5)
- `comment`

## Data Awal di SQL
- Users: 3 data (Admin, Budi, Sinta)
- Fields: 2 data (Lapangan A, B)
- Timeslots: 3 data
- Bookings: 2 data
- Payments: 2 data
- Reviews: 2 data

## Catatan untuk AI Selanjutnya
- Semua endpoint pakai JSON dan helper yang sama (`api_utils.php`).
- `users` tidak dibuat CRUD endpoint, hanya `Login.php`.
- `index.php` sudah memuat menu test semua endpoint.
- Jika menambah endpoint baru, cukup ikuti pola `List/Detail/Tambah/Edit/HapusNamaTabel.php`.
