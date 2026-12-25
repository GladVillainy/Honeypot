# HONEYPOT

A honeypot is a server that looks vulnerable on purpose. It is a trap for intruders who try to find information in a system. The idea is that the honeypot gets attacked before the real systems, so you find out early. It logs every attempt, so you can see things like the IP address, username and password the intruder used.

## My vision with the project
My vision was to learn more about networking by building a honeypot myself. I wanted to see how a honeypot is built, what it logs, and how TCP and ports work.

I am interested in networking, and I think protecting the network is a big part of it, so there are no intruders, no downtime and no stolen data. A honeypot helps with that, because it is a trap that shows you when someone is trying to get in. I also just thought it was a fun project.

---

# Architecture

## System Overview
The honeypot listens on TCP port 2323. When a client connects, it gets a fake login that asks for a username and a password. It does not matter what the client types, the answer is always "Login incorrect".

Each attempt is made into a Connection entity, and the DAO saves it in the database.

When the program starts, it prints the most used IPs, usernames, passwords and combinations.

---

# Technologies used

### Language and build
- Java 17
- Maven

### Database and persistence
- PostgreSQL
- Hibernate
- Hibernate HikariCP

### Utilities and logging
- Lombok
- SLF4J
- Logback

### Testing
- JUnit Jupiter
- Hamcrest
- Testcontainers

---

## Key Design Decisions

**Project structure**

The project is built with object-oriented programming (OOP), and I have split the code up so each class has its own job. `Honeypot` handles the network and the fake login, `Connection` is the login attempt, and the DAO classes talk to the database.

The OOP concepts I use are inheritance, interfaces and generics:
- `ConnectionDAO` inherits from `GenericDAO`, so I did not have to write the create method again. It only adds the statistics.
- `Connection` implements the interface `IEntity`, because `GenericDAO` only works with classes that do.
- `GenericDAO` is generic, so I can use it again if I add more entities.

**Database instead of a log file**

I save the login attempts in a database, because a database is meant to keep data. It is also easier to sort and count the attempts, and I need that for the statistics.

It also makes the project easier to expand. I could add more tables later, for example to show which country an IP address belongs to.

**Only reachable from my own computer**

This is a learning project and an experiment, not a real honeypot for a company. I did not think it would be responsible to open a port to the internet, so it only accepts connections from the computer it runs on.

---

# Important Entities

## Connection
A Connection is the intruder, or client, trying to access the honeypot. Every login attempt is saved as one Connection.
### Attributes
* id
* ip
* loginName
* password
* timeStamp
