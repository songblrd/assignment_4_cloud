# Assignment 3: Cloud-Native E-Commerce Store

A React storefront backed by four Spring Boot microservices and one PostgreSQL database, all running in Docker.

# Steps:
download the zipped folder
extract it
open in vscode
open a new terminal

## Run it

Only Docker Desktop is needed (no local JDK, Maven, Node or PostgreSQL).


docker compose up --build

Then open **http://localhost:3000**.

The first build takes a few minutes (Maven and npm download dependencies inside Docker). If a service starts before the database is ready, it restarts on its own (`restart: on-failure`).

## Team and service ownership

| Service           | Owner |
|-------------------|-------|
| product-service   | Marianne Moyo |
| order-service     | Marianne Moyo |
| inventory-service | Stryfe Vidmar |
| cart-service      | Aaron Sieunarine |
| frontend          | Marianne Moyo (built with AI assistance, as the assignment allows) |
