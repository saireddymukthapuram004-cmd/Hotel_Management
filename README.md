\# Hotel Management System



A full-stack application to manage rooms, bookings, customers and payments.



\## Features

\- Register and login with JWT authentication

\- Live room availability for Single, Double, Deluxe and Suite

\- Three-step booking: room, customer details, payment

\- Price calculated from nights and rooms

\- Payment tracking: confirmed or pending (simulated, no payment gateway)

\- Customer search by name, email or mobile

\- Check-out that frees the room



\## Tech Stack

\- Backend: Java 17, Spring Boot, Spring Security, Spring Data JPA

\- Frontend: React, Vite

\- Database: MySQL



\## Run

1\. Create the `hotel\_management` database and add `secret.properties`

2\. Backend: `cd backend \&\& ./mvnw spring-boot:run`

3\. Frontend: `cd frontend \&\& npm install \&\& npm run dev`

4\. Open http://localhost:5173

