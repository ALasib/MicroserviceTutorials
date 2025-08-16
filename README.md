# Microservices Tutorial with Spring Boot

## 🚀 Introduction

Welcome to this comprehensive tutorial on building microservices using Spring Boot! This project demonstrates a complete microservices architecture with practical examples that you can run and experiment with.

## 📚 What You'll Learn

- **Microservices Architecture**: Understanding the core concepts and benefits
- **Service Discovery**: Using Netflix Eureka for service registration and discovery
- **API Gateway**: Implementing a centralized entry point for all services
- **Inter-Service Communication**: Using Feign Client for service-to-service calls
- **Database Management**: Working with PostgreSQL and JPA/Hibernate
- **RESTful APIs**: Building robust REST endpoints
- **Quiz Application**: A practical example of microservices working together

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Client App   │    │   Mobile App    │    │   Web Browser   │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
                    ┌─────────────▼─────────────┐
                    │     API Gateway           │
                    │     (Port: 8765)         │
                    └─────────────┬─────────────┘
                                  │
                    ┌─────────────▼─────────────┐
                    │   Service Registry       │
                    │   (Port: 8761)           │
                    └─────────────┬─────────────┘
                                  │
          ┌───────────────────────┼───────────────────────┐
          │                       │                       │
┌─────────▼─────────┐    ┌────────▼────────┐    ┌────────▼────────┐
│ Question Service  │    │  Quiz Service   │    │  Other Services │
│ (Port: 8080)      │    │ (Port: 8090)    │    │                 │
└─────────┬─────────┘    └────────┬────────┘    └─────────────────┘
          │                       │
          └───────────────────────┼───────────────────────┐
                                  │                       │
                    ┌─────────────▼─────────────┐         │
                    │      PostgreSQL           │         │
                    │   (Port: 5432)           │         │
                    └───────────────────────────┘         │
                                                         │
                    ┌─────────────────────────────────────┘
                    │
                    └─── Quiz Database
                        Question Database
```

## 🛠️ Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17** or higher
- **Maven 3.6** or higher
- **PostgreSQL 12** or higher
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code)

## 📦 Project Structure

```
MicroserviceTutorials/
├── api-gateway/           # API Gateway Service
├── service-registry/      # Service Discovery (Eureka Server)
├── question-service/      # Question Management Service
├── quiz-service/         # Quiz Management Service
└── question-table-data.sql # Sample database data
```

## 🚀 Getting Started

### Step 1: Set Up PostgreSQL Database

1. **Install PostgreSQL** if you haven't already
2. **Create two databases**:
   ```sql
   CREATE DATABASE questiondb;
   CREATE DATABASE quizdb;
   ```
3. **Run the sample data script**:
   ```bash
   psql -U postgres -d questiondb -f question-table-data.sql
   ```

### Step 2: Start the Services

**Important**: Services must be started in the correct order!

#### 1. Start Service Registry (Eureka Server)
```bash
cd service-registry
mvn spring-boot:run
```
- **Port**: 8761
- **URL**: http://localhost:8761
- **Purpose**: Service discovery and registration

#### 2. Start Question Service
```bash
cd question-service
mvn spring-boot:run
```
- **Port**: 8080 (default)
- **Purpose**: Manages quiz questions and answers

#### 3. Start Quiz Service
```bash
cd quiz-service
mvn spring-boot:run
```
- **Port**: 8090
- **Purpose**: Manages quiz creation and scoring

#### 4. Start API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```
- **Port**: 8765
- **Purpose**: Single entry point for all client requests

### Step 3: Verify Services

1. **Check Eureka Dashboard**: http://localhost:8761
   - You should see all services registered

2. **Test API Gateway**: http://localhost:8765
   - This will route requests to appropriate services

## 🔧 Service Details

### 1. Service Registry (Eureka Server)

**Purpose**: Central service registry where all microservices register themselves and discover other services.

**Why Do We Need Service Discovery?**

Imagine you're building a large application with dozens of microservices. Each service needs to communicate with others, but here's the problem: **services don't know where other services are located**. In a traditional monolithic application, everything runs in one place, so communication is straightforward. But in microservices, services can be:

- Running on different machines
- Deployed to different environments (dev, staging, prod)
- Scaled horizontally (multiple instances of the same service)
- Frequently restarted or moved

Without service discovery, you'd have to hardcode service URLs everywhere, which creates a maintenance nightmare. Every time a service moves or scales, you'd need to update configurations across the entire system.

**How Eureka Solves This Problem:**

Eureka acts like a **phone book** for your microservices. When a service starts up, it registers itself with Eureka, saying "Hey, I'm the Question Service, and I'm running on port 8080." Other services can then ask Eureka, "Where can I find the Question Service?" and Eureka responds with the current location.

**Key Features**:
- **Service Registration**: Services automatically register themselves when they start
- **Service Discovery**: Services can find other services without hardcoded URLs
- **Health Monitoring**: Eureka continuously checks if services are healthy
- **Load Balancing Support**: Multiple instances of the same service can be registered
- **Fault Tolerance**: If a service goes down, Eureka removes it from the registry

**Configuration** (`application.properties`):
```properties
spring.application.name=service-registry
server.port=8761
eureka.instance.hostname=localhost
eureka.client.fetch-registry=false
eureka.client.register-with-eureka=false
```

**Configuration Explanation**:
- `spring.application.name`: Identifies this service in the registry
- `server.port`: The port where Eureka server runs
- `eureka.client.fetch-registry=false`: This service doesn't need to fetch other services (it's the registry itself)
- `eureka.client.register-with-eureka=false`: This service doesn't register itself (it's the registry itself)

