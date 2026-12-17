# SharedOffice – Shared Office Space Booking Application

**Module:** MAL2017 Software Engineering 2  
**Assessment:** Assessment 2 – Implementation  
**Student:** Yeoh Ze Ling (BSCS2609126)  
**Language:** Java  
**IDE:** Android Studio  

---

## Demonstration Video

[![Watch the Demo Video](https://img.youtube.com/vi/rxlxKuT6Iss/0.jpg)](https://youtu.be/rxlxKuT6Iss)

**YouTube Link:** https://youtu.be/rxlxKuT6Iss 

---

## Project Overview

SharedOffice is an Android application for managing bookings in a shared office space with five meeting rooms and two seminar rooms. The application supports two roles:

- **Manager:** view all rooms and their Vacant/Booked status, book a room for themselves or another user, cancel active bookings, and approve or reject employee booking and cancellation requests.
- **Employee:** filter rooms available for a selected date and time, submit booking requests, view their own bookings, and request cancellation.

The application enforces role-based access after login and prevents overlapping bookings.

---

## Key Features

### Manager
- View all seven rooms with Vacant/Booked status
- Book a meeting room or seminar room for a specific date and time
- Book on behalf of themselves or another user
- Cancel active bookings
- Review, approve or reject employee booking and cancellation requests
- Delete processed requests

### Employee
- Filter available rooms by date, start time and end time
- Submit booking requests
- View personal bookings and their status
- Request cancellation of their own bookings

### Additional
- Role-based authentication and routing
- Overlapping booking prevention
- Local SQLite CRUD operations
- REST API CRUD demonstration using the COMP2000 API
- DatePicker and TimePicker dialogs
- Confirmation dialogs for destructive actions
- Responsive layout for portrait, landscape and larger screens

---

## Default Test Accounts

| Role | Username | Password |
|---|---|---|
| Manager | `manager1` | `123456` |
| Employee | `employee1` | `123456` |

---

## Technology Stack

- **Language:** Java
- **Platform:** Android Studio
- **Local Storage:** SQLite (`SQLiteOpenHelper`)
- **Session Storage:** SharedPreferences
- **Networking:** Volley
- **REST API:** COMP2000 Coursework API
- **API Base URL:** `http://10.240.72.28/comp2000/coursework/`

---

## Project Structure

```text
app/src/main/java/com/example/sharedoffice/
├── activities/
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── EmployeeHomeActivity.java
│   └── ManagerDashboardActivity.java
├── api/
│   ├── ApiClient.java
│   ├── ApiConstants.java
│   ├── ApiService.java
│   └── CourseworkApiService.java
├── database/
│   ├── DatabaseHelper.java
│   └── LocalDatabase.java
└── utils/
    └── SessionManager.java
