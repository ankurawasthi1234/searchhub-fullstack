# SearchHub – Product Catalog Search

A full-stack product catalog search application built using **Java, Spring Boot, MongoDB, React, and Bootstrap**.

The application provides product search with prefix matching, category filtering, sorting, and server-side pagination.

## 1. Technology Stack

### Backend
- Java 17
- Spring Boot 4.2.1
- Spring Web MVC
- Spring Data MongoDB
- Maven
- JUnit 5 and Mockito
- MockMvc

### Frontend
- React
- Vite
- JavaScript
- Axios
- Bootstrap

### Database
- MongoDB

## 2. Project Structure

```text
searchhub/
├── backend/
│   └── demo/
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/searchhub/backend/
│       │   │   │   ├── controller/
│       │   │   │   ├── service/
│       │   │   │   ├── repository/
│       │   │   │   ├── model/
│       │   │   │   ├── dto/
│       │   │   │   ├── enums/
│       │   │   │   └── config/
│       │   │   └── resources/
│       │   │       └── application.properties
│       │   └── test/
│       │       └── java/com/searchhub/backend/
│       └── pom.xml
│
└── frontend/
    ├── src/
    │   ├── components/
    │   ├── services/
    │   ├── App.jsx
    │   ├── main.jsx
    │   └── index.css
    └── package.json
```

## 3. Prerequisites

Install the following:

- JDK 17
- Maven 3.9+
- Node.js and npm
- MongoDB 8 or compatible version

Verify installations:

```bash
java -version
mvn -version
node -v
npm -v
```

## 4. MongoDB Setup

Start MongoDB locally using Docker:

```bash
docker run -d \
  --name searchhub-mongo \
  -p 27017:27017 \
  mongo:8
```

The backend uses the following MongoDB configuration.

`application.properties`

```properties
spring.application.name=searchhub
server.port=8080

spring.data.mongodb.uri=mongodb://localhost:27017/searchhub

spring.data.mongodb.auto-index-creation=true
```

The application uses the `searchhub` database and `products` collection.

### Sample Product Data

The catalog includes:
- 50,000 generated products.
- 7 predefined fixture products.
- Categories: TOOLS, OFFICE, ELECTRONICS.
- Active and inactive product records.

The predefined fixtures include duplicate product names and special characters to validate search behavior.

## 5. Backend Setup and Execution

Navigate to the backend project:

```bash
cd backend/demo
```

Build the application:

```bash
mvn clean install
```

Run the application:

```bash
mvn spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

## 6. Search API

### Endpoint

```http
GET /api/products/search
```

### Query Parameters

| Parameter | Default | Description |
|---|---|---|
| q | Empty | Product name prefix |
| category | Empty | Product category |
| page | 0 | Page number |
| size | 20 | Number of records per page |

### Example Requests

Search products:

```http
GET http://localhost:8080/api/products/search?q=alpha
```

Search by category:

```http
GET http://localhost:8080/api/products/search?q=alpha&category=TOOLS
```

Search with pagination:

```http
GET http://localhost:8080/api/products/search?q=alpha&page=0&size=10
```

### Search Behavior

- Search query is trimmed and normalized to lowercase.
- Prefix matching is performed against the normalized product name.
- Search is case-insensitive.
- Special characters are treated literally.
- Only active products are returned.
- Category filtering uses exact category matching.
- Results are sorted by `nameKey` ascending and `_id` ascending.
- Filtering, sorting, and pagination are executed in MongoDB.
- Total count is calculated before pagination.
- Invalid parameters return HTTP 400.

### Sample API Response

```json
{
  "items": [
    {
      "id": "FIX-001",
      "name": "Alpha Drill",
      "category": "TOOLS",
      "priceCents": 1299
    }
  ],
  "page": 0,
  "size": 20,
  "total": 3,
  "totalPages": 1
}
```

## 7. Frontend Setup and Execution

Open another terminal and navigate to the frontend:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

### Frontend Features

- Product search input.
- Category selection.
- Debounced search requests.
- Server-side pagination.
- Product listing with USD price formatting.
- Loading, empty, and error states.
- Cancellation of outdated requests to avoid stale search results.

## 8. Testing

The backend includes unit, controller, and MongoDB integration tests.

### ProductServiceTest

Covers:
- Search query normalization.
- Blank query handling.
- Category trimming.
- Maximum query length validation.
- Invalid page and size validation.
- Invalid category validation.
- Total pages calculation.
- Empty search results.

### ProductControllerTest

Covers:
- Successful HTTP 200 response.
- Default query parameters.
- Search parameter forwarding.
- Invalid numeric page.
- Invalid numeric size.

### ProductSearchIntegrationTest

Uses a real MongoDB test database.

Covers:
- Prefix search.
- Category filtering.
- Inactive product exclusion.
- Sorting by product name and ID.
- Pagination.
- Exact total count.
- Out-of-range page behavior.
- Literal special-character search.
- Case normalization.
- Invalid category and pagination parameters.

### Run All Tests

Ensure MongoDB is running, then execute:

```bash
mvn clean test
```

Run an individual test class:

```bash
mvn -Dtest=ProductServiceTest test
```

```bash
mvn -Dtest=ProductControllerTest test
```

```bash
mvn -Dtest=ProductSearchIntegrationTest test
```

The integration tests use a separate database:

```text
searchhub_test
```

This keeps test fixtures separate from development data.

## 9. Database Cleanup

To remove all product records from the development database:

```javascript
mongosh
use searchhub
db.products.deleteMany({})
```

To verify:

```javascript
db.products.countDocuments()
```

Note: Deleting documents preserves the collection and its indexes. Dropping the collection removes both.

## 10. Implementation Highlights

- Layered backend architecture: Controller, Service, Repository.
- DTO-based API responses.
- MongoDB filtering and pagination.
- Deterministic sorting.
- Input validation.
- Literal prefix matching using escaped regular expressions.
- Debounced frontend search.
- Stale request handling.
- Isolated integration-test database.

## 11. AI Assistance

AI tools were used for implementation guidance, code review, test-case planning, and documentation preparation.

Generated code and suggestions were reviewed against the assignment requirements, and the application was checked through local build and test execution.

## 12. Scope

This implementation focuses on the product search functionality requested for the assignment.

Authentication, login, administration, and deployment features are outside the selected implementation scope.

---

**To run the application:**

1. Start MongoDB.
2. Start the Spring Boot backend on port 8080.
3. Start the React frontend on port 3000.
4. Open `http://localhost:3000` in your browser.