**Main Class**:
```java
@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistryApplication {
    // Eureka server configuration
}
```

**Annotation Explanation**:
- `@EnableEurekaServer`: This annotation tells Spring Boot that this application should act as a Eureka server, not a client. It enables the Eureka server functionality.

**What Happens When Eureka Server Starts:**
1. Eureka server starts up and begins listening for service registrations
2. It creates a registry to store service information
3. It provides a web dashboard (usually at http://localhost:8761) to view registered services
4. It starts monitoring the health of registered services

### 2. API Gateway

**Purpose**: Single entry point for all client requests, providing routing, filtering, and cross-cutting concerns.

**Why Do We Need an API Gateway?**

Think of an API Gateway as the **front door** of your microservices architecture. Without it, clients would need to know the exact location of every service they want to interact with. This creates several problems:

**Problems Without API Gateway:**
1. **Client Complexity**: Frontend applications need to know multiple service URLs
2. **Security Issues**: Each service needs to implement authentication/authorization
3. **Cross-Cutting Concerns**: Logging, monitoring, and rate limiting must be implemented in every service
4. **Load Balancing**: Clients must handle routing to multiple instances of the same service
5. **API Versioning**: Managing different versions of APIs becomes chaotic

**How API Gateway Solves These Problems:**

The API Gateway acts as a **smart router** that:
- Receives all client requests
- Routes them to the appropriate microservice
- Handles common concerns like authentication, logging, and rate limiting
- Provides a unified API interface for clients

**Real-World Analogy:**
Think of a hotel concierge. Instead of guests going directly to different departments (housekeeping, restaurant, spa), they go to the concierge who routes their requests appropriately. The concierge also handles common tasks like checking room keys, providing information, and ensuring security.

**Key Features**:
- **Centralized Routing**: All requests go through one entry point
- **Load Balancing**: Automatically distributes requests across service instances
- **Cross-Cutting Concerns**: Authentication, logging, monitoring in one place
- **API Aggregation**: Can combine responses from multiple services
- **Rate Limiting**: Control how many requests a client can make
- **Circuit Breaker**: Handle service failures gracefully

**Dependencies**:
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

**Dependency Explanation**:
- `spring-cloud-starter-gateway`: Provides the core gateway functionality with routing, filtering, and load balancing
- `spring-cloud-starter-netflix-eureka-client`: Allows the gateway to discover services through Eureka

**Configuration**:
```properties
spring.application.name=api-gateway
server.port=8765
spring.cloud.gateway.discovery.locator.enabled=true
spring.cloud.gateway.discovery.locator.lower-case-service-id=true
```

**Configuration Explanation**:
- `spring.application.name`: Identifies this service in the registry
- `server.port`: The port where the gateway runs
- `spring.cloud.gateway.discovery.locator.enabled=true`: Enables automatic service discovery through Eureka
- `spring.cloud.gateway.discovery.locator.lower-case-service-id=true`: Converts service names to lowercase for routing

**How API Gateway Works in Our Project:**

1. **Client Request**: A client sends a request to `http://localhost:8765/quiz/create`
2. **Gateway Processing**: The gateway receives the request and analyzes the URL path
3. **Service Discovery**: The gateway asks Eureka, "Where can I find the quiz-service?"
4. **Routing**: Eureka responds with the service location, and the gateway routes the request
5. **Response**: The gateway receives the response from the quiz service and sends it back to the client

**Benefits in Our Quiz Application:**
- **Frontend Simplicity**: The frontend only needs to know one URL (the gateway)
- **Service Independence**: Services can change ports or locations without affecting clients
- **Centralized Security**: Authentication can be implemented once in the gateway
- **Monitoring**: All API calls can be logged and monitored in one place

### 2.1 Eureka Client and Load Balancing

**What is Eureka Client?**

Every microservice (except the Eureka server itself) is an **Eureka Client**. When a service starts up, it automatically registers itself with the Eureka server and periodically sends heartbeats to indicate it's still alive.

**Why Do Services Need to Be Eureka Clients?**

Think of it this way: If you want to be found in a phone directory, you need to register yourself first. Similarly, if a service wants other services to find it, it must register with Eureka.

**How Eureka Client Works:**

1. **Registration**: When a service starts, it sends a registration request to Eureka
2. **Heartbeat**: Every 30 seconds, the service sends a heartbeat to confirm it's alive
3. **Discovery**: The service can ask Eureka for the location of other services
4. **Deregistration**: When the service shuts down gracefully, it removes itself from Eureka

**Eureka Client Configuration in Our Services:**

**Question Service** (`application.properties`):
```properties
spring.application.name=question-service
# Note: No explicit Eureka client configuration needed
# Spring Boot automatically configures Eureka client
```

**Quiz Service** (`application.properties`):
```properties
spring.application.name=quiz-service
server.port=8090
# Note: No explicit Eureka client configuration needed
# Spring Boot automatically configures Eureka client
```

**What Happens When a Service Starts:**

1. **Service Bootstraps**: Spring Boot application starts
2. **Eureka Client Initializes**: Spring Cloud automatically creates an Eureka client
3. **Service Registration**: Client sends registration request to Eureka server
4. **Registry Update**: Eureka adds the service to its registry
5. **Health Monitoring**: Eureka starts monitoring the service's health

**Load Balancing in Microservices:**

**What is Load Balancing?**

Load balancing is like having multiple cashiers at a grocery store. Instead of one cashier handling all customers (which would create long lines), customers are distributed across multiple cashiers, making the overall service faster and more reliable.

**Why Do We Need Load Balancing in Microservices?**

1. **High Availability**: If one service instance fails, others can handle requests
2. **Scalability**: Multiple instances can handle more requests than a single instance
3. **Performance**: Requests are distributed, reducing response times
4. **Fault Tolerance**: System continues working even if some instances fail

**How Load Balancing Works in Our Project:**

**Scenario**: Let's say we have 3 instances of the Question Service running:
- Instance 1: `localhost:8080`
- Instance 2: `localhost:8081` 
- Instance 3: `localhost:8082`

**Load Balancing Process:**

1. **Service Registration**: All three instances register with Eureka
2. **Client Request**: Quiz Service needs to call Question Service
3. **Service Discovery**: Quiz Service asks Eureka, "Where can I find question-service?"
4. **Load Balancer**: Eureka returns the list of available instances
5. **Request Distribution**: The load balancer (built into Feign Client) chooses an instance
6. **Request Routing**: Request is sent to the selected instance

**Load Balancing Strategies:**

Spring Cloud provides several load balancing strategies:

1. **Round Robin** (Default): Requests are distributed sequentially across instances
2. **Random**: Randomly selects an instance for each request
3. **Weighted**: Gives preference to instances with higher capacity
4. **Least Connections**: Routes to the instance with the fewest active connections

**Example of Load Balancing in Action:**

```
Request 1 → Instance 1 (localhost:8080)
Request 2 → Instance 2 (localhost:8081)  
Request 3 → Instance 3 (localhost:8082)
Request 4 → Instance 1 (localhost:8080)  // Back to first instance
```

**Benefits of Load Balancing in Our Quiz App:**

- **Better Performance**: Multiple question service instances can handle quiz creation faster
- **High Availability**: If one instance fails, quizzes can still be created
- **Scalability**: We can add more instances during peak usage (like exam season)
- **Maintenance**: We can update one instance while others continue serving requests

**Monitoring Load Balancing:**

You can see load balancing in action by:
1. Starting multiple instances of the same service on different ports
2. Checking the Eureka dashboard to see all instances registered
3. Making multiple requests and observing which instance handles each request

### 3. Question Service

**Purpose**: Manages quiz questions, categories, and scoring logic.

**Key Features**:
- CRUD operations for questions
- Category-based question retrieval
- Random question generation for quizzes
- Answer validation and scoring

**API Endpoints**:
```
GET  /question/allQuestions          - Get all questions
GET  /question/category/{category}   - Get questions by category
POST /question/add                   - Add new question
GET  /question/generate              - Generate random questions for quiz
POST /question/getQuestions          - Get questions by IDs
POST /question/getScore              - Calculate quiz score
```

**Data Model**:
```java
@Entity
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String questionTitle;
    private String option1, option2, option3, option4;
    private String rightAnswer;
    private String difficultylevel;
    private String category;
}
```

**Database Configuration**:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/questiondb
spring.jpa.hibernate.ddl-auto=update
```

### 3.1 Understanding Feign Client

**What is Feign Client?**

Feign Client is like a **smart HTTP client** that makes it incredibly easy for one microservice to call another. Think of it as a translator that converts your Java method calls into HTTP requests automatically.

**Why Do We Need Feign Client?**

In a microservices architecture, services need to communicate with each other. Without Feign Client, you'd have to write a lot of boilerplate code:

```java
// Without Feign Client - Manual HTTP calls
RestTemplate restTemplate = new RestTemplate();
String url = "http://localhost:8080/question/generate?categoryName=Java&numQuestions=5";
ResponseEntity<List<Integer>> response = restTemplate.getForEntity(url, List.class);
```

**Problems with Manual HTTP Calls:**
1. **Hardcoded URLs**: You need to know the exact service location
2. **Error Handling**: You must handle HTTP errors manually
3. **Serialization**: Converting objects to/from JSON requires extra code
4. **Service Discovery**: You can't easily use Eureka for service location
5. **Load Balancing**: No automatic load balancing across service instances

**How Feign Client Solves These Problems:**

Feign Client provides a **declarative approach** to HTTP calls. You define an interface, and Feign automatically implements it with HTTP calls.

**Feign Client in Our Quiz Service:**

Let's look at how our Quiz Service uses Feign Client to communicate with the Question Service:

```java
@FeignClient("QUESTION-SERVICE")
public interface QuizInterface {
    @GetMapping("question/generate")
    ResponseEntity<List<Integer>> getQuestionsForQuiz(
        @RequestParam String categoryName, 
        @RequestParam Integer numQuestions
    );
    
    @PostMapping("question/getQuestions")
    ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(
        @RequestBody List<Integer> questionIds
    );
    
    @PostMapping("question/getScore")
    ResponseEntity<Integer> getScore(@RequestBody List<Response> responses);
}
```

**Breaking Down the Feign Client:**

1. **`@FeignClient("QUESTION-SERVICE")`**: This annotation tells Feign that this interface should make HTTP calls to a service named "QUESTION-SERVICE"

2. **`@GetMapping("question/generate")`**: This maps to an HTTP GET request to the `/question/generate` endpoint

3. **`@RequestParam`**: These parameters become query parameters in the HTTP request

4. **`@RequestBody`**: This parameter becomes the JSON body of the HTTP request

**How Feign Client Works Behind the Scenes:**

When you call a method on this interface, here's what happens:

1. **Method Call**: `quizInterface.getQuestionsForQuiz("Java", 5)`
2. **Feign Processing**: Feign looks at the method signature and annotations
3. **HTTP Request Creation**: Feign creates an HTTP GET request to `/question/generate?categoryName=Java&numQuestions=5`
4. **Service Discovery**: Feign asks Eureka, "Where can I find QUESTION-SERVICE?"
5. **Request Execution**: Feign sends the HTTP request to the discovered service
6. **Response Handling**: Feign converts the HTTP response back to a Java object

**Benefits of Feign Client in Our Project:**

1. **Declarative API**: You define what you want to call, not how to call it
2. **Automatic Service Discovery**: No need to hardcode service URLs
3. **Built-in Load Balancing**: Automatically distributes requests across service instances
4. **Type Safety**: Compile-time checking of method signatures
5. **Error Handling**: Built-in error handling and retry mechanisms
6. **Circuit Breaker Support**: Easy integration with circuit breaker patterns

**Real-World Example in Our Quiz App:**

Let's trace through what happens when a user creates a quiz:

1. **User Request**: Frontend sends POST to `/quiz/create`
2. **Quiz Service**: Receives the request and calls `quizInterface.getQuestionsForQuiz("Java", 5)`
3. **Feign Client**: Creates HTTP GET request to `http://[question-service-instance]/question/generate?categoryName=Java&numQuestions=5`
4. **Question Service**: Processes the request and returns a list of question IDs
5. **Quiz Service**: Receives the response and creates the quiz

**Configuration for Feign Client:**

To use Feign Client, you need to add these dependencies to your `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

And enable Feign in your main application class:

```java
@SpringBootApplication
@EnableFeignClients
public class QuizServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(QuizServiceApplication.class, args);
    }
}
```

**Advanced Feign Client Features:**

1. **Request/Response Interceptors**: Add custom headers or modify requests
2. **Error Decoders**: Custom error handling for different HTTP status codes
3. **Request Compression**: Automatically compress request bodies
4. **Response Caching**: Cache responses to improve performance
5. **Retry Logic**: Automatically retry failed requests

**Why Feign Client is Perfect for Microservices:**

- **Loose Coupling**: Services don't need to know each other's implementation details
- **Service Discovery**: Automatically works with Eureka
- **Load Balancing**: Built-in support for distributing requests
- **Resilience**: Easy to add circuit breakers and retry logic
- **Developer Experience**: Write simple method calls instead of complex HTTP code

### 4. Quiz Service

**Purpose**: Manages quiz creation, retrieval, and result calculation.

**Key Features**:
- Quiz creation with random questions
- Quiz retrieval and submission
- Score calculation using Question Service

**API Endpoints**:
```
POST /quiz/create        - Create new quiz
POST /quiz/get/{id}      - Get quiz questions
POST /quiz/submit/{id}   - Submit quiz and get score
```

**Inter-Service Communication**:
Uses **Feign Client** to communicate with Question Service:

```java
@FeignClient("QUESTION-SERVICE")
public interface QuizInterface {
    @GetMapping("question/generate")
    ResponseEntity<List<Integer>> getQuestionsForQuiz(
        @RequestParam String categoryName, 
        @RequestParam Integer numQuestions
    );
    
