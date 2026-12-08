# BBSR Explore – REST API Conventions

## 1. API Versioning

All backend REST endpoints must use the `/api/v1/` prefix.

Examples:
- `GET /api/v1/places`
- `GET /api/v1/places/{id}`
- `POST /api/v1/places`
- `PUT /api/v1/places/{id}`
- `DELETE /api/v1/places/{id}`

Use lowercase, plural nouns for resource names. Use HTTP methods to describe operations rather than verbs in URLs.

## 2. HTTP Methods

| Method | Purpose |
|---|---|
| GET | Retrieve resources |
| POST | Create a resource |
| PUT | Replace an existing resource |
| PATCH | Partially update a resource |
| DELETE | Delete a resource |

## 3. Success Response Format

Successful API responses should follow a consistent structure:

```json
{
  "success": true,
  "message": "Place retrieved successfully",
  "data": {
    "id": 101,
    "name": "Udayagiri"
  },
  "timestamp": "2026-12-08T10:30:00"
}
```

The `data` field contains the actual response payload.

## 4. Pagination Response Format

Collection endpoints supporting pagination should use the standard success wrapper, with pagination metadata inside `data`.

Example:

```json
{
  "success": true,
  "message": "Places retrieved successfully",
  "data": {
    "content": [],
    "page": 0,
    "size": 10,
    "totalElements": 45,
    "totalPages": 5,
    "first": true,
    "last": false
  },
  "timestamp": "2026-12-08T10:30:00"
}
```

Page numbering starts at zero.

## 5. HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |

## 6. General Conventions

- Use JSON for request and response bodies.
- Use DTOs for API requests and responses.
- Never expose JPA entities directly through REST APIs.
- Keep controllers responsible for HTTP handling.
- Keep business logic in service classes.
- Keep database operations in repository classes.
- Validate incoming request payloads.
- Return consistent structured error responses.
- Document endpoints using OpenAPI.

## 7. Architecture

Follow this application flow:

`Controller → Service → Repository`

Controllers handle HTTP requests, services implement business logic, and repositories handle persistence.

## 8. API Documentation (Swagger / OpenAPI)

Springdoc OpenAPI is used to generate interactive API documentation.

When the backend is running with the `dev` profile:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Swagger documentation endpoints are publicly accessible. Other API endpoints remain protected by Spring Security.

Use Swagger UI to inspect available endpoints, request/response schemas, and API documentation.
