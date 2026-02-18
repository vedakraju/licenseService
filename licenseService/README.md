#  License Service API

A Spring Boot microservice that manages user accounts and content licensing, using PostgreSQL and Liquibase for schema management. Dockerized for easy setup and deployment.

---

##  Dockerized Setup

This project runs entirely inside Docker. It includes:

-  Spring Boot App (`licenseservice-app`)
-  PostgreSQL DB (`license_db_container`)
-  Liquibase-based schema migration

---

##  Quick Start

###  Prerequisites

- [Docker](https://www.docker.com/products/docker-desktop) installed
- [Docker Compose](https://docs.docker.com/compose/) installed (included in Docker Desktop)

---

###  Run the Application

From the project root, run: LicenseServiceApplication if you have the IDE,Maven/Java setup 
you can unzip it
Run : docker compose up --build
Accesses the app at http://localhost:8181

if no Maven/Java setup you need to run the licenseservice-app.tar and build docker image 
Steps
docker load -i licenseservice-app.tar
docker compose up or
docker compose up --build

### Application Related Information
After startup, the application will be available at:
http://localhost:8181

 API Endpoints
 Authentication is required for most endpoints via JWT. See /login/loginUser.

 User Endpoints
    Method	Endpoint	        Description
    POST	/users/createUser	Create a new user (no auth required)
    Sample Request Body:
    json
    {
      "username": "Veda",
      "password": "welcome123",
      "role": "ADMIN"
    }

 Login Endpoint
    Method	Endpoint	        Description
    POST	/login/loginUser	Get JWT token for a user (no auth required)
     Sample Request Body:
    {
      "username": "Veda",
      "password": "welcome123"
    }
     Returns: A JWT token
     401 Unauthorized: if username/password is incorrect

 Content Endpoints
    Method	Endpoint	            Description
    POST	/content/addContent	    Add content (ADMIN only)
     Sample Request Body:
    json
    {
      "contentId": "avatar",
      "userId": 2
    } userId is the primary key I'd of the user we can get this from the users table
     Headers:
    Authorization: Bearer <your_jwt_token>
 
 License Endpoint
    Method	Endpoint	        Description
    GET	/license/isEntitled	    Check if a user is entitled to content (ADMIN only)
     Query Params: 
     contentId=avatar
     Headers:
     Authorization: Bearer <your_jwt_token>
     Returns: true or false

 Connecting to the Database (Optional)
    You can connect to PostgreSQL using pgAdmin 
    Field	Value
    Host	localhost
    Port	5433
    Database	license_db
    Username	hand_db_admin
    Password	welcome123
