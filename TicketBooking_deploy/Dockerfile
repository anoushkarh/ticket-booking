FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY . .
RUN javac -d out src/com/ticket/*/*.java
CMD ["java", "-cp", "out", "com.ticket.web.WebServer"]
