# SAGIP - Systematic Aid and Governance Information Platform

## Description

SAGIP (Systematic Aid and Governance Information Platform) is a Java-based financial aid management system designed for villages and their occupants. The system provides a structured way for village residents to request financial assistance from the village head (admin) systematically, replacing informal or paper-based processes with a digital solution.

## Purpose

The platform aims to:
- Streamline the financial aid request process for village occupants
- Enable village administrators to efficiently manage and track aid requests
- Maintain organized records of all financial assistance transactions
- Provide transparency in the aid distribution process
- Ensure secure access through role-based authentication

## Features

- **Admin Panel**: Village head/administrator can view, manage, approve, or deny financial aid requests
- **User Dashboard**: Village occupants can submit new aid requests and track their status
- **Login System**: Secure authentication with role-based access (Admin/User)
- **Request Management**: Complete lifecycle management of financial aid requests
- **Data Persistence**: Reliable storage of user credentials and request records
- **Modern UI**: Clean, user-friendly graphical interface built with Java Swing
- **Status Tracking**: Real-time status updates (Pending, Approved, Denied)

## Screenshots

### Login Page
![Login Page](screenshots/LoginPage.png)

### Create Account Page
![Create Account Page](screenshots/CreateAccountPage.png)

### User Dashboard
![User Dashboard](screenshots/MainUserDashboard.png)

### User Application Information
![User Application Information](screenshots/UserApplicationInformationDashbord.png)

### Admin Dashboard
![Admin Dashboard](screenshots/AdminDashboard.png)

## Project Structure

```
SAGIP(JAVA)/
├── src/
│   ├── Main.java                      # Application entry point
│   ├── App.java                       # Main application logic
│   ├── MainWindow.java                # Main GUI window
│   ├── LoginPanel.java                # Login interface with authentication
│   ├── AdminPanel.java                # Administrator dashboard
│   ├── UserDashboardPanel.java        # User interface panel
│   ├── FinancialAidRequestPanel.java  # Aid request submission form
│   ├── RequestPanel.java              # Request display panel
│   ├── RequestDialog.java             # Request details dialog
│   ├── DataManager.java               # Data persistence layer
│   ├── UserRole.java                  # User role enumeration (ADMIN/USER)
│   ├── Request.java                   # Base request data model
│   ├── AidRequest.java                # Financial aid request model
│   ├── ModernScrollBarUI.java         # Custom scrollbar UI component
│   └── RoundedBorder.java             # Custom border component
├── users.txt                          # User credentials data
├── requests.txt                       # Financial aid request records
└── README.md
```

## How It Works

### For Village Occupants (Users):
1. Log in with user credentials
2. Submit a financial aid request with details (name, amount, reason)
3. Track the status of submitted requests (Pending, Approved, Denied)

### For Village Head (Admin):
1. Log in with admin credentials
2. View all financial aid requests from villagers
3. Review request details
4. Approve or deny requests
5. Maintain records of all transactions

## Core Classes

### Request.java & AidRequest.java
Data models representing financial aid requests with attributes like requester name, amount, reason, and status.

### AdminPanel.java
Administrator interface for viewing and managing all aid requests. Provides actions to approve or deny requests.

### UserDashboardPanel.java
User interface for submitting new aid requests and viewing their submission history.

### DataManager.java
Handles all data persistence operations, reading from and writing to text files for users and requests.

## Requirements

- Java Development Kit (JDK) 8 or higher
- Java Swing (included in JDK)

## How to Run

1. Navigate to the project directory:
   ```bash
   cd "c:\Users\Louis\Downloads\Programs\SAGIP(JAVA)"
   ```

2. Compile all Java files:
   ```bash
   javac src/*.java
   ```

3. Run the main application:
   ```bash
   java -cp src Main
   ```

### Using VS Code

1. Open the project folder in VS Code
2. Open `Main.java`
3. Click "Run" or press `F5`

## Default Users

The system comes with default credentials:
- **Admin**: username/password configured in users.txt
- **User**: username/password configured in users.txt

## Data Storage

- `users.txt`: Stores user credentials and roles
- `requests.txt`: Stores all financial aid request records

## Technology Stack

- **Language**: Java
- **GUI Framework**: Java Swing
- **Data Storage**: Text files (File I/O)

## Author

**Louis**

## License

This project is open source and available for educational purposes.

## Acknowledgments

This project was created to demonstrate systematic financial aid management for rural village governance.
