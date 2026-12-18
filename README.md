Microservices CI/CD Automation – E-Commerce Application

A containerized e-commerce application built using Java, Spring Boot, React, Docker, Jenkins, and AWS EC2, with automated CI/CD deployment and real-time monitoring using Prometheus and Grafana.

Project Overview

This project demonstrates the development and deployment of a microservices-based e-commerce application using DevOps practices.

The application consists of five independent Spring Boot microservices and a React frontend. Jenkins automates the build and deployment process, while Docker provides containerization. Prometheus and Grafana are used to monitor application health and performance.

Project Demo

[Watch the Microservices Project Demo](microservices-project-demo.mp4)

Architecture

![Microservices Architecture](microservices-architecture.jpeg)

Technologies Used

Category| Technologies
Cloud Platform| AWS EC2
Operating System| Amazon Linux 2023
Backend| Java 17, Spring Boot
Build Tool| Maven
Frontend| React, Vite
Web Server| Nginx
Containerization| Docker
CI/CD| Jenkins
Version Control| Git, GitHub
Database| PostgreSQL
Monitoring| Prometheus, Grafana

Microservices Architecture

The application is divided into five independent backend services:

1. User Service – Manages user information and PostgreSQL integration.
2. Product Service – Provides product information to the frontend.
3. Order Service – Handles customer orders and coordinates service communication.
4. Payment Service – Processes simulated payment operations.
5. Notification Service – Creates notification records after order processing.

The React frontend communicates with the backend through Nginx API proxy routes.

Key Features

- Microservices-based e-commerce architecture.
- React frontend with product listing and shopping cart.
- Add to Cart, quantity updates, and checkout functionality.
- Communication between Order, User, Product, Payment, and Notification services.
- PostgreSQL integration for user data persistence.
- Docker containerization for all five backend services and the frontend.
- Jenkins pipeline for automated build and deployment.
- Prometheus metrics collection from all five Spring Boot services.
- Grafana dashboard for application monitoring.

CI/CD Workflow

1. Source code is maintained in GitHub.
2. Jenkins checks out the latest code from the main branch.
3. Maven builds and packages the Spring Boot microservices.
4. Docker images are created for the backend services and frontend.
5. Jenkins deploys the containers on AWS EC2.
6. Application endpoints are verified after deployment.
7. Prometheus collects application metrics.
8. Grafana visualizes service health and performance.

Monitoring and Observability

Prometheus collects metrics from the five microservices through their Spring Boot Actuator endpoints.

Grafana is connected to Prometheus and displays a custom Microservices Monitoring Dashboard containing:

- Microservices health status.
- CPU usage.
- JVM heap memory usage.
- HTTP request rate.

All five Prometheus service targets were verified as UP.

Application Testing

The frontend and backend integration was verified through a successful checkout operation.

Test results:

- Product listing successfully retrieved from the backend.
- Add to Cart and quantity updates verified.
- Checkout request successfully processed.
- Order confirmation received.
- Simulated payment returned SUCCESS.
- Notification record created successfully.
- All five microservice monitoring endpoints returned HTTP 200.

Deployment Environment

- AWS EC2 instance running Amazon Linux 2023.
- Jenkins and Docker installed on the EC2 instance.
- Five backend containers and one frontend container.
- Containers connected through the Docker network "microservices-network".
- PostgreSQL running directly on the EC2 instance.

Learning Outcomes

Through this project, I gained practical experience in:

- Designing a microservices-based application.
- Integrating frontend and backend services.
- Building and deploying Java applications using Maven.
- Containerizing applications using Docker.
- Creating Jenkins CI/CD pipelines.
- Deploying applications on AWS EC2.
- Configuring Prometheus and Grafana monitoring.
- Troubleshooting application, database, and deployment issues. 

Future Improvements

- Configure AWS RDS for managed database hosting.
- Introduce Docker Compose for container orchestration.
- Implement automated unit and integration testing.
- Secure application credentials using environment variables or AWS Secrets Manager.
- Configure production-grade HTTPS and deployment security.

Author

Jesima

GitHub: "@mjesima" (https://github.com/mjesima)

---

This project was developed as a hands-on DevOps learning project to gain practical experience with microservices, CI/CD automation, cloud deployment, containerization, and monitoring.