    @PostMapping("question/getQuestions")
    ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(
        @RequestBody List<Integer> questionIds
    );
    
    @PostMapping("question/getScore")
    ResponseEntity<Integer> getScore(@RequestBody List<Response> responses);
}
```

## 🔄 How It All Works Together

### 1. Service Registration Process

**Step-by-Step Service Startup:**

1. **Eureka Server Starts** (Port 8761)
   - Creates the service registry
   - Starts listening for service registrations
   - Provides web dashboard for monitoring

2. **Question Service Starts** (Port 8080)
   - Spring Boot application initializes
   - Eureka client automatically starts
   - Sends registration request to Eureka server
   - Eureka adds "QUESTION-SERVICE" to registry
   - Service starts sending heartbeats every 30 seconds

3. **Quiz Service Starts** (Port 8090)
   - Spring Boot application initializes
   - Eureka client automatically starts
   - Sends registration request to Eureka server
   - Eureka adds "QUIZ-SERVICE" to registry
   - Service starts sending heartbeats every 30 seconds

4. **API Gateway Starts** (Port 8765)
   - Spring Boot application initializes
   - Eureka client automatically starts
   - Sends registration request to Eureka server
   - Eureka adds "API-GATEWAY" to registry
   - Gateway starts monitoring service registry for routing

**What You'll See in Eureka Dashboard:**
```
Instances currently registered with Eureka
┌─────────────────────────────────────────────────────────────┐
│ Application        │ AMIs        │ Availability Zones │ Status │
├─────────────────────────────────────────────────────────────┤
│ API-GATEWAY       │ n/a         │ n/a               │ UP     │
│ QUESTION-SERVICE   │ n/a         │ n/a               │ UP     │
│ QUIZ-SERVICE      │ n/a         │ n/a               │ UP     │
└─────────────────────────────────────────────────────────────┘
```

### 2. Complete Client Request Flow

**Detailed Request Journey:**

```
┌─────────────┐    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Client   │───▶│ API Gateway  │───▶│ Eureka      │───▶│ Quiz Service │
│            │    │ (Port 8765)  │    │ (Port 8761) │    │ (Port 8090)  │
└─────────────┘    └──────────────┘    └──────────────┘    └──────────────┘
                                                                    │
                                                                    ▼
                                                           ┌──────────────┐
                                                           │Question      │
                                                           │Service       │
                                                           │(Port 8080)  │
                                                           └──────────────┘
