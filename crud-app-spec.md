# Book Management System Specification

## Description
A single-resource web application for managing a personal library catalog, built using Spring Boot, Thymeleaf, and a layered Controller-Service-Repository architecture.

## Functional Requirements
* **REQ-1 (Create):** The system shall allow users to add a new book with a title, author, numeric price, and category via a validated HTML form.
* **REQ-2 (Read):** The system shall render all stored books in a structured HTML table with action links to edit or delete each record.
* **REQ-3 (Update):** The system shall allow users to edit existing book details using a pre-populated form with real-time validation error handling.
* **REQ-4 (Delete):** The system shall allow users to delete a book record from the system with an immediate UI update.