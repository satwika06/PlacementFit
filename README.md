# PlacementFit – Job Application & Skill Gap Tracker

PlacementFit is a Java-based desktop application that helps students manage job applications and prepare for placement opportunities. It analyzes job descriptions, identifies matching and missing skills, and creates a personalized preparation checklist to help users focus on the skills they need to improve.

## Features

- **Job Application Management:** Add, view, update and delete job applications.
- **Job Description Analysis:** Extract relevant skill keywords from pasted job descriptions.
- **Skill Matching:** Compare job requirements against a predefined list of user skills.
- **Skill Gap Identification:** Identify skills that are required by a job but are not in the user's skill list.
- **Preparation Checklist:** Automatically generate a checklist based on missing skills.
- **Progress Tracking:** Mark preparation checklist items as completed.
- **Application Stage Tracking:** Track application stages such as Applied, Online Assessment, Technical Round, HR Round, Offer and Rejected.

## Technologies Used

- Java
- Java Swing and AWT
- MySQL
- JDBC (Java Database Connectivity)
- SQL

## Project Structure

```text
PlacementFit/
│
├── AddApplicationPanel.java
├── Application.java
├── ApplicationDAO.java
├── ChecklistDAO.java
├── ChecklistPanel.java
├── DBConnection.java
├── GuiMain.java
├── Main.java
├── SkillMatcher.java
├── ViewApplicationsPanel.java
│
└── schema.sql
```

## Database Setup

1. Install MySQL Server and MySQL Workbench.
2. Open MySQL Workbench and connect to your local MySQL server.
3. Open the `schema.sql` file in a new SQL tab.
4. Execute the SQL script.

This creates the `placementfit` database with two tables:

- `applications` – stores job application details, job descriptions, resume versions, application stages and skill analysis results.
- `prep_checklist` – stores missing skills and their preparation status.

## Database Configuration

Update the database connection details in `DBConnection.java` to match your local MySQL setup.

The application uses:

- Host: `localhost`
- Port: `3306`
- Database: `placementfit`
- Username: `root`

Set your MySQL password using the `DB_PASSWORD` environment variable.

## How to Run

1. Install the Java Development Kit (JDK).
2. Install MySQL Server.
3. Add MySQL Connector/J to the project's classpath.
4. Configure the database connection.
5. Execute `schema.sql` in MySQL Workbench.
6. Open the project in an IDE such as VS Code.
7. Run `GuiMain.java` to launch the desktop application.

You can also run `Main.java` to use the console-based version.

## Skill Matching Approach

PlacementFit uses a rule-based keyword matching approach.

1. A user enters a job description.
2. The application searches for predefined skill keywords.
3. Extracted skills are compared against the user's predefined skill set.
4. Matching and missing skills are identified.
5. Missing skills are automatically added to the preparation checklist.

The skill matching system is keyword-based and does not use AI or machine learning.

## Future Improvements

- Add user registration and login.
- Support more job roles and customizable skill lists.
- Improve skill matching using NLP techniques.
- Add application deadline reminders.
- Include dashboard analytics and visual reports.

---

**PlacementFit** – Track applications, identify skill gaps and prepare smarter for placements.