```

**Step-by-Step Breakdown:**

**Phase 1: Client to Gateway**
1. Client sends POST request to `http://localhost:8765/quiz/create`
2. API Gateway receives the request
3. Gateway analyzes the URL path `/quiz/create`
4. Gateway determines this should go to the quiz service

**Phase 2: Gateway to Eureka**
1. Gateway asks Eureka, "Where can I find QUIZ-SERVICE?"
2. Eureka responds with the service location (localhost:8090)
3. Gateway routes the request to the quiz service

**Phase 3: Quiz Service Processing**
1. Quiz Service receives the request
2. Service extracts parameters (category, number of questions, title)
3. Service needs to get questions from Question Service

**Phase 4: Inter-Service Communication**
1. Quiz Service calls `quizInterface.getQuestionsForQuiz("Java", 5)`
2. Feign Client intercepts this call
3. Feign asks Eureka, "Where can I find QUESTION-SERVICE?"
4. Eureka responds with service location
5. Feign creates HTTP GET request to Question Service
6. Question Service processes request and returns question IDs
7. Quiz Service receives the response

**Phase 5: Response Back to Client**
1. Quiz Service creates quiz with the received question IDs
2. Service saves quiz to database
3. Response flows back: Quiz Service → API Gateway → Client
4. Client receives success confirmation

### 3. Real-World Example: Complete Quiz Creation Flow

**Let's trace through a complete example:**

**User Action**: User wants to create a "Java Basics Quiz" with 5 questions

**1. Frontend Request**
```javascript
fetch('http://localhost:8765/quiz/create', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
        title: "Java Basics Quiz",
        categoryName: "Java",
        numQuestions: 5
    })
})
```

**2. API Gateway Processing**
```java
// Gateway receives request at /quiz/create
// Determines this should go to quiz-service
// Routes to http://localhost:8090/quiz/create
```

**3. Quiz Service Processing**
```java
@PostMapping("create")
public ResponseEntity<String> createQuiz(@RequestBody QuizDto quizDto) {
    // Extract: category="Java", numQuestions=5, title="Java Basics Quiz"
    
    // Call Question Service via Feign Client
    List<Integer> questions = quizInterface.getQuestionsForQuiz("Java", 5);
    
    // Create quiz with received question IDs
    Quiz quiz = new Quiz();
    quiz.setTitle("Java Basics Quiz");
    quiz.setQuestionIds(questions); // [1, 3, 7, 12, 15]
    
    // Save to database
    quizDao.save(quiz);
    
    return new ResponseEntity<>("Success", HttpStatus.CREATED);
}
```

**4. Feign Client Communication**
```java
// Feign Client creates HTTP request:
// GET http://localhost:8080/question/generate?categoryName=Java&numQuestions=5

// Question Service responds with:
// [1, 3, 7, 12, 15] (random question IDs from Java category)
```

**5. Database Operations**
```sql
-- Quiz Service saves quiz
INSERT INTO quiz (title, question_ids) 
VALUES ('Java Basics Quiz', '[1,3,7,12,15]');

-- Question Service provides questions
SELECT * FROM question WHERE id IN (1,3,7,12,15);
```

**6. Response Flow**
```
Question Service → Feign Client → Quiz Service → API Gateway → Client
```

**Final Result**: User receives confirmation that quiz was created successfully

### 4. Load Balancing in Action

**Scenario**: Multiple Question Service Instances

**Instance 1**: `localhost:8080` (Question Service)
**Instance 2**: `localhost:8081` (Question Service)  
**Instance 3**: `localhost:8082` (Question Service)

**Load Distribution Example:**
```
Request 1: Quiz Service calls getQuestionsForQuiz() → Instance 1 (8080)
Request 2: Quiz Service calls getQuestionsForQuiz() → Instance 2 (8081)
Request 3: Quiz Service calls getQuestionsForQuiz() → Instance 3 (8082)
Request 4: Quiz Service calls getQuestionsForQuiz() → Instance 1 (8080) // Round Robin
```

**Benefits of This Architecture:**
- **Scalability**: Can handle more concurrent quiz creations
- **Reliability**: If one instance fails, others continue working
- **Performance**: Requests are distributed, reducing response times
- **Maintenance**: Can update instances without downtime

## 🧪 Hands-On Testing and Exercises

### Understanding What We're Testing

Before diving into the commands, let's understand what we're testing and why. Our microservices architecture creates a complete quiz application where:

1. **Question Service** manages a database of questions
2. **Quiz Service** creates quizzes by selecting questions
3. **API Gateway** provides a single entry point
4. **Eureka** ensures services can find each other

### Exercise 1: Basic Service Health Check

**Objective**: Verify all services are running and healthy

**Step 1: Check Eureka Dashboard**
```bash
# Open in browser
http://localhost:8761
```
**Expected Result**: You should see all services (API-GATEWAY, QUESTION-SERVICE, QUIZ-SERVICE) showing as "UP"

**Step 2: Test Individual Service Health**
```bash
# Test Question Service directly
curl http://localhost:8080/question/allQuestions

# Test Quiz Service directly  
curl http://localhost:8090/quiz/create

# Test API Gateway
curl http://localhost:8765/question/allQuestions
```

**What This Tests**: Basic connectivity and service availability

### Exercise 2: Complete Quiz Creation Flow

**Objective**: Test the entire microservices workflow from start to finish

**Step 1: Create a Quiz**
```bash
curl -X POST http://localhost:8765/quiz/create \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Java Basics Quiz",
    "categoryName": "Java",
    "numQuestions": 5
  }'
```

**Expected Response**: `"Success"` with HTTP 201 status

**What Happens Behind the Scenes**:
1. API Gateway receives request
2. Routes to Quiz Service
3. Quiz Service calls Question Service via Feign Client
4. Question Service returns 5 random Java question IDs
5. Quiz Service creates quiz and saves to database

**Step 2: Verify Quiz Creation**
```bash
# Check if quiz was created (you'll need to check the database)
# Or create a simple endpoint to list quizzes
```

**Step 3: Get Quiz Questions**
```bash
curl -X POST http://localhost:8765/quiz/get/1
```

