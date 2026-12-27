\# Tomato Live – Order Dispatch and Live Tracking Backend



\## Overview

Tomato Live is a Java Spring Boot backend for food ordering, asynchronous rider dispatch, and live order tracking.



\## Technology Stack

\- Java 21

\- Spring Boot

\- Spring Data JPA / Hibernate

\- MySQL 8

\- Redis

\- Spring Security and JWT

\- Maven

\- Docker Compose



\## Features

\- JWT-based authentication and authorization

\- Food item APIs

\- Order creation and idempotency

\- Order status lifecycle management

\- Redis-backed asynchronous dispatch queue

\- Background dispatch worker

\- Nearest eligible rider assignment

\- Rider capacity management

\- Rider location storage

\- Order tracking and ETA calculation

\- Payment webhook handling with HMAC signature verification

\- Rule-based customer support endpoint

\- API rate limiting



\## Architecture



1\. Customer creates an order.

2\. Dispatch request is added to the Redis queue.

3\. Background worker processes queued requests.

4\. Dispatch service selects an eligible rider.

5\. Rider capacity is updated and assignment is stored.

6\. Order tracking provides rider location and ETA.

7\. Rider capacity is released after delivery.



\## Benchmark Results



\- Simulator orders: 300

\- Successful assignments: 300

\- Unique assigned orders: 300

\- Duplicate assignments: 0

\- Unassigned orders: 0

\- Simulator riders: 100

\- Capacity violations: 0

\- Dispatch queue after processing: 0



Note: The two-minute processing duration was not independently measured.



See `MODULE13\_BENCHMARK\_REPORT.txt` for the benchmark report.



\## Running Locally



\### Prerequisites

\- JDK 21 or later

\- Docker Desktop

\- Maven wrapper



\### Start MySQL and Redis



```powershell

docker compose up -d

```



Configure your local database credentials in the environment before starting the application. Do not commit passwords or secrets.



\### Run the application



```powershell

.\\mvnw.cmd clean compile

.\\mvnw.cmd spring-boot:run

```



Application URL: `http://localhost:8080`



\## Main API Endpoints



| Method | Endpoint | Purpose |

|---|---|---|

| GET | `/api/health` | Health check |

| POST | `/api/auth/login` | Authentication |

| GET | `/api/food-items` | List food items |

| POST | `/api/orders` | Create order |

| PATCH | `/api/orders/{orderCode}/status` | Update order status |

| POST | `/api/dispatch/queue` | Queue dispatch |

| GET | `/api/tracking/{orderCode}` | Track order |

| POST | `/api/support/chat` | Customer support |



\## Known Limitations



\- Tracking currently uses REST polling rather than WebSocket/SSE.

\- ETA is a basic estimate and is not traffic-aware.

\- Customer support uses rule-based responses, not an external LLM.

\- Rate limiting is in-memory and is not distributed.

\- Payment integration uses a mock gateway.

\- The benchmark's two-minute processing target was not independently measured.



\## Project Structure



```text

src/

&#x20; main/

&#x20;   java/com/tomato/live/

&#x20;   resources/

compose.yaml

pom.xml

MODULE13\_BENCHMARK\_REPORT.txt

verify-module13.ps1

README.md

```



\## Author

Java Backend Project – Tomato Live

