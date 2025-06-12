# Document Summarizer API (Spring Boot + MongoDB)

A full-stack Java Spring Boot application for uploading documents (PDF/text), extracting and summarizing their content using an AI engine, and storing associated metadata in MongoDB. Features include file uploads, text extraction, AI-powered summarization, and complete CRUD operations on document metadata.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Installation](#installation)
  - [Configuration](#configuration)
  - [Running the Application](#running-the-application)
- [API Usage](#api-usage)
  - [Upload Document](#upload-document)
  - [Extract Text](#extract-text)
  - [Summarize Document](#summarize-document)
  - [Metadata CRUD](#metadata-crud)
- [MongoDB Setup](#mongodb-setup)
- [Environment Variables](#environment-variables)
- [License](#license)

---

## Features

- Upload PDF or text files and store them in a local `uploads/` directory.
- Extract text from uploaded documents.
- Summarize document content using an AI engine (OpenAI or alternative).
- Store and manage document metadata in MongoDB.
- Full CRUD support for document metadata via REST API.
- Ready for integration with a React frontend.

---

## Tech Stack

- Java 17+ / Spring Boot
- MongoDB (local or Atlas)
- Apache PDFBox (for PDF extraction)
- OpenAI/Hugging Face/Cohere API (for summarization)
- Jedis (for Redis cache, optional)
- Maven

---

## Getting Started

### Prerequisites

- Java 17 or newer
- Maven
- MongoDB (running locally or via MongoDB Atlas)
- (Optional) Redis, if caching is desired
- (Optional) Node.js & npm for the React frontend

### Installation

1. **Clone the repository:**
   ```
   git clone 
   cd 
   ```

2. **Install dependencies:**
   ```
   mvn clean install
   ```

3. **Create the uploads directory:**
   ```
   mkdir uploads
   ```

### Configuration

- Edit `src/main/resources/application.properties` as needed:
  ```
  spring.data.mongodb.uri=mongodb://localhost:27017/documents
  spring.servlet.multipart.max-file-size=10MB
  spring.servlet.multipart.max-request-size=10MB
  ```
- Set your AI API key as an environment variable (for OpenAI, Hugging Face, or Cohere).

### Running the Application

```
mvn spring-boot:run
```

---

## API Usage

### Upload Document

- **POST** `/api/document/upload`
- **Body:** `form-data` with key `file` (PDF or text file)
- **Response:**
  ```
  {
    "id": "string",
    "fileName": "example.pdf",
    "filePath": "uploads/example.pdf",
    "extractedText": null,
    "summary": null
  }
  ```

### Extract Text

- **POST** `/api/document/extract-text/{id}`
- **Response:** HTTP 200 OK

### Summarize Document

- **POST** `/api/document/summarize/{id}`
- **Response:**
  ```
  "This is the document summary."
  ```

### Metadata CRUD

- **GET** `/api/document/metadata` — List all
- **GET** `/api/document/metadata/{id}` — Get by ID
- **PUT** `/api/document/metadata/{id}` — Update by ID
- **DELETE** `/api/document/metadata/{id}` — Delete by ID

---

## MongoDB Setup

- **Local:**  
  Start MongoDB (`mongod`) on default port `27017`.
- **Compass:**  
  Connect to `mongodb://localhost:27017`, create/select the `documents` database.

---

## Environment Variables

- `OPENAI_API_KEY` (for OpenAI)
- `HF_API_TOKEN` (for Hugging Face, if used)
- `COHERE_API_KEY` (for Cohere, if used)

Set these in your shell or IDE run configuration.

---

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

---

## Credits

- [Spring Boot](https://spring.io/projects/spring-boot)
- [MongoDB](https://www.mongodb.com/)
- [PDFBox](https://pdfbox.apache.org/)
- [OpenAI API](https://platform.openai.com/)
- [Hugging Face](https://huggingface.co/)
- [Cohere](https://cohere.com/)


Citations:
[1] https://github.com/FortechRomania/express-mongo-example-project/blob/master/README.md
[2] https://github.com/mongodb/mongodb-vapor-template/blob/main/README.md
[3] https://www.mongodb.com/docs/manual/reference/operator/aggregation/project/
[4] https://www.anychart.com/technical-integrations/samples/nodejs-socket-io-mongodb-template/
[5] https://coding-boot-camp.github.io/full-stack/github/professional-readme-guide/
[6] https://www.makeareadme.com
[7] https://www.mongodb.com/community/forums/t/getting-started-with-the-mongodb-community-readme-1st/140
[8] https://gitlab.com/ton1czech/project-readme-template
