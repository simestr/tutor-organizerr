# Органайзер репетитора

Запуск (в папке проекта, нужны JDK 21, Maven и Docker):

1. `docker compose up -d`                          — база данных
2. `mvn clean install`                             — сборка
3. `mvn -f server/pom.xml spring-boot:run`         — сервер (оставить работать)
4. `mvn -f client/pom.xml exec:java`               — клиент (в новом терминале)
