# Classroom Companion Bot 🚀

AI-powered Telegram bot for assignment management between Teachers and Students.

## Features

### Teacher Features 👨‍🏫
- Register as teacher
- Add students
- Create assignments
- View assignments
- View students
- Give feedback
- Receive reminder updates

### Student Features 👨‍🎓
- Register as student
- View assignments
- Submit homework progress
- Receive reminders
- View feedback

### Web UI 🌐
- Teacher dashboard
- Student dashboard
- Assignment status tracking

---

# Tech Stack

- Java
- Spring Boot
- PostgreSQL
- Thymeleaf
- Telegram Bot API
- Maven

---

# Architecture

Telegram Bot
→ Controller Layer
→ Service Layer
→ Repository Layer
→ PostgreSQL Database

Teacher/Student Web UI
→ Spring Boot
→ Thymeleaf Templates

---

# Database

PostgreSQL is used for persistent storage.

Main entities:
- User
- Assignment

---

# Reminder System

Spring Scheduler sends automatic reminders for pending assignments.

---

# AI Integration

AI tutor flow architecture implemented using service-based integration.

Fallback responses are used due API quota limitations.

---

# Setup Instructions

## 1. Clone Repository

```bash
git clone (https://github.com/kanithiudaykumar324-arch/classroom-companion.git)
