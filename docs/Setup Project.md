# Setup project backend

---

## Tools 

- JDK17
- MySQL
- Docker
- IntelliJ (Community/Ultimate)

## Project summary


```
Capstone.DHop.Site.BE
│├── docs
│ ├── Setup Project.md
│ ├── docker
│ │ └── docker.md
│ └── sequence
│ └── Token-based Authentication with Device Awareness.puml
│ │
│ └── main
│ │
│ └── java/capstone/dhop/site
│ ├── service                               -- Service layer handle, bussiness logic
│ │ ├── AuthService.java
│ │ └── TokenService.java
│ │
│ ├── repository                            -- Repository DAO 
│ │ ├── RefreshTokenRepository.java
│ │ ├── RoleRepository.java
│ │ └── UserRepository.java
│ │
│ ├── model                                  -- Model folder represent for actor, use cases
│ │ ├── AbstractBaseModel.java
│ │ ├── RefreshToken.java
│ │ ├── Role.java
│ │ └── User.java
│ │
│ ├── exception                              -- Exception folder, every exception handle in here
│ │ ├── ApplicationException.java
│ │ ├── ErrorConstant.java
│ │ └── GlobalHandlerException.java
│ │
│ ├── dto                                   -- DTO: response and request dto model
│ │ ├── ResponseError.java
│ │ ├── request
│ │ │ ├── AuthRequest.java
│ │ │ ├── IntrospectRequest.java
│ │ │ ├── LogoutRequest.java
│ │ │ └── RefreshTokenRequest.java
│ │ └── response
│ │ ├── AuthResponse.java
│ │ └── IntrospectResponse.java
│ │
│ ├── controller                             -- RESTful controller
│ │ └── AuthController.java
│ │
│ ├── constant                               -- define constant of the application
│ │ ├── ApplicationConstant.java
│ │ └── ApplicationProperties.java
│ │
│ ├── configuration                          -- Configuration for application
│ │ ├── ApplicationDataInitializer.java
│ │ ├── SwaggerConfiguration.java
│ │ ├── security
│ │ │ ├── ApplicationJwtDecoder.java
│ │ │ ├── ApplicationJwtEntrypoint.java
│ │ │ └── SecurityConfiguration.java
│ │ └── websocket
│ │ └── WebSocketConfiguration.java
│ │
│ └── Application.java
│
── resources
│ │ └── application.yaml                      -- File setup
│
└── pom.xml                                   -- File dependency 

```

