# Vehicle Rental & Booking System (Microservices + HTML/CSS/Thymeleaf Frontend)

Your **8 backend Spring Boot applications** are completely unchanged (original code & MySQL schema).
Only a separate **`frontend-service`** (port `8080`) using **HTML + CSS + Thymeleaf** (no JavaScript) has been added.

## Services

| Service | Port | Notes |
| --- | --- | --- |
| `Eureka-server` | `8761` | Original unchanged |
| `customer-service` | `8081` | Original unchanged (`/customer`) |
| `vehicle-service` | `8082` | Original unchanged (`/vehicle`) |
| `driver-service` | `8083` | Original unchanged (`/driver`) |
| `booking-service` | `8084` | Original unchanged (`/booking`, `@RequestParam` POST) |
| `payment-service` | `8085` | Original unchanged (`/payment`, `@RequestParam` POST) |
| `trip-service` | `8086` | Original unchanged (`/trip`, `@RequestParam` POST) |
| `feedback-service` | `8087` | Original unchanged (`/feedback`, `@RequestParam` POST) |
| `frontend-service` | `8080` | Dark-theme **HTML + CSS + Thymeleaf** UI calling all 7 services via OpenFeign + Eureka |

## How to Run

1. Make sure **MySQL** is running (`localhost:3306`, DB `vehicle`, `root`/`root`).
2. Start **`Eureka-server`** first (port `8761`), then start the 7 business services, then **`frontend-service`** (port `8080`) — or double-click **`start-all.bat`**.
3. Open **http://localhost:8080** (UI) and **http://localhost:8761** (Eureka Dashboard).
4. In STS, import `frontend-service` via **`File → Import → Maven → Existing Maven Projects`**.

> **Note:** Since your original `Eureka-server/src/main/resources/application.properties` was restored verbatim, it still contains `pring.application.name=Eureka-server` (missing leading `s`).
> **Note:** Since original `Customer.mobile` and `Driver.licensenumber` are `int`, enter numeric values up to 9 digits (`<= 2147483647`).
