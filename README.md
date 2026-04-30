# Project Description
This project is for UIC CS 480 course for the Spring 2026 term. The website will be implemented with Typescript and React. The backend will be implemented with Spring Boot and Java. The purpose of the project is to create a web application that allows users to buy, view, and manage their tickets for movies.

# Project Structure
The project has these main folders:
- `Frontend`: This folder contains the React frontend code for the project.
- `Backend`: This folder contains the Spring Boot backend code for the project.
- `ER Model`: This folder contains the ER model for the project.
- `SQL Scripts`: This folder contains the SQL scripts for creating the database and tables for the project. As well as inserting some sample data into the database.
- `hash_generator`: This folder contains a simple Java program to generate bcrypt hashed passwords using Spring Security for admin accounts that must be manually inserted into the database. This ensures that admin accounts are created by authorized users and that passwords are securely hashed. It can also be used to generate a guest account.

# Running the Project
## Frontend
### Set up `.env.local`
1. example.env.local in the `Frontend` folder and change the file name to `.env.local`. 
2. Change the `VITE_URL` variable to match the URL of your backend. For example, if you are running the backend on localhost with the default port, the URL would be `http://localhost:8080`.
### Running the frontend
To run the frontend, navigate to the `Frontend` folder and run the following:
- `npm install` to install the dependencies
- `npm run dev` to start the development server

## Backend
To run the backend, navigate to the `Backend` folder and do the following:
### Set up `application.properties`
1. Go to `example.application.properties` in `Backend\src\main\resources` and change the file name to `application.properties`. 
2. Change the database username and password to match your database credentials. 
3. Change the database URL to match your database URL. For example, if you are using PostgreSQL and your database is running on localhost with the default port, the URL would be `jdbc:postgresql://localhost:5432/your_database_name`.
4. For the JWT secret key, we used the HS256 algorithm for our 256-bit secret key. There are online tools that can generate these secret keys, but you should do your due diligence to ensure they are safe to use.
5. set `guest.email`, which you can add manually or with `hash_generator`. This is because the `Backend` requires it to allow guests to book tickets without their card numbers being stored.
### Running the backend
**Recommended**: Install Maven locally as we have had some issues with the wrapper. You can download Maven from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi) and download the binary zip archive.
1. `./mvnw clean install` to build the project and install the dependencies
    - Note: If you already have Maven installed, you can also run `mvn clean install`
2. `./mvnw spring-boot:run` to start the Spring Boot application
    - Note: If you already have Maven installed, you can also run `mvn spring-boot:run`

**Note**: Some IDEs like IntelliJ can automatically detect the Maven project and allow you to run the Spring Boot application directly from the IDE.

## hash_generator
To run the hash_generator, navigate to the `hash_generator` folder and configure `example.application.properties` with your database credentials and the admin email and password you want to use. By default, guest account insertion is disabled. Set `insert_guest_client=true` to enable; you will need at least one guest account for the Backend to work. Make sure the file is named `application.properties`. Then, run the following:
1. `mvn compile` to compile the Java program
2. `mvn exec:java` to run the Java program and generate the bcrypt hashed password

This should automatically insert the admin account into the database with the provided email and the hashed password. You can then use this account to test the admin functionalities of the website.

**Note**: We <u>do not allow registration of admin accounts</u> on the website for security reasons, so this is the only way to create admin accounts. Only regular user accounts can be created through the website.

# ER Model
Here is the ER model for the project:

![ER Model](ER%20Model/CS%20480%20Group%2018%20ER%20Model.png)

If this is hard to see, there is an ER model created with [draw.io](https://www.drawio.com/) in the ER Model folder. There is also a PNG version of the ER model in the same folder.

# Project Limitations
- JWT token is stored in local storage, which is not ideal as storing it in an HttpOnly cookie would've been a lot better
- `CorsConfig` and `SecurityFilters` are not maintained/updated properly
