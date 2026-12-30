Compile (JDK 17+), from this folder:
  javac -d out src/com/ticket/*/*.java
Run app:
  java -cp out com.ticket.main.TicketApp
Run tests:
  java -cp out com.ticket.test.TestRunner
Run website (from this folder, after compiling):
  java -cp out com.ticket.web.WebServer
  open http://localhost:8080