**Expected Response**: JSON array with 5 question objects (without correct answers)

**What This Tests**: 
- Service-to-service communication
- Feign Client functionality
- Data flow between services

### Exercise 3: Question Management

**Objective**: Test CRUD operations on questions

**Step 1: Add a New Question**
```bash
curl -X POST http://localhost:8765/question/add \
  -H "Content-Type: application/json" \
  -d '{
    "questionTitle": "What is Spring Boot?",
    "option1": "A Java framework",
    "option2": "A database",
    "option3": "An operating system",
    "option4": "A programming language",
    "rightAnswer": "A Java framework",
    "difficultylevel": "Easy",
    "category": "Java"
  }'
```

**Expected Response**: `"success"` with HTTP 201 status

**Step 2: Verify Question Addition**
```bash
# Get all questions to see the new one
curl http://localhost:8765/question/allQuestions

# Get questions by category
curl http://localhost:8765/question/category/Java
```

**What This Tests**: 
- Database operations
- API Gateway routing
- Service functionality

### Exercise 4: Quiz Submission and Scoring

**Objective**: Test the complete quiz lifecycle including scoring

**Step 1: Submit Quiz Answers**
```bash
curl -X POST http://localhost:8765/quiz/submit/1 \
  -H "Content-Type: application/json" \
  -d '[
    {"id": 1, "response": "extends"},
    {"id": 2, "response": "5"},
    {"id": 3, "response": "false"},
    {"id": 4, "response": "throw"},
    {"id": 5, "response": "It indicates that a method can be accessed without creating an instance of the class."}
  ]'
```

**Expected Response**: A number representing the score (e.g., `4` for 4 correct answers)

**What This Tests**:
- Inter-service communication for scoring
- Data validation
- Business logic execution

### Exercise 5: Load Balancing Demonstration

**Objective**: See load balancing in action

**Step 1: Start Multiple Question Service Instances**
```bash
# Terminal 1 - Instance 1
cd question-service
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8080"

# Terminal 2 - Instance 2  
cd question-service
mvn spring-boot.run.jvmArguments="-Dserver.port=8081"

# Terminal 3 - Instance 3
cd question-service
mvn spring-boot.run.jvmArguments="-Dserver.port=8082"
```

**Step 2: Check Eureka Dashboard**
- Open http://localhost:8761
- You should see 3 instances of QUESTION-SERVICE

**Step 3: Test Load Distribution**
```bash
# Make multiple requests and check which instance handles each
for i in {1..10}; do
    echo "Request $i:"
    curl -X POST http://localhost:8765/quiz/create \
        -H "Content-Type: application/json" \
        -d '{"title":"Load Test Quiz","categoryName":"Java","numQuestions":2}'
    echo -e "\n---"
    sleep 1
done
```

**Step 4: Monitor Instance Logs**
- Check each terminal to see which instance handles which request
- You should see requests distributed across instances

### Exercise 6: Error Handling and Resilience

**Objective**: Test how the system handles failures

**Step 1: Simulate Service Failure**
```bash
# Stop one Question Service instance
# Press Ctrl+C in one of the terminals
```

**Step 2: Continue Making Requests**
```bash
# The system should continue working with remaining instances
curl -X POST http://localhost:8765/quiz/create \
    -H "Content-Type: application/json" \
    -d '{"title":"Resilience Test","categoryName":"Java","numQuestions":3}'
```

**Step 3: Restart the Stopped Instance**
```bash
# Start the instance again
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8080"
```

**What This Tests**:
- Fault tolerance
- Load balancing with failed instances
- Service recovery

### Exercise 7: Performance Testing

**Objective**: Test system performance under load

**Step 1: Baseline Performance**
```bash
# Time a single request
time curl -X POST http://localhost:8765/quiz/create \
    -H "Content-Type: application/json" \
    -d '{"title":"Performance Test","categoryName":"Java","numQuestions":5}'
```

**Step 2: Concurrent Load Testing**
```bash
# Test with multiple concurrent requests
for i in {1..20}; do
    curl -X POST http://localhost:8765/quiz/create \
        -H "Content-Type: application/json" \
        -d "{\"title\":\"Concurrent Test $i\",\"categoryName\":\"Java\",\"numQuestions\":3}" &
done
wait
```

**Step 3: Monitor System Resources**
- Check CPU and memory usage
- Monitor database connections
- Watch Eureka dashboard for service health

### Exercise 8: Advanced Scenarios

**Objective**: Test edge cases and complex scenarios

**Scenario 1: Invalid Data**
```bash
# Test with invalid category
curl -X POST http://localhost:8765/quiz/create \
    -H "Content-Type: application/json" \
    -d '{"title":"Invalid Quiz","categoryName":"NonExistentCategory","numQuestions":5}'
```

**Scenario 2: Boundary Conditions**
```bash
# Test with 0 questions
curl -X POST http://localhost:8765/quiz/create \
    -H "Content-Type: application/json" \
    -d '{"title":"Zero Questions","categoryName":"Java","numQuestions":0}'

# Test with very large number
curl -X POST http://localhost:8765/quiz/create \
    -H "Content-Type: application/json" \
    -d '{"title":"Many Questions","categoryName":"Java","numQuestions":1000}'
```

**Scenario 3: Database Stress**
```bash
# Create many quizzes rapidly
for i in {1..50}; do
    curl -X POST http://localhost:8765/quiz/create \
        -H "Content-Type: application/json" \
        -d "{\"title\":\"Stress Test Quiz $i\",\"categoryName\":\"Java\",\"numQuestions\":3}"
done
```

### Exercise 9: Monitoring and Observability

**Objective**: Learn to monitor the system effectively

