# Mini CRM Android App

This is a mobile CRM application built with Kotlin and XML for Android. Users can log in, manage customers, track their orders, and sync data between offline local storage (Room SQLite) and online cloud storage (Firebase Firestore).

---

## Features

- **User Authentication** with Firebase Email/Password sign-up and login.
- **Customer List** displayed using RecyclerView.
- **Add/Edit Customer** with a detailed form.
- **Customer Details** screen showing customer info and related orders.
- **Order Management** supporting add, edit, delete.
- **Offline Support** using local Room database.
- **Two-way Sync** between local Room database and Firebase Firestore.
- **REST API Integration** to fetch random company data and add as new customers.

---

## Database Design

**Local (Room SQLite):**

- Customers Table:
  - id (Primary Key)
  - name
  - email
  - phone
  - company
  - created_at

- Orders Table:
  - id (Primary Key)
  - customer_id (Foreign Key)
  - order_title
  - order_amount
  - order_date

- Relationship: One Customer → Many Orders

**Cloud (Firebase Firestore):**

- Stores all customers and orders.
- Keeps data synchronized with local Room database.

---

## Installation and Setup

1. Clone the repository:

