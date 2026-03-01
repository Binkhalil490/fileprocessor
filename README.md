# File Processor

A **Java 17 / Spring Boot 3** microservice for uploading, parsing, and querying structured data files.

## Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.2 |
| UI | Thymeleaf + Mofi Admin Template (Pixelstrap) |
| File upload | Dropzone.js + FilePond |
| Parsers | Apache POI (Excel), OpenCSV (CSV), Jsoup (HTML) |
| Database | PostgreSQL 15 + Flyway migrations |
| ORM | Spring Data JPA |
| Build | Maven |

## Quick Start

### 1. Configure the database

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fileprocessor_db
spring.datasource.username=YOUR_USER
spring.datasource.password=YOUR_PASSWORD
```

Create the database:
```sql
CREATE DATABASE fileprocessor_db;
```

### 2. Run

```bash
mvn spring-boot:run
```

App starts at: **http://localhost:9090**

Default credentials (Sprint 1 in-memory): `admin` / `admin`

### 3. Open the workspace

Open `my_project.code-workspace` in VS Code for full Java + Spring Boot support.

## Project Structure

```
src/main/java/com/sajjad/fileprocessor/
├── FileProcessorApplication.java
├── config/
│   ├── SecurityConfig.java        # Spring Security (in-memory for Sprint 1)
│   └── WebMvcConfig.java          # Static assets → Mofi template assets/
├── controller/
│   └── FileUploadController.java  # Upload page + POST handler
├── dto/
│   └── QueryParams.java           # Sprint 2 query filter DTO
├── model/
│   ├── UploadedFile.java
│   ├── FileRecord.java
│   └── QueryLog.java
├── repository/
│   ├── UploadedFileRepository.java
│   ├── FileRecordRepository.java  # extends JpaSpecificationExecutor
│   └── QueryLogRepository.java
├── service/
│   ├── FileParserService.java
│   ├── QueryService.java          # Sprint 2
│   └── impl/
│       └── FileParserServiceImpl.java
└── util/
    ├── ExcelParser.java           # Apache POI
    ├── CsvParser.java             # OpenCSV
    ├── HtmlParser.java            # Jsoup
    └── TextParser.java

src/main/resources/
├── application.properties
├── db/migration/
│   └── V1__init_schema.sql
└── templates/
    ├── upload.html                # Sprint 1 UI
    └── login.html
```

## Sprint Roadmap

| Sprint | Focus |
|---|---|
| **Sprint 1 (MVP)** ✅ | File upload, parsing (Excel/CSV/HTML/Text), basic Dropzone UI |
| **Sprint 2** | Dynamic query engine, JPA Specifications, date/status filters, export |
| **Sprint 3** | Full Mofi-themed UI, query page, results pagination, export CSV/Excel |
