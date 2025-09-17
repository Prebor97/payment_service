# Event Management System

## Overview
This project is a microservices-based event management system comprising five independent services: User Service, Events/Ticket Service, Recon/Schedule Service, Payment Service, and Notification Service. Each service communicates asynchronously via Apache Kafka. The system supports user authentication, event management, payment processing, payment reconciliation, and user notifications.

### Services Overview
- **User Service**: Manages user authentication and profile information, storing data in a User Database with User and Profile tables.
- **Events/Ticket Service**: Handles event creation, booking, and retrieval with role-based access, using an Events Database with Events and User Events Info tables.
- **Recon/Schedule Service**: Periodically checks payment statuses in the Payments Database and triggers notifications.
- **Notification Service**: Sends email notifications using JavaMailSender, triggered by Kafka events (no dedicated database).
- **Payment Service**: Processes payments initiated by the Events Service, publishing results to Kafka for storage and further processing.

## Payment Service

### Purpose
The Payment Service handles backend payment processing for event bookings, receiving payment requests from the Events/Ticket Service and publishing payment results to Kafka for storage in the Payments Database (managed by the Recon/Schedule Service).

### Features
- **Payment Processing**: Processes payment requests for event bookings, integrating with external payment gateways (Stripe).
- **Kafka Integration**: Publishes payment results (e.g., success, failure) to Kafka topics.
- **Stateless Operation**: Operates without a dedicated database, relying on Kafka for communication and the Payments Database for storage.

### Database
- **No Dedicated Database**: Payment information is stored in the Payments Database (Payments Table) managed by the Recon/Schedule Service.
- **Payments Table** (used indirectly): Stores payment details (e.g., payment ID, user ID, event ID, amount, status).

### Technologies Used
- **Programming Language**: Java
- **Framework**: Spring Boot
- **Messaging**: Apache Kafka
- **Payment Processing**: Integration with external payment APIs (e.g., Stripe, PayPal)
- **Build Tool**: Maven

### Setup Instructions
1. **Prerequisites**:
    - Java 17 or higher
    - Apache Kafka (with Zookeeper)
    - Maven
    - Payment gateway API credentials (e.g., Stripe API key, PayPal client ID)

2. **Installation**:
    - Clone the repository: `git clone <repository-url>`.
    - Navigate to the Payment Service directory: `cd payment-service`.
    - Configure Kafka brokers and payment gateway credentials in `src/main/resources/application.properties`:
      ```properties
      spring.kafka.bootstrap-servers=localhost:9092
      stripe.secret-key=<your-api-key>
      stripe.publishable-key=<gateway-endpoint>
      ```
3. **Running the service**:
   - Build the service: `mvn clean install`.
   - Run the service: `java -jar target/payment-service.jar`.
   - Ensure Kafka is running before starting the service.
### Configuration
- Payment Gateway: Configure the payment gateway API credentials in `application.properties` to enable integration with the chosen provider.
- Kafka: Ensure the service subscribes and publishes to the appropriate topics.

### Testing 
- Test payment processing by sending payment requests via the Events Service (e.g., using Postman to simulate booking APIs).
- Use Kafka monitoring tools (e.g., Kafka Tool) to verify messages published to the payment-events topic.
- Ensure the Recon/Schedule Service and Notification Service process the payment results correctly.

### Notes
- Ensure payment gateway credentials are secure and not exposed in version control.
- The service operates statelessly and relies on the Events Service for payment initiation and the Recon/Schedule Service for payment data storage.