**Step 1: Enable Detailed Logging**
```properties
# Add to each service's application.properties
logging.level.com.tutorial=DEBUG
logging.level.org.springframework.cloud=DEBUG
```

**Step 2: Monitor Service Logs**
```bash
# Watch logs in real-time
tail -f question-service/logs/application.log
tail -f quiz-service/logs/application.log
```

**Step 3: Check Health Endpoints**
```bash
# Monitor service health
watch -n 5 'curl -s http://localhost:8080/actuator/health'
watch -n 5 'curl -s http://localhost:8090/actuator/health'
```

### Exercise 10: Troubleshooting Practice

**Objective**: Practice identifying and fixing common issues

**Scenario 1: Service Not Starting**
```bash
# Simulate port conflict
# Try to start two services on the same port
# Observe error messages and fix them
```

**Scenario 2: Database Connection Issues**
```bash
# Stop PostgreSQL temporarily
# Observe how services handle database unavailability
# Restart PostgreSQL and verify recovery
```

**Scenario 3: Network Issues**
```bash
# Block ports temporarily (if possible)
# Test service communication
# Verify error handling and recovery
```

### What You've Learned

After completing these exercises, you should understand:

1. **Service Discovery**: How Eureka helps services find each other
2. **Load Balancing**: How requests are distributed across instances
3. **Inter-Service Communication**: How Feign Client simplifies service calls
4. **API Gateway**: How it provides a single entry point
5. **Fault Tolerance**: How the system handles failures
6. **Performance**: How to test and optimize the system
7. **Monitoring**: How to observe and debug the system

### Next Steps

Once you're comfortable with these exercises:

1. **Add Authentication**: Implement JWT-based security
2. **Add Caching**: Implement Redis for better performance
3. **Add Message Queuing**: Use RabbitMQ for asynchronous communication
4. **Add Circuit Breakers**: Implement resilience patterns
5. **Add Distributed Tracing**: Use Sleuth and Zipkin
6. **Deploy to Cloud**: Move services to AWS, Azure, or GCP

## 🔍 Key Microservices Concepts Demonstrated

### 1. **Service Independence**
- Each service has its own database
- Services can be developed, deployed, and scaled independently
- Different teams can work on different services

### 2. **Service Discovery**
- Eureka handles service registration and discovery
- Services don't need to know each other's exact locations
- Automatic load balancing across service instances

### 3. **API Gateway Pattern**
- Single entry point for all clients
- Centralized routing and filtering
- Cross-cutting concerns handled in one place

### 4. **Inter-Service Communication**
- Feign Client for synchronous communication
- RESTful APIs for service interfaces
- Loose coupling between services

### 5. **Database per Service**
- Each service owns its data
- No shared database dependencies
- Independent data evolution

## 🚀 Advanced Features You Can Add

### 1. **Circuit Breaker Pattern**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-circuitbreaker-resilience4j</artifactId>
</dependency>
```

### 2. **Distributed Tracing**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-sleuth</artifactId>
</dependency>
```

### 3. **Configuration Management**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-config</artifactId>
</dependency>
```

### 4. **Message Queuing**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

## 🐛 Troubleshooting and Common Issues

### Understanding Common Microservices Problems

Microservices architecture introduces complexity, and with complexity comes potential issues. Let's understand the most common problems and how to solve them.

### 1. **Service Registration Issues**

**Problem**: Service appears as "DOWN" or doesn't register with Eureka

**Symptoms**:
- Service shows as "DOWN" in Eureka dashboard
- Service doesn't appear in the registry
- Other services can't find the service

**Root Causes and Solutions**:

**A. Eureka Server Not Running**
```bash
# Check if Eureka is running
curl http://localhost:8761/actuator/health

# If not running, start it first
cd service-registry
mvn spring-boot:run
```

**B. Service Configuration Issues**
```properties
# Check these in your service's application.properties
spring.application.name=question-service  # Must match exactly
server.port=8080                         # Must be unique
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

**C. Network Connectivity**
```bash
# Test connectivity to Eureka server
telnet localhost 8761

# Check firewall settings
# Ensure no antivirus is blocking connections
```

**Debugging Steps**:
1. Check service logs for registration errors
2. Verify Eureka server is accessible
3. Check service configuration
4. Restart the service

### 2. **Database Connection Problems**

**Problem**: Service can't connect to PostgreSQL

**Symptoms**:
- Service fails to start
- Database-related errors in logs
- JPA/Hibernate errors

**Common Solutions**:

**A. PostgreSQL Not Running**
```bash
# Windows
net start postgresql-x64-15

# Linux/Mac
sudo systemctl start postgresql
sudo service postgresql start
```

**B. Database Doesn't Exist**
```sql
-- Connect to PostgreSQL
psql -U postgres

-- List databases
\l

-- Create missing database
CREATE DATABASE questiondb;
CREATE DATABASE quizdb;
```

**C. Wrong Credentials**
```properties
# Check in application.properties
spring.datasource.username=postgres
spring.datasource.password=0000
spring.datasource.url=jdbc:postgresql://localhost:5432/questiondb
```

**D. Port Conflicts**
```bash
# Check if PostgreSQL is running on correct port
netstat -an | findstr 5432  # Windows
netstat -an | grep 5432     # Linux/Mac
```

### 3. **Port Conflicts and Service Startup Issues**

**Problem**: "Port already in use" error

**Symptoms**:
- Service fails to start
- "Address already in use" error
- Port conflict messages

**Solutions**:

**A. Find Process Using Port**
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

**B. Change Service Port**
```properties
# In application.properties
server.port=8081  # Change to available port
```

**C. Use Dynamic Port Assignment**
```properties
# Let Spring Boot choose available port
server.port=0
```

