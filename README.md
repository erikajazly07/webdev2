# WEBDEV2 — Prelim Lab Exam: Task Tracker

A Spring Boot MVC web application built with Maven, Thymeleaf, and Bean Validation using an in-memory repository.

## Prerequisites
- **JDK 17+** installed and configured on `PATH`
- **Maven Wrapper** (`mvnw` / `mvnw.cmd` and `.mvn/` in `C:\Users\erika\Desktop\webdev2`)

## How to Run
From `C:\Users\erika\Desktop\webdev2` (on the `prelim` branch):
```powershell
.\mvnw.cmd spring-boot:run
```

Once running, open your browser to:
- `http://localhost:8080/tasks` — View all tasks
- `http://localhost:8080/tasks/new` — Create a new task
- `http://localhost:8080/tasks/1` — View task details
- `http://localhost:8080/tasks/999` — Trigger custom 404 Not Found page

## Git Submission (`erikajazly07/webdev2` — `prelim` branch)
```powershell
git add .
git commit -m "Complete WEBDEV2 Prelim Lab Exam - Task Tracker"
git push -u origin prelim
```
