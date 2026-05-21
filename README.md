# Country Land Route Finder

REST service that returns the shortest land route between two countries.

**Stack:** Java 25 LTS · Spring Boot 4.0.6 · Maven

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 25 |
| Maven | 3.6+ |
| Network | required at startup (fetches country data from GitHub) |

---

## Algorithm

Routing uses **Breadth-First Search (BFS)** on the country border graph.

BFS is optimal here because every border crossing has the same cost (unweighted graph). It explores countries level by level, so the first time it reaches the destination it has already found the shortest path — no unnecessary backtracking. Dijkstra or A\* would produce the same result with extra overhead from a priority queue.

- Time: `O(V + E)` — V countries, E border connections
- Space: `O(V)`

---

## Build & Run

```bash
# 1. Build (runs tests)
mvn clean package

# 2. Run
java -jar target/routing-1.0.0.jar
```

Ready when you see:
```
Loaded 250 countries.
Tomcat started on port 8080
```

Alternatively, skip the build step:
```bash
mvn spring-boot:run
```

---

## API

### `GET /routing/{origin}/{destination}`

Returns the shortest land route. Countries are identified by their [cca3](https://en.wikipedia.org/wiki/ISO_3166-1_alpha-3) code (case-insensitive).

| Case | Status |
|------|--------|
| Route found | `200 OK` |
| No land route exists | `400 Bad Request` |
| Unknown or malformed country code | `400 Bad Request` |

**Examples:**
```bash
# Assignment example — Czech Republic → Italy
curl -i http://localhost:8080/routing/CZE/ITA
# {"route":["CZE","AUT","ITA"]}

# Longer route — Slovakia → Portugal
curl -i http://localhost:8080/routing/SVK/PRT
# {"route":["SVK","AUT","DEU","FRA","ESP","PRT"]}

# Island nation — no land route → 400
curl -i http://localhost:8080/routing/CZE/AUS
# HTTP/1.1 400

# Unknown country code → 400
curl -i http://localhost:8080/routing/XXX/ITA
# HTTP/1.1 400

# Case-insensitive input
curl -i http://localhost:8080/routing/cze/ita
# {"route":["CZE","AUT","ITA"]}
```

---

## Tests

```bash
mvn test
```

8 tests: 4 unit (BFS logic) + 4 MockMvc (HTTP layer).