### 4. **Feign Client Communication Problems**

**Problem**: Services can't communicate with each other

**Symptoms**:
- "Connection refused" errors
- Service not found errors
- Timeout errors

**Root Causes**:

**A. Service Name Mismatch**
```java
// In QuizInterface.java - must match exactly
@FeignClient("QUESTION-SERVICE")  // Must match Eureka registration
public interface QuizInterface {
    // ...
}
```

**B. Target Service Not Running**
```bash
# Check if service is running
curl http://localhost:8080/actuator/health

# Check Eureka dashboard
http://localhost:8761
```

**C. Endpoint URL Mismatch**
```java
// Ensure endpoint paths match exactly
@GetMapping("question/generate")  // Must match Question Service endpoint
ResponseEntity<List<Integer>> getQuestionsForQuiz(
    @RequestParam String categoryName, 
    @RequestParam Integer numQuestions
);
```

**Debugging Feign Issues**:
```properties
# Add to application.properties for detailed logging
logging.level.com.tutorial.quizservice.feign=DEBUG
logging.level.org.springframework.cloud.openfeign=DEBUG
```

### 5. **API Gateway Routing Issues**

**Problem**: Gateway can't route requests to services

**Symptoms**:
- 404 errors from gateway
- Requests not reaching target services
- Gateway timeout errors

**Solutions**:

**A. Check Service Discovery**
```properties
# In gateway application.properties
spring.cloud.gateway.discovery.locator.enabled=true
spring.cloud.gateway.discovery.locator.lower-case-service-id=true
```

**B. Verify Service Names**
```properties
# Ensure service names are consistent
spring.application.name=question-service  # In Question Service
spring.application.name=quiz-service      # In Quiz Service
spring.application.name=api-gateway       # In API Gateway
```

**C. Test Direct Service Access**
```bash
# Test if service is accessible directly
curl http://localhost:8080/question/allQuestions
curl http://localhost:8090/quiz/create
```

### 6. **Load Balancing Issues**

**Problem**: Load balancing not working as expected

**Symptoms**:
- All requests go to same instance
- Uneven distribution of load
- Some instances not receiving requests

**Solutions**:

**A. Verify Multiple Instances**
```bash
# Start multiple instances on different ports
# Instance 1
cd question-service
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8080"

# Instance 2 (in new terminal)
cd question-service
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8081"
```

**B. Check Eureka Dashboard**
- Ensure all instances show as "UP"
- Verify instance IDs are different
- Check that all instances are registered

**C. Test Load Distribution**
```bash
# Make multiple requests and check logs
for i in {1..10}; do
    curl -X POST http://localhost:8765/quiz/create \
        -H "Content-Type: application/json" \
        -d '{"title":"Test Quiz","categoryName":"Java","numQuestions":3}'
    echo "Request $i completed"
done
```

### 7. **Performance and Scalability Issues**

**Problem**: System becomes slow under load

**Symptoms**:
- High response times
- Timeout errors
- Service unavailability

**Solutions**:

**A. Add More Service Instances**
```bash
# Scale Question Service
cd question-service
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8082"
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8083"
```

**B. Optimize Database Queries**
```java
// Add indexes to frequently queried fields
@Query("SELECT q FROM Question q WHERE q.category = ?1 ORDER BY RANDOM() LIMIT ?2")
List<Question> findRandomQuestionsByCategory(String category, int limit);
```

**C. Implement Caching**
```xml
<!-- Add caching dependency -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
```

### 8. **Monitoring and Debugging Tools**

**Essential Tools for Troubleshooting**:

**A. Eureka Dashboard**
- URL: http://localhost:8761
- Shows all registered services
- Displays service health status
- Lists service instances

**B. Service Health Endpoints**
```bash
# Check service health
curl http://localhost:8080/actuator/health
curl http://localhost:8090/actuator/health
curl http://localhost:8765/actuator/health
```

**C. Application Logs**
```properties
# Enable detailed logging
logging.level.com.tutorial=DEBUG
logging.level.org.springframework.cloud=DEBUG
logging.level.org.springframework.web=DEBUG
```

**D. Database Monitoring**
```sql
-- Check active connections
SELECT * FROM pg_stat_activity;

-- Check table sizes
SELECT schemaname, tablename, pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables WHERE schemaname = 'public';
```

### 9. **Prevention Best Practices**

**To Avoid Common Issues**:

1. **Always Start Services in Order**:
   - Eureka Server → Question Service → Quiz Service → API Gateway

2. **Use Consistent Naming**:
   - Service names must match exactly across all configurations

3. **Monitor Service Health**:
   - Regularly check Eureka dashboard
   - Monitor service logs
   - Set up health check alerts

4. **Test Incrementally**:
   - Test each service individually before testing integration
   - Verify database connections separately
   - Test service discovery step by step

5. **Keep Dependencies Updated**:
   - Use compatible Spring Boot and Spring Cloud versions
   - Regularly update dependencies
   - Test with new versions in development first

## 📚 Learning Resources

### Official Documentation
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Netflix Eureka Documentation](https://github.com/Netflix/eureka)

### Additional Reading
- "Building Microservices" by Sam Newman
- "Spring Microservices in Action" by John Carnell
- "Microservices Patterns" by Chris Richardson

## 🤝 Contributing

Feel free to contribute to this tutorial by:
- Reporting bugs
- Suggesting improvements
- Adding new features
- Improving documentation

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- Netflix for Eureka service discovery
- The open-source community for various libraries and tools

---

**Happy Learning! 🎉**

If you find this tutorial helpful, please give it a ⭐ and share it with others who might benefit from it.
