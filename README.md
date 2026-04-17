# Online Voting System

## Introduction
This is a comprehensive Java Swing-based desktop application designed for conducting secure online voting for elections, surveys, or polls. It features a complete end-to-end voting process including voter registration, secure authentication, voting enforcement, an administration panel, and real-time result visualization.

## Key Features
- **Voter Registration & Authentication:** Secure login using a unique Voter ID and Password.
- **Strict One-Vote Enforcement:** Ensures each voter can only cast their vote once.
- **Live Email Confirmations:** Automatically sends a confirmation email to the voter upon successfully casting a vote.
- **Hidden Admin Dashboard:** Silently access the admin panel via the standard login screen to manage the election without normal users knowing.
  - Create, Update, and Delete Voting Panels.
  - Create, Update, and Delete Candidates and assign them to specific panels.
- **Real-Time Results Module:** Visualize live vote counts using graphical Pie Charts and Bar Graphs.

## Technologies Used
- **Frontend / GUI:** Java Swing & AWT
- **Backend Core:** Java SE
- **Database Access:** JDBC (Java Database Connectivity)
- **Database Management:** MySQL
- **Email Services:** JavaMail API

## Steps to Set-Up

1. **Database Setup:** 
   - Ensure you have MySQL running locally on port `3306` with the username `root` and password `root`.
   - Run the SQL script located in `database file/voting_mysql.sql` to create the `voting` database and seed the initial tables (Voter, Candidate, Admin, Result, etc.).
2. **Compile the Project:** 
   - Open the source code directory in your designated IDE (Eclipse, IntelliJ IDEA, etc.) or compile it via the command line. Ensure you have the `mysql-connector-java` jar in your classpath.
3. **Run the Application:** 
   - Start the main client application by running `Login.java` located in the `source code/Client Side/` folder.

## Usage Guide

- **Voters:**
  - Launch `Login.java`.
  - Click on **Register** to create a new Voter ID.
  - Log in with your new **Voter ID** and **Password**.
  - Select your preferred candidate and cast your vote dynamically.

- **Administrator:**
  - Launch `Login.java`.
  - Enter the default administrative credentials:
    - **Voter ID:** `ADMIN2026`
    - **Password:** `admin@123`
  - The system will secretly intercept the login and open the full **Administration Control Panel** where you can safely manage the active elections.

- **Results & Reporting:**
  - Launch `ResultGate.java` from the `source code/Result Modul/` folder to securely analyze live election outcomes visualized as Bar Graphs and Pie Charts.