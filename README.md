# E-Ticketing Application

**E-Ticketing** is a Java-based console application designed to manage electronic ticketing operations such as event creation, ticket booking, client management, and sales reporting.  
It provides a simple text-based interface and supports data persistence and auditing using CSV files and Docker containerization.

---

## Overview

The application simulates an **electronic ticketing system** where both clients and organizers/administrators can interact with event data.  
Main functionalities include:
- User registration and authentication
- Managing users (clients and organizers/admins)
- Creating, updating, and deleting events
- Booking and canceling tickets
- Generating sales reports
- Managing payments and event locations
- Tracking ticket availability
- Tracking user actions via an audit log
- Running the environment using **Docker Compose**

The project follows a modular structure with dedicated classes for events, clients, organizers, payments, and system services.

---

## Available Actions
--- E-TICKETING MENU ---
1. Register client
2. Authenticate client
3. Add new event
4. List all events
5. Search event
6. Book ticket
7. Cancel reservation
8. Check available tickets
9. Generate sales report
10. Update event
11. Delete event
12. Display clients from database
13. Update client in database
14. Delete client from database
15. Add event to database
16. List events from database
17. Update event in database
18. Delete event from database
19. Display payments from database
20. Display canceled payments from database
21. Add location to database
22. Display locations from database
23. Display events by location
24. Display tickets from database
25. Exit

---

## Technologies Used

- **Java 21**
- **Docker & Docker Compose**
- **CSV File Storage** for persistent data
- **IntelliJ IDEA**
