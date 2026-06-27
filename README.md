# Document Summarizer API

Spring Boot backend for uploading text/PDF documents, extracting text, and generating summaries.

## Features

- Upload `.txt` and `.pdf` files.
- Extract text from uploaded documents.
- Generate a summary.
- Store document metadata in an in-memory repository for fast demo deployment.
- Optional Cohere integration through `COHERE_API_KEY`.
- CORS enabled for frontend integration.

## Live Deployment

- Backend API: https://backend-summarizer-latest.onrender.com
- Frontend app: https://frontend-summarizer.onrender.com
- Backend repository: https://github.com/Prj-007/backend-summarizer-latest
- Frontend repository: https://github.com/Prj-007/frontend-summarizer

## Local Run

```bash
sh ./mvnw spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

Use another port:

```bash
PORT=8082 java -jar target/filesummarizer-0.0.1-SNAPSHOT.jar
```

## Build And Test

```bash
sh ./mvnw test
sh ./mvnw package
```

## API

- `GET /api/document/health`
- `POST /api/document/upload`
- `POST /api/document/extract-text/{id}`
- `POST /api/document/summarize/{id}`
- `GET /api/document/metadata`
- `GET /api/document/metadata/{id}`
- `PUT /api/document/metadata/{id}`
- `DELETE /api/document/metadata/{id}`

Upload example:

```bash
curl -X POST http://localhost:8080/api/document/upload \
  -F "file=@sample.txt"
```

## Environment Variables

- `PORT`: server port, provided automatically by Render.
- `COHERE_API_KEY`: optional. If present, the backend calls Cohere for summaries.
- `OPENAI_API_KEY`: accepted as a fallback key name for compatibility.

If no API key is configured, the backend uses a local extractive summarizer. This keeps the deployed demo working without depending on a private paid key.

## Deployment

The repo includes a `Dockerfile` so Render can deploy the Spring Boot service as a Docker web service.
