# Simple Online Examination System

A modern, responsive Online Examination System built as a college micro-project. It features a Java-based REST backend (no external dependencies, pure JDK `HttpServer`) and a rich HTML/CSS/JS frontend.

## Features
- **Frontend**: Responsive UI, Dark/Light Mode, Glassmorphism, Timer, Confetti effect.
- **Backend**: Pure Java HTTP Server (No Tomcat or Spring needed). Stores data in memory (ArrayLists).
- **Database (Optional)**: Provided `schema.sql` for PostgreSQL if you plan to extend the backend to DB later.

## Project Structure
```
online-examination-system/
├── backend/
│   ├── src/          # Java Backend Code
│   ├── run.bat       # Windows Run Script
│   └── run.sh        # Linux/Mac Run Script
├── frontend/
│   ├── index.html    # Login Interface
│   ├── exam.html     # Assessment Interface
│   ├── result.html   # Final Score Interface
│   ├── style.css     # UI Styling
│   └── app.js        # Logic and API integration
└── database/
    └── schema.sql    # PostgreSQL Schema Scripts
```

## How to Run locally

### 1. Start the Backend
The Java backend needs to be compiled and executed on port `8080`.
Make sure you have JDK 18+ installed (`java` and `javac` available in your command line).

**For Windows Users:**
1. Navigate to the `backend` folder via Command Prompt or File Explorer.
2. Double-click or run `run.bat`.

**For Linux/Mac Users:**
1. Open Terminal and navigate to the `backend` folder.
2. Run `chmod +x run.sh` and execute `./run.sh`.

The server will start successfully at `http://localhost:8080`.

### 2. Open the Frontend
Since the frontend uses basic API calls (`fetch`), you don't even need a web server to run it. 
Simply navigate to the `frontend` folder and double-click `index.html` to open it in your browser.

- Enter any Student ID and Name (e.g., ID: "S101", Name: "John").
- Enjoy the Exam!

## Optional Database
If you wish to use PostgreSQL instead of ArrayLists in the future:
1. Create a DB in Postgres: `CREATE DATABASE online_exam;`
2. Run `database/schema.sql` to generate tables and sample questions.
3. Update `ExamManager.java` to use JDBC.
