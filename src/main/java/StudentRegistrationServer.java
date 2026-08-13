import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class StudentRegistrationServer {
    public static void main(String[] args) throws IOException {
        int port = 8000;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/register", new RegisterHandler());
        server.setExecutor(null);
        System.out.println("Student registration server is running at http://localhost:" + port + "/register");
        server.start();
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                sendForm(exchange);
            } else if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                handleRegistration(exchange);
            } else {
                exchange.sendResponseHeaders(405, 0);
                exchange.getResponseBody().write("Method Not Allowed".getBytes(StandardCharsets.UTF_8));
                exchange.close();
            }
        }

        private void sendForm(HttpExchange exchange) throws IOException {
            String body = "<div class='hero'>" +
                    "<div class='pill'>Campus Admission Portal</div>" +
                    "<h2>College Student Registration</h2>" +
                    "<p class=\"subtitle\">Register new students quickly, clearly, and securely.</p>" +
                    "</div>" +
                    "<form method='post' action='/register'>" +
                    "<label>Student ID</label><input type='text' name='student_id' required pattern='[0-9]+' inputmode='numeric' placeholder='e.g. 123456' title='Student ID must contain only numbers'>" +
                    "<label>Name</label><input type='text' name='name' required pattern='[A-Za-z ]+' placeholder='Full name' title='Name must contain letters only'>" +
                    "<label>Email</label><input type='email' name='email' required placeholder='you@example.edu'>" +
                    "<div class='field-row'>" +
                    "<div class='field'><label>12th Mark (in percentage)</label><input type='number' name='twelfth_mark_percentage' required min='0' max='100' step='0.01' placeholder='e.g. 88.5'></div>" +
                    "<div class='field'><label>Course</label><input type='text' name='course' required pattern='[A-Za-z ]+' placeholder='Computer Science' title='Course must contain letters only'></div>" +
                    "</div>" +
                    "<label>Year</label><input type='text' name='year' required pattern='[A-Za-z0-9 ]+' placeholder='e.g. 2nd Year' title='Year must contain letters, numbers, or spaces only'>" +
                    "<button type='submit'>Register Student</button>" +
                    "</form>";
            String html = pageTemplate("College Student Registration", body);
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private String pageTemplate(String title, String bodyContent) {
            return "<!DOCTYPE html>" +
                "<html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'>" +
                "<title>" + title + "</title>" +
                "<style>body{font-family:Inter, system-ui, -apple-system, 'Segoe UI', Roboto, 'Helvetica Neue', Arial; background:linear-gradient(135deg, rgba(4,10,24,0.82) 0%, rgba(6,24,44,0.78) 45%, rgba(96,36,0,0.66) 100%), url('https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=1600&q=80') center/cover no-repeat; color:#fff8f0; margin:0; padding:24px; min-height:100vh;}" +
                ".card{max-width:760px;margin:40px auto;background:rgba(8,14,29,0.72);padding:32px;border-radius:24px;box-shadow:0 30px 70px rgba(0,0,0,0.45);border:1px solid rgba(255,255,255,0.15);backdrop-filter:blur(16px);-webkit-backdrop-filter:blur(16px);}" +
                ".hero{margin-bottom:20px;padding-bottom:16px;border-bottom:1px solid rgba(255,255,255,0.12);}" +
                ".pill{display:inline-block;padding:6px 12px;border-radius:999px;background:rgba(255,122,0,0.2);color:#ffd4aa;font-size:.8rem;font-weight:700;letter-spacing:.08em;text-transform:uppercase;margin-bottom:10px;}" +
                "h2{margin:0 0 8px 0;color:#ffb25f;font-size:1.7rem;}" +
                ".subtitle{color:rgba(255,248,240,0.86);margin:0 0 8px 0;line-height:1.5;}" +
                "form{display:flex;flex-direction:column;gap:10px;}" +
                "label{display:block;margin-top:4px;color:rgba(255,248,240,0.95);font-weight:600;}" +
                ".field-row{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:14px;}" +
                ".field{display:flex;flex-direction:column;}" +
                "input[type=text],input[type=email],input[type=number]{width:100%;padding:12px 13px;margin-top:8px;border-radius:12px;border:1px solid rgba(255,122,0,0.24);background:rgba(10,10,10,0.78);color:#fff3e6;transition:box-shadow .18s,transform .12s,border-color .18s;box-sizing:border-box;}" +
                "input::placeholder{color:rgba(255,243,230,0.48);}input:focus{outline:none;box-shadow:0 12px 28px rgba(255,122,0,0.18);border-color:#ff9f3f;transform:translateY(-1px);}" +
                "button{width:100%;padding:13px;margin-top:16px;border:none;border-radius:12px;background:linear-gradient(90deg,#ff7a00,#ff4d00);color:#fffdf9;font-weight:800;cursor:pointer;box-shadow:0 14px 32px rgba(255,77,0,0.28);transition:transform .12s,opacity .12s;}button:hover{transform:translateY(-2px);opacity:0.98;}" +
                "a{color:#ffd09f;text-decoration:none;}a:hover{text-decoration:underline;}" +
                "@media (max-width:520px){.card{margin:20px;padding:18px}.field-row{grid-template-columns:1fr;}}" +
                "</style></head><body><div class=\"card\">" + bodyContent + "</div></body></html>";
        }

        private void handleRegistration(HttpExchange exchange) throws IOException {
            String body = readRequestBody(exchange);
            Map<String, String> params = parseForm(body);
            String studentId = params.getOrDefault("student_id", "").trim();
            String name = params.getOrDefault("name", "").trim();
            String email = params.getOrDefault("email", "").trim();
            String twelfthMarks = params.getOrDefault("twelfth_mark_percentage", "").trim();
            String course = params.getOrDefault("course", "").trim();
            String year = params.getOrDefault("year", "").trim();

            String response;
            try {
                validateInputs(studentId, name, course, year, twelfthMarks);
                insertStudent(studentId, name, email, course, year, twelfthMarks);
                String bodySuccess = "<h2>Registration successful!</h2>" +
                        "<p class=\"subtitle\">Student <strong>" + escapeHtml(name) + "</strong> was registered successfully.</p>" +
                        "<p><a href=\"/register\">Register another student</a></p>";
                response = pageTemplate("Success", bodySuccess);
            } catch (Exception e) {
                String bodyError = "<h2>Registration failed</h2>" +
                        "<p class=\"subtitle\">Error: " + escapeHtml(e.getMessage()) + "</p>" +
                        "<p><a href=\"/register\">Back to form</a></p>";
                response = pageTemplate("Error", bodyError);
            }

            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private String readRequestBody(HttpExchange exchange) throws IOException {
            StringBuilder builder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
            }
            return builder.toString();
        }

        private Map<String, String> parseForm(String body) throws IOException {
            Map<String, String> params = new HashMap<>();
            for (String pair : body.split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8.name());
                String value = parts.length > 1
                        ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8.name())
                        : "";
                params.put(key, value);
            }
            return params;
        }

        private void validateInputs(String studentId, String name, String course, String year, String twelfthMarks) {
            if (studentId.isEmpty() || !studentId.matches("\\d+")) {
                throw new IllegalArgumentException("Student ID must contain only numbers.");
            }
            if (name.isEmpty() || !name.matches("[A-Za-z ]+")) {
                throw new IllegalArgumentException("Name must contain letters and spaces only.");
            }
            if (twelfthMarks.isEmpty() || !twelfthMarks.matches("\\d{1,3}(\\.\\d{1,2})?")) {
                throw new IllegalArgumentException("12th mark percentage must be a number between 0 and 100.");
            }
            double percentage = Double.parseDouble(twelfthMarks);
            if (percentage < 0 || percentage > 100) {
                throw new IllegalArgumentException("12th mark percentage must be between 0 and 100.");
            }
            if (course.isEmpty() || !course.matches("[A-Za-z ]+")) {
                throw new IllegalArgumentException("Course must contain letters and spaces only.");
            }
            if (year.isEmpty() || !year.matches("[A-Za-z0-9 ]+")) {
                throw new IllegalArgumentException("Year must contain letters, numbers, and spaces only.");
            }
        }

        private void insertStudent(String studentId, String name, String email, String course, String year, String twelfthMarks)
                throws ClassNotFoundException, SQLException {
            // Update these values for your MySQL database
            String dbUrl = "jdbc:mysql://localhost:3306/college?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            String dbUser = "root";
            String dbPassword = "mysql";

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC driver not found. Please add the MySQL Connector/J library to the classpath.");
            }

            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {
                String sql = "INSERT INTO students (student_id, name, email, course, year, twelfth_mark_percentage) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, studentId);
                    stmt.setString(2, name);
                    stmt.setString(3, email);
                    stmt.setString(4, course);
                    stmt.setString(5, year);
                    stmt.setDouble(6, Double.parseDouble(twelfthMarks));
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                if (e.getMessage() != null && e.getMessage().contains("Unknown column")) {
                    try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {
                    
                        String sql = "INSERT INTO students (student_id, name, email, course, year, twelfth_mark_percentage) VALUES (?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                            stmt.setString(1, studentId);
                            stmt.setString(2, name);
                            stmt.setString(3, email);
                            stmt.setString(4, course);
                            stmt.setString(5, year);
                            stmt.setDouble(6, Double.parseDouble(twelfthMarks));
                            stmt.executeUpdate();
                        }
                    }
                } else {
                    throw e;
                }
            }
        }

        private String escapeHtml(String text) {
            return text.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
        }
    }
}
