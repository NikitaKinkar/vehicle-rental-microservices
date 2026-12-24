# Vehicle Rental & Booking System

A microservices-based **Vehicle Rental & Booking System** built with **Spring Boot**, **Spring Cloud (Eureka & OpenFeign)**, **MySQL**, and an **HTML/CSS/Thymeleaf** frontend.

## Tech Stack
- **Backend:** Java 21, Spring Boot, Spring Cloud, Netflix Eureka, OpenFeign, Spring Data JPA
- **Database:** MySQL (`vehicle`)
- **Frontend:** HTML, CSS, Thymeleaf (no JavaScript)
- **Tools:** Maven, Spring Tools for Eclipse (STS)

## Architecture (9 Services)

| Service | Port | Description | Inter-Service Calls (OpenFeign) |
| --- | --- | --- | --- |
| `Eureka-server` | `8761` | Service Registry & Discovery | — |
| `customer-service` | `8081` | Customer CRUD (`/customer`) | — |
| `vehicle-service` | `8082` | Vehicle fleet CRUD (`/vehicle`) | — |
| `driver-service` | `8083` | Driver CRUD (`/driver`) | — |
| `booking-service` | `8084` | Booking CRUD (`/booking`) | `customer-service`, `vehicle-service` |
| `payment-service` | `8085` | Payment CRUD (`/payment`) | `customer-service`, `booking-service` |
| `trip-service` | `8086` | Trip CRUD (`/trip`) | `vehicle-service`, `driver-service` |
| `feedback-service` | `8087` | Reviews & ratings CRUD (`/feedback`) | `customer-service`, `booking-service`, `trip-service` |
| `frontend-service` | `8080` | Dark-theme Web UI (`VehicleRental`) | All 7 business services |

## Features
- Customer **Login & Register** flow leading to a dark-theme Dashboard
- Fleet showroom with category filtering and search
- Booking creation with live customer & vehicle verification via OpenFeign
- Payment checkout & status tracking
- Trip scheduling with vehicle & driver verification
- Customer reviews & star ratings
- Unified Admin Panel for managing all records
