# StudyPilot – AI-Based Study Planner

## Team Members

* Aditya Parihar
* Kritika Kalra
* Ishan Chauhan
* Manasvi

---

## Overview

StudyPilot is an AI-powered study planner designed to help students manage their academic schedules efficiently. It provides smart task planning, reminders, analytics, and an AI chatbot to enhance productivity and learning.

---

## Features

* User Authentication (Login System)
* AI-Based Study Planner
* Task and Schedule Management
* Smart Reminders
* AI Chatbot Assistant
* Notes Generator
* Analytics Dashboard

---

## Tech Stack

* Language: Java
* Framework: JavaFX (FXML)
* Build Tool: Maven
* Database: MySQL / SQLite
* AI Integration: OpenAI API

---

## Project Structure

```id="w8d91h"
StudyPilot/
│── src/
│   ├── controller/
│   ├── service/
│   ├── model/
│   ├── database/
│   ├── utils/
│
│── ui/
│   ├── fxml/
│   ├── css/
│
│── pom.xml
│── README.md
│── OPENAI_SETUP.md
```

---

## Installation and Setup

### 1. Clone the Repository

```id="qk2f7t"
git clone https://github.com/adityaparihar21/studypilot.git
```

### 2. Open in VS Code or IntelliJ

Open the project folder

### 3. Install Dependencies

```id="h7mj32"
mvn clean install
```

### 4. Run the Application

```id="d9c1sl"
mvn javafx:run
```

---

## OpenAI Setup

* Get your API key from OpenAI
* Add it in environment variables or config file
* Refer to OPENAI_SETUP.md

---

## How It Works

* User logs in
* Adds subjects and tasks
* AI generates study plan
* Tasks are stored in database
* Reminders notify the user
* Chatbot assists with queries

---

## Challenges

* AI API integration
* UI design using JavaFX
* Database connectivity
* Managing real-time scheduling

---

## Future Enhancements

* Mobile application version
* Cloud synchronization
* Voice assistant integration
* Group study features

---

## Conclusion

StudyPilot is a smart and scalable solution that enhances student productivity using AI-driven planning and automation.

---

## References

* OpenAI Documentation
* JavaFX Documentation
* Maven Documentation

---

## Author Note

This project was developed as a group academic project to demonstrate the integration of AI with modern software development practices.
