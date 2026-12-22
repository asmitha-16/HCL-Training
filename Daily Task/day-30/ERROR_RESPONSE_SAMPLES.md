# Day 30 — RFC 7807 ProblemDetail Error Response Samples (NFR-13)

## 1. `400 Bad Request` — Bean Validation + Custom Validator Failure (`POST /api/v1/lost-reports`)
```json
{
  "type": "https://campus.lostandfound.edu/errors/validation-failed",
  "title": "Validation Failed",
  "status": 400,
  "detail": "Input validation failed for request payload",
  "instance": "/api/v1/lost-reports",
  "timestamp": "2026-12-15T09:30:00Z",
  "errors": [
    {
      "field": "reporterEmail",
      "message": "Must be an official campus email address ending in @campus.edu or .campus.edu",
      "rejectedValue": "student@gmail.com"
    },
    {
      "field": "lostDate",
      "message": "lostDate cannot be in the future",
      "rejectedValue": "2026-12-18"
    },
    {
      "field": "estimatedValue",
      "message": "estimatedValue must be >= 0",
      "rejectedValue": -50
    }
  ]
}
```

## 2. `400 Bad Request` — Custom `@ValidIsbn` Failure (`POST /api/v1/books`)
```json
{
  "type": "https://campus.local/errors/validation-failed",
  "title": "Validation Failed",
  "status": 400,
  "detail": "Request validation failed",
  "instance": "/api/v1/books",
  "errors": [
    {
      "field": "isbn",
      "message": "Invalid ISBN format (must be a valid 10- or 13-digit ISBN)",
      "rejectedValue": "BAD-ISBN"
    }
  ]
}
```

## 3. `404 Not Found` — Missing Resource (`GET /api/v1/lost-reports/LOST-MISSING`)
```json
{
  "type": "https://campus.lostandfound.edu/errors/resource-not-found",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "Lost report not found: LOST-MISSING",
  "instance": "/api/v1/lost-reports/LOST-MISSING",
  "errors": [
    {
      "field": "id",
      "message": "Lost report not found: LOST-MISSING",
      "rejectedValue": null
    }
  ]
}
```
