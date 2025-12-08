# TestController API Documentation

## Tổng quan
TestController cung cấp các endpoints để test validation thời gian và các scheduler tự động cho booking (choreographer + dancer).

**Base URL:** `/api/test`

**Lưu ý:** Không cần authentication để sử dụng các endpoints này.

---

## Format thời gian
Tất cả thời gian input sử dụng format: **`"dd-MM-yyyy HH:mm:ss"`** (giờ Việt Nam)

**Ví dụ:** `"25-12-2024 14:30:00"` = 14:30 ngày 25/12/2024 (giờ VN)

**Lưu ý:** 
- `scheduledTime` (LocalDateTime): Lưu trực tiếp giờ VN
- `bookingDate`, `activatedAt`, `updatedAt` (Instant): Tự động convert VN time → UTC trước khi lưu

---

## 1. SET THỜI GIAN CHO BOOKING

### 1.1. Set bookingDate - Test auto-cancel PENDING sau 12h
**Endpoint:** `POST /api/test/booking/{bookingId}/set-booking-date`

**Mục đích:** Test auto-cancel PENDING sau 12h (Choreographer + Dancer)

**Request Body:**
```json
{
  "dateTime": "25-12-2024 10:00:00"
}
```

**Test case:**
- Set `bookingDate` = 13 giờ trước (VN time)
- Gọi `POST /api/test/scheduler/auto-cancel`
- Kết quả: Booking → `BOOKING_CANCELLED` + refund

**Response:**
```json
{
  "message": "Đã set bookingDate thành công...",
  "booking": { ... }
}
```

---

### 1.2. Set activatedAt - Test dancer auto-inactivate ACTIVATE sau 18h
**Endpoint:** `POST /api/test/booking/{bookingId}/set-activated-at`

**Mục đích:** Test dancer auto-inactivate ACTIVATE sau 18h (Dancer)

**Request Body:**
```json
{
  "dateTime": "25-12-2024 10:00:00"
}
```

**Test case:**
- Set `activatedAt` = 19 giờ trước (VN time)
- Gọi `POST /api/test/scheduler/dancer-auto-inactivate`
- Kết quả: Booking → `BOOKING_INACTIVATE` + refund

**Response:**
```json
{
  "message": "Đã set activatedAt thành công...",
  "booking": { ... }
}
```

---

### 1.3. Set updatedAt - Test dancer auto-complete WORK_DONE sau 12h
**Endpoint:** `POST /api/test/booking/{bookingId}/set-updated-at`

**Mục đích:** Test dancer auto-complete WORK_DONE sau 12h (Dancer)

**Request Body:**
```json
{
  "dateTime": "25-12-2024 10:00:00"
}
```

**Test case:**
- Set `updatedAt` = 13 giờ trước (VN time)
- Booking status = `BOOKING_WORK_DONE`
- Gọi `POST /api/test/scheduler/dancer-auto-complete`
- Kết quả: Booking → `BOOKING_COMPLETE`

**Response:**
```json
{
  "message": "Đã set updatedAt thành công...",
  "booking": { ... }
}
```

---

## 2. SET THỜI GIAN CHO SESSION

### 2.1. Set scheduledTime - Test validation 48h, check-in, session auto-status
**Endpoint:** `POST /api/test/session/{sessionId}/set-scheduled-time`

**Mục đích:** Test validation 48h, check-in validation, session auto-status (Choreographer)

**Request Body:**
```json
{
  "dateTime": "25-12-2024 14:00:00"
}
```

**Test cases:**

1. **Validation 48h khi accept booking:**
   - Set `scheduledTime` = 47 giờ nữa
   - Accept booking → Lỗi `TRAINING_SESSION_TOO_SOON`

2. **Check-in validation:**
   - Set `scheduledTime` = 2 giờ nữa
   - Check-in ngay → Lỗi `CHECK_IN_TIME_INVALID` (chỉ cho phép ±30 phút)

3. **Session auto-status:**
   - Set `scheduledTime` = 1 giờ trước
   - Gọi API lấy schedule → Session status = `SESSION_ABSENT` hoặc `SESSION_STARTED`

**Response:**
```json
{
  "message": "Đã set scheduledTime thành công...",
  "session": { ... }
}
```

---

## 3. TRIGGER SCHEDULERS

### 3.1. Trigger auto-cancel scheduler
**Endpoint:** `POST /api/test/scheduler/auto-cancel`

**Mục đích:** Test auto-cancel PENDING sau 12h (Choreographer + Dancer)

**Test case:**
1. Set `bookingDate` = 13 giờ trước
2. Gọi endpoint này
3. Kết quả: Bookings PENDING quá 12h → `BOOKING_CANCELLED` + refund

**Response:**
```json
{
  "message": "Đã trigger auto-cancel scheduler...",
  "count": 2,
  "affectedIds": [1, 2]
}
```

---

### 3.2. Trigger reminder scheduler (choreographer)
**Endpoint:** `POST /api/test/scheduler/choreographer-reminder`

**Mục đích:** Test nhắc nhở trước session (24h, 12h, 6h, 1h) - Choreographer

**Test case:**
1. Set `scheduledTime` = 6 giờ nữa
2. Gọi endpoint này
3. Kết quả: Gửi notification cho customer và choreographer

**Response:**
```json
{
  "message": "Đã trigger choreographer reminder scheduler..."
}
```

---

### 3.3. Trigger dancer auto-inactivate scheduler
**Endpoint:** `POST /api/test/scheduler/dancer-auto-inactivate`

**Mục đích:** Test dancer auto-inactivate ACTIVATE sau 18h - Dancer

**Test case:**
1. Set `activatedAt` = 19 giờ trước
2. Booking status = `BOOKING_ACTIVATE`
3. Gọi endpoint này
4. Kết quả: Booking → `BOOKING_INACTIVATE` + refund

**Response:**
```json
{
  "message": "Đã trigger dancer auto-inactivate scheduler..."
}
```

---

### 3.4. Trigger dancer auto-complete scheduler
**Endpoint:** `POST /api/test/scheduler/dancer-auto-complete`

**Mục đích:** Test dancer auto-complete WORK_DONE sau 12h - Dancer

**Test case:**
1. Set `updatedAt` = 13 giờ trước
2. Booking status = `BOOKING_WORK_DONE`
3. Gọi endpoint này
4. Kết quả: Booking → `BOOKING_COMPLETE`

**Response:**
```json
{
  "message": "Đã trigger dancer auto-complete scheduler..."
}
```

---

## 4. TẠO DỮ LIỆU MẪU

### 4.1. Tạo choreographer booking mẫu
**Endpoint:** `POST /api/test/create-choreographer-booking`

**Mục đích:** Tạo booking mẫu để test - Choreographer

**Request Body:**
```json
{
  "choreographerId": 1,
  "scheduledTime": "27-12-2024 14:00:00",
  "durationMinutes": 60
}
```

**Response:**
```json
{
  "message": "Đã tạo choreographer booking mẫu thành công. Booking ID: 123",
  "booking": { ... }
}
```

---

### 4.2. Tạo dancer booking mẫu
**Endpoint:** `POST /api/test/create-dancer-booking`

**Mục đích:** Tạo booking mẫu để test - Dancer

**Request Body:**
```json
{
  "dancerId": 1,
  "startTime": "27-12-2024 14:00:00",
  "endTime": "27-12-2024 16:00:00"
}
```

**Response:**
```json
{
  "message": "Đã tạo dancer booking mẫu thành công. Booking ID: 124",
  "booking": { ... }
}
```

---

## 5. XEM THÔNG TIN

### 5.1. Get booking info
**Endpoint:** `GET /api/test/booking/{bookingId}`

**Mục đích:** Xem thông tin booking sau khi test

**Response:**
```json
{
  "message": "Thông tin booking ID: 123",
  "booking": { ... }
}
```

---

### 5.2. Get session info
**Endpoint:** `GET /api/test/session/{sessionId}`

**Mục đích:** Xem thông tin session sau khi test

**Response:**
```json
{
  "message": "Thông tin session ID: 456",
  "session": { ... }
}
```

---

## CÁC TEST CASE UNHAPPY CASES

### Test Case 1: Auto-cancel PENDING sau 12h
1. Tạo booking PENDING
2. `POST /api/test/booking/{id}/set-booking-date` với `dateTime` = 13 giờ trước
3. `POST /api/test/scheduler/auto-cancel`
4. Kiểm tra: Booking → `BOOKING_CANCELLED` + refund

### Test Case 2: Validation 48h khi tạo booking
1. Tạo booking với `scheduledTime` = 47 giờ nữa
2. Kết quả: Lỗi `TRAINING_SESSION_TOO_SOON`

### Test Case 3: Validation 48h khi accept booking
1. Tạo booking PENDING
2. `POST /api/test/session/{id}/set-scheduled-time` với `dateTime` = 47 giờ nữa
3. Accept booking
4. Kết quả: Lỗi `TRAINING_SESSION_TOO_SOON`

### Test Case 4: Check-in quá sớm/muộn
1. `POST /api/test/session/{id}/set-scheduled-time` với `dateTime` = 2 giờ nữa
2. Check-in ngay
3. Kết quả: Lỗi `CHECK_IN_TIME_INVALID`

### Test Case 5: Session auto-status
1. `POST /api/test/session/{id}/set-scheduled-time` với `dateTime` = 1 giờ trước
2. Gọi API lấy schedule
3. Kết quả: Session status = `SESSION_ABSENT` hoặc `SESSION_STARTED`

### Test Case 6: Dancer auto-inactivate
1. Tạo dancer booking, accept → `ACTIVATE`
2. `POST /api/test/booking/{id}/set-activated-at` với `dateTime` = 19 giờ trước
3. `POST /api/test/scheduler/dancer-auto-inactivate`
4. Kết quả: Booking → `BOOKING_INACTIVATE` + refund

### Test Case 7: Dancer auto-complete
1. Tạo dancer booking, set status = `WORK_DONE`
2. `POST /api/test/booking/{id}/set-updated-at` với `dateTime` = 13 giờ trước
3. `POST /api/test/scheduler/dancer-auto-complete`
4. Kết quả: Booking → `BOOKING_COMPLETE`

### Test Case 8: Nhắc nhở trước session
1. Tạo choreographer booking, accept → `ACTIVATE`
2. `POST /api/test/session/{id}/set-scheduled-time` với `dateTime` = 6 giờ nữa
3. `POST /api/test/scheduler/choreographer-reminder`
4. Kết quả: Gửi notification cho customer và choreographer

---

## Lưu ý

1. Tất cả thời gian được convert tự động từ VN time → UTC cho các field `Instant`
2. Scheduler sẽ chạy ngay lập tức khi trigger, không cần đợi
3. Dữ liệu được set trực tiếp vào database
4. Có thể theo dõi thay đổi trong database sau khi trigger scheduler

