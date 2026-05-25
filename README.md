# Task 4: Hotel Reservation System (GUI) — CodeAlpha Internship

## How to Compile
```bash
javac -d bin src/Room.java src/Reservation.java src/HotelReservationGUI.java
```

## How to Run
```bash
cd bin
java HotelReservationGUI
```
> Requires Java 17+ and a desktop environment (Swing / AWT).

---

## Features

### 📊 Dashboard
- Live stat cards: Available Rooms, Occupied Rooms, Revenue Collected, Total Bookings
- Custom-drawn **pie chart** showing room availability breakdown
- Room category summary table (Standard / Deluxe / Suite)
- Auto-refreshes when you switch to the tab

### 🔍 Search Rooms
- Filter by **check-in date**, **check-out date**, and **category**
- Conflict-aware: hides rooms already booked for overlapping dates
- Click any result row → **"Book Selected Room"** pre-fills the booking form

### 📅 Book a Room
- Full guest form: name, email, phone, guest count, dates, category
- **"Find Room"** auto-assigns the best available room
- Live **booking receipt** preview on the right (text area updates instantly)
- Payment dialog: Pay Now or Pay Later
- 10% tax automatically calculated

### 🎫 My Booking
- Look up any booking by ID (e.g. `BK1001`)
- Displays full formatted receipt with all details

### 🗂 Manage Bookings (Staff View)
- Table of all bookings with **colour-coded rows**:
  - 🟢 Confirmed (default), 🔵 Checked-In, 🔴 Cancelled, grey Checked-Out
- Action buttons: **Check-In**, **Check-Out**, **Pay**, **Cancel**
- Cancel includes 80% refund policy notice
- Check-Out enforces payment before release

### 🏠 Room Status Map
- Visual grid card for every room showing status, category, price
- Colour coded: green = available, red = occupied, gold = maintenance

---

## Room Inventory
| Category | Rooms | Floor | Capacity | Price/Night |
|---|---|---|---|---|
| Standard | 101–110 (10 rooms) | 1 | 2 guests | $79.99 |
| Deluxe   | 201–208 (8 rooms)  | 2 | 3 guests | $149.99 |
| Suite    | 301–305 (5 rooms)  | 3 | 4 guests | $299.99 |

Room 103 starts in Maintenance for realism.

---

## Persistence
All bookings are saved to `hotel_bookings.csv` when the app closes (Save & Exit button
or window close). They are loaded automatically on next startup.

---

## Files
```
src/
  Room.java                — Room entity (category, status, price, capacity)
  Reservation.java         — Booking entity with receipt generation and P&L
  HotelReservationGUI.java — Full Swing GUI (6 panels, dark theme, tables, charts)
bin/
  (compiled .class files)
```

---

## GitHub Repository Name (CodeAlpha requirement)
`CodeAlpha_HotelReservationSystem`
