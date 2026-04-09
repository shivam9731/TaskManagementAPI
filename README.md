# Task Management API

## Overview

This is a simple backend application for managing tasks. It supports basic CRUD operations like creating, updating, fetching and deleting tasks.

The project is built using Spring Boot and follows a layered structure (controller → service → repository). 

---

## Tech Stack

* Java
* Spring Boot
* Spring Data JPA
* H2 (in-memory database)
* JUnit + Mockito (for testing)

---

## How to run the project

### 1. Prerequisites

Make sure you have:

* Java 17 or above
* Maven installed

You can check using:

```
java -version
mvn -version
```

---

### 2. Clone the repo

```
git clone <your-repo-link>
cd task-management
```

---

### 3. Build the project

```
mvn clean install
```

---

### 4. Run the application

```
mvn spring-boot:run
```

App will start on:

```
http://localhost:8080
```

---

## H2 Database (optional)

You can check data in H2 console:

```
http://localhost:8080/h2-console
```

Use:

```
JDBC URL: jdbc:h2:mem:taskdb
User: sa
Password: (empty)
```

---

## API Endpoints

### Create Task

POST /tasks

Example:

```
{
  "title": "Learn Spring Boot",
  "description": "Practice project",
  "dueDate": "2026-04-15"
}
```

---

### Get Task

GET /tasks/{id}

---

### Update Task

PUT /tasks/{id}

---

### Patch Task

PATCH /tasks/{id}

---

### Delete Task

DELETE /tasks/{id}

---

### Get All Tasks

GET /tasks

With filters & pagination:

```
/tasks?status=DONE&page=0&size=5
```

---

## Notes / Decisions

* I used UUID for task id generation.
* Status defaults to PENDING if not provided.
* Due date validation is handled in service layer.
* PUT is implemented as partial update as per assignment requirement.
* PATCH is also added separately for clarity.
* Pagination is implemented manually instead of using Pageable.

---

## Running Tests

```
mvn test
```

---

## Author

Shivam Roy
