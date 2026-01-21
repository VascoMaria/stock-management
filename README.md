# 📦 Stock Management Application

This is a **personal project** developed by initiative and interest in building a complete **Stock Management System**, covering both **backend and frontend**, with real-world features such as alerts, client ranking, financial dashboards, and product history tracking.

The goal of this project was to design a **practical, functional, and scalable system** similar to what could be used in a real company environment.

---

## 🧠 Project Overview

The application is divided into **two main parts**:

### 🔹 Backend
📁 **Folder:** `stock`  
- Developed in **Java**
- Uses **Spring Boot** and **MongoDB**
- Exposes a REST API consumed by the frontend
- Handles business logic, data persistence, alerts, and statistics

### 🔹 Frontend
📁 **Folder:** `StockManagementApp`  
- Developed using **HTML, CSS, and JavaScript**
- Communicates with the backend via **Axios**
- Provides a modern, interactive, and responsive user interface
- Includes dashboards, modals, charts, and dynamic components

---

## 🚀 Technologies Used

### Backend
- Java
- Spring Boot
- MongoDB
- REST API
- Email service (automatic alerts)

### Frontend
- HTML5
- CSS3
- JavaScript
- Axios
- Chart.js
- Font Awesome

---

## 🔐 Authentication
- Login system to control access to the application

---

## 📦 Product Management

Each product supports advanced configuration and tracking, including:

- Name
- Nickname
- Serial number
- Quantity in stock
- Minimum quantity
- Automatic low-stock alerts (email)
- Value per unit
- Unit of measure
- Associated company
- Multiple product images
- Full operation history (entries and exits)

---

## 📉 Automatic Stock Alerts

- The system **automatically sends emails** when a product's quantity drops below the defined minimum
- Helps prevent stock shortages and improves inventory control

---

## 🧾 Product History

- Every operation performed on a product is recorded
- Full history can be reviewed at any time
- Improves traceability and auditing

---

## 👥 Client Management

Each client has:

- Name
- Email
- Optional NIF
- Optional phone number
- Budget
- Expenses
- Earnings
- Financial goal
- List of purchased products
- Sales history

---

## 🏆 Client Ranking System

- Tracks which clients buy the most
- Displays a **Top 3 ranking (podium view)**
- Ranking based on total purchase value
- Interactive UI with hover details

---

## 📊 Financial Dashboard

- Interactive chart displaying:
  - Budget
  - Expenses
  - Earnings
  - Goal
- Dynamic updates
- Clean and modern visual design

---

## ✉️ Email Cart / Sold Products View

- Floating email/cart interface
- Displays products sent via email
- Shows:
  - Product image
  - Quantity
  - Unit
  - Value
- Automatic total calculation
- Ability to remove items dynamically

---

## ▶️ Running the Project

### 🔹 Start Script
📄 **File:** `scriptAPP.vbs`

- This script is used to **start and run the project**
- Automatically launches the required components
- Recommended way to run the application locally

---

## 📁 Project Structure

```
.
├── StockManagementApp   # Frontend (HTML, CSS, JavaScript)
├── stock                # Backend (Java, Spring Boot, MongoDB)
├── scriptAPP.vbs        # Script to start/run the project
├── .gitignore
├── .gitattributes
```
---

## 🎯 Project Status

🟢 Actively developed  
New features and improvements may be added over time.

---

## 👨‍💻 Author

Developed by **Vasco Maria**  
Personal project focused on **Full Stack Development**, system design, and real-world application logic.

---

## 📄 License

This project is intended for **personal and demonstrational use**.
