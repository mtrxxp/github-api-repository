# GitHub Repository API

A Spring Boot application that acts as a proxy for GitHub API v3, providing a simplified endpoint to list user
repositories with branch information.

## Description

This application exposes an API endpoint that retrieves all non-fork repositories for a given GitHub user, including
repository name, owner login, and branch details (name and last commit SHA) for each repository.

## Requirements

- Java 24
- Maven 3.6+

## Technology Stack

- Java 21
- Spring Boot 4.0.0
- Maven

## Building the Application

  ```bash
  mvn clean install

  Running the Application

  mvn spring-boot:run

  The application will start on http://localhost:8080 by default.

  API Endpoints

  Get User Repositories

  Endpoint: GET /users/{username}/repositories

  Headers:
  - Accept: application/json (optional, but recommended)

  Success Response (200 OK):

  [
    {
      "name": "repository-name",
      "ownerLogin": "username",
      "branches": [
        {
          "name": "main",
          "lastCommitSha": "abc123def456..."
        },
        {
          "name": "develop",
          "lastCommitSha": "789ghi012jkl..."
        }
      ]
    }
  ]

  Response includes:
  - name - Repository name
  - ownerLogin - Owner login
  - branches - List of branches with:
    - name - Branch name
    - lastCommitSha - Last commit SHA

  Note: Only non-fork repositories are returned.

  Error Response (404 Not Found):

  When the GitHub user does not exist:

  {
    "status": 404,
    "message": "User 'username' not found"
  }

  Example Usage

  Using curl

  # Get repositories for existing user
  curl -H "Accept: application/json" http://localhost:8080/users/octocat/repositories

  # Get repositories for non-existing user (returns 404)
  curl -H "Accept: application/json" http://localhost:8080/users/nonexistentuser123456/repositories

  Using Postman

  1. Create a new GET request
  2. URL: http://localhost:8080/users/octocat/repositories
  3. (Optional) Add header: Accept: application/json
  4. Click Send

  Using Browser

  Simply navigate to:
  http://localhost:8080/users/octocat/repositories

  Running Tests

  The application includes integration tests using WireMock to emulate the GitHub API:

  mvn test

  Test Coverage

  - Returns non-fork repositories with branches for existing users
  - Returns 404 error for non-existing users
  - Returns empty list when user has only forked repositories
  - Returns empty list when user has no repositories

  Configuration

  The application can be configured via src/main/resources/application.properties:

  spring.application.name=github-repository-api
  github.api.url=https://api.github.com

  Configuration options:
  - github.api.url - GitHub API base URL (default: https://api.github.com)

  Architecture

  The application follows a simple Controller/Service/Client architecture:

  - Controller Layer (GithubController) - Handles HTTP requests and responses
  - Service Layer (GithubService) - Contains business logic for filtering and transforming data
  - Client Layer (GithubClient) - Communicates with the GitHub API

  All classes are located in a single package com.github.api with appropriate access modifiers.

  Key Components

  - DTOs: RepositoryDto, BranchDto, ErrorResponse - Data transfer objects for API responses
  - Domain Models: Repository, Branch, Owner, Commit - Business models for GitHub API responses
  - Exceptions: UserNotFoundException, UnsupportedMediaTypeException - Custom exceptions
  - Exception Handler: GlobalExceptionHandler - Centralized exception handling

  Project Structure

  github-repository-api/
  ├── pom.xml
  ├── README.md
  └── src/
      ├── main/
      │   ├── java/com/github/api/
      │   │   ├── GithubRepositoryApiApplication.java
      │   │   ├── GithubController.java
      │   │   ├── GithubService.java
      │   │   ├── GithubClient.java
      │   │   ├── GlobalExceptionHandler.java
      │   │   ├── RepositoryDto.java
      │   │   ├── BranchDto.java
      │   │   ├── ErrorResponse.java
      │   │   ├── Repository.java
      │   │   ├── Branch.java
      │   │   ├── UserNotFoundException.java
      │   │   └── UnsupportedMediaTypeException.java
      │   └── resources/
      │       └── application.properties
      └── test/
          └── java/com/github/api/
              └── GithubRepositoryApiIntegrationTest.java

  Development Notes

  - No pagination support (neither in exposed endpoint nor in GitHub API consumption)
  - No security implementation
  - No WebFlux - uses traditional Spring MVC with RestTemplate
  - Uses Java Records for immutable data classes
  - Integration tests use WireMock (no mocks)
  - All business logic classes use package-private access modifiers

  GitHub API Reference

  This application uses the following GitHub API v3 endpoints:
  - GET /users/{username}/repos - List user repositories
  - GET /repos/{owner}/{repo}/branches - List repository branches

  API Documentation: https://developer.github.com/v3

  Troubleshooting

  Port 8080 already in use

  Change the port in application.properties:
  server.port=8081

  Tests failing

  Ensure WireMock can bind to port 8089. If port is in use, modify the test class @WireMockTest(httpPort = 8089)
  annotation.

  GitHub API rate limiting

  GitHub API has rate limits for unauthenticated requests (60 requests per hour per IP). If you hit the limit, wait an
  hour or configure GitHub authentication token.