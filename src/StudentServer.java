 
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.sql.*;
import java.util.*;

public class StudentServer {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        // ADD STUDENT
        server.createContext("/addStudent", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*"
            );
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
        return;
            }


            String response;
                int statusCode = 200;


            try {
                Map<String, String> values = readData(exchange);

                int id = Integer.parseInt(values.get("id"));
                String name = values.get("name");
                int age = Integer.parseInt(values.get("age"));
                String course = values.get("course");
                int marks = Integer.parseInt(values.get("marks"));

                try (Connection con = getConnection()) {

                    String sql =
                        "INSERT INTO students VALUES (?, ?, ?, ?, ?)";

                    try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                        ps.setInt(1, id);
                        ps.setString(2, name);
                        ps.setInt(3, age);
                        ps.setString(4, course);
                        ps.setInt(5, marks);

                        ps.executeUpdate();
                    }
                }

                response = "Student Saved Successfully!";

            } catch (Exception e) {
                e.printStackTrace();
                        statusCode = 500;

                response = "Error: " + e.getMessage();
            }
                byte[] bytes = response.getBytes(
        java.nio.charset.StandardCharsets.UTF_8
    );


                exchange.sendResponseHeaders(statusCode, bytes.length);

    try (OutputStream os = exchange.getResponseBody()) {
        os.write(bytes);
    }

        });


        // DISPLAY STUDENTS
        server.createContext("/students", exchange -> {

            StringBuilder json = new StringBuilder("[");
            String response;

            try (Connection con = getConnection();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT * FROM students ORDER BY student_id"
                 )) {

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    json.append("{")
                        .append("\"id\":").append(rs.getInt("student_id")).append(",")
                        .append("\"name\":\"").append(escapeJson(rs.getString("student_name"))).append("\",")
                        .append("\"age\":").append(rs.getInt("age")).append(",")
                        .append("\"course\":\"").append(escapeJson(rs.getString("course"))).append("\",")
                        .append("\"marks\":").append(rs.getInt("marks"))
                        .append("}");

                    first = false;
                }

                json.append("]");
                response = json.toString();

            } catch (Exception e) {
                e.printStackTrace();
                response = "[]";
            }

            sendJson(exchange, response);
        });


        // UPDATE STUDENT
        server.createContext("/updateStudent", exchange -> {
            exchange.getResponseHeaders().set(
        "Access-Control-Allow-Origin", "*"
    );
    exchange.getResponseHeaders().set(
        "Access-Control-Allow-Methods", "PUT, OPTIONS"
            );
            exchange.getResponseHeaders().set(
        "Access-Control-Allow-Headers", "Content-Type"
    );
       if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
        return;
    }





            String response;
                int statusCode = 200;


            try {
                Map<String, String> values = readData(exchange);

                int id = Integer.parseInt(values.get("id"));
                String name = values.get("name");
                int age = Integer.parseInt(values.get("age"));
                String course = values.get("course");
                int marks = Integer.parseInt(values.get("marks"));

                try (Connection con = getConnection()) {

                    String sql =
                        "UPDATE students SET student_name=?, age=?, course=?, marks=? WHERE student_id=?";

                    try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                        ps.setString(1, name);
                        ps.setInt(2, age);
                        ps.setString(3, course);
                        ps.setInt(4, marks);
                        ps.setInt(5, id);

                        int rows = ps.executeUpdate();

                        response = rows > 0
                            ? "Student Updated Successfully!"
                            : "Student ID Not Found!";
                                            if (rows == 0) {
                    statusCode = 404;
                                            

                    }}
                }

            } catch (Exception e) {
                e.printStackTrace();
                        statusCode = 500;

                response = "Error: " + e.getMessage();
            }

                byte[] bytes = response.getBytes(
        java.nio.charset.StandardCharsets.UTF_8
    );
        try {
        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }


        });


        // DELETE STUDENT
        server.createContext("/deleteStudent", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*"
            );
            exchange.getResponseHeaders().set(
        "Access-Control-Allow-Methods", "DELETE, OPTIONS"
    );

    exchange.getResponseHeaders().set(
        "Access-Control-Allow-Headers", "Content-Type"
    );

    if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
        return;
    }


            String response;

            try {
                Map<String, String> values = new HashMap<>();

                // GET ID FROM URL
                String query =
                    exchange.getRequestURI().getRawQuery();

                if (query != null) {

                    for (String pair : query.split("&")) {

                        String[] parts = pair.split("=", 2);

                        String key = URLDecoder.decode(
                            parts[0], StandardCharsets.UTF_8
                        );

                        String value = parts.length > 1
                            ? URLDecoder.decode(
                                parts[1], StandardCharsets.UTF_8
                              )
                            : "";

                        values.put(key, value);
                    }
                }

                // GET ID FROM BODY IF NOT IN URL
                if (values.get("id") == null) {
                    values.putAll(readData(exchange));
                }

                String idValue = values.get("id");

                if (idValue == null || idValue.isBlank()) {
                    throw new Exception("Student ID is missing");
                }

                int id = Integer.parseInt(idValue);

                System.out.println("Deleting Student ID: " + id);

                try (Connection con = getConnection()) {

                    String sql =
                        "DELETE FROM students WHERE student_id=?";

                    try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                        ps.setInt(1, id);

                        int rows = ps.executeUpdate();

                        response = rows > 0
                            ? "Student Deleted Successfully!"
                            : "Student ID Not Found!";
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                response = "Error: " + e.getMessage();
            }

            sendResponse(exchange, response);
        });


        // ADD ATTENDANCE
        server.createContext("/addAttendance", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*"
            );

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods", "POST, OPTIONS"
            );

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type"
            );

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            String response;

            try {

                if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                    throw new Exception("Only POST method is allowed");
                }

                Map<String, String> values = readData(exchange);

                String studentIdValue = values.get("student_id");
                String date = values.get("attendance_date");
                String status = values.get("status");

                System.out.println("Student ID: " + studentIdValue);
                System.out.println("Attendance Date: " + date);
                System.out.println("Status: " + status);

                if (studentIdValue == null || date == null ||
                    status == null || studentIdValue.isBlank() ||
                    date.isBlank() || status.isBlank()) {

                    throw new Exception("Missing attendance details");
                }

                int studentId = Integer.parseInt(studentIdValue);

                if (!status.equals("Present") && !status.equals("Absent")) {
                    throw new Exception("Invalid attendance status");
                }

                try (Connection con = getConnection()) {

                    String sql =
                        "INSERT INTO attendance " +
                        "(student_id, attendance_date, status) " +
                        "VALUES (?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE status = ?";

                    try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                        ps.setInt(1, studentId);
                        ps.setDate(2, java.sql.Date.valueOf(date));
                        ps.setString(3, status);
                        ps.setString(4, status);

                        ps.executeUpdate();
                    }
                }

                response = "Attendance Saved Successfully!";

            } catch (Exception e) {
                e.printStackTrace();
                response = "Error: " + e.getMessage();
            }

            sendResponse(exchange, response);
        });


        // DISPLAY ATTENDANCE WITH STUDENT NAME
        server.createContext("/attendance", exchange -> {

            StringBuilder json = new StringBuilder("[");
            String response;

            try (Connection con = getConnection();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(

                     "SELECT a.attendance_id, a.student_id, s.student_name, " +
                     "a.attendance_date, a.status " +
                     "FROM attendance a " +
                     "JOIN students s ON a.student_id = s.student_id " +
                     "ORDER BY a.attendance_date DESC"

                 )) {

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    json.append("{")
                        .append("\"attendance_id\":").append(rs.getInt("attendance_id")).append(",")
                        .append("\"student_id\":").append(rs.getInt("student_id")).append(",")
                        .append("\"student_name\":\"").append(escapeJson(rs.getString("student_name"))).append("\",")
                        .append("\"attendance_date\":\"").append(rs.getDate("attendance_date")).append("\",")
                        .append("\"status\":\"").append(escapeJson(rs.getString("status"))).append("\"")
                        .append("}");

                    first = false;
                }

                json.append("]");
                response = json.toString();

            } catch (Exception e) {
                e.printStackTrace();
                response = "[]";
            }

            sendJson(exchange, response);
        });

        // =====================================
        // PLACEMENT READINESS - SAVE / UPDATE
        // =====================================
        server.createContext("/savePlacement", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*"
            );

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods", "POST, OPTIONS"
            );

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type"
            );

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            String response;

            try {

                if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                    throw new Exception("Only POST method is allowed");
                }

                Map<String, String> values = readData(exchange);

                int studentId = Integer.parseInt(values.get("student_id"));
                String resumeStatus = values.get("resume_status");
                double aptitudeScore = Double.parseDouble(values.get("aptitude_score"));
                double codingScore = Double.parseDouble(values.get("coding_score"));
                String technicalSkills = values.get("technical_skills");
                String mockStatus = values.get("mock_interview_status");

                if (resumeStatus == null || technicalSkills == null ||
                    mockStatus == null) {
                    throw new Exception("Missing placement details");
                }

                if (aptitudeScore < 0 || aptitudeScore > 100 ||
                    codingScore < 0 || codingScore > 100) {
                    throw new Exception("Scores must be between 0 and 100");
                }

                String sql =
                    "INSERT INTO placement_readiness " +
                    "(student_id, resume_status, aptitude_score, coding_score, " +
                    "technical_skills, mock_interview_status) " +
                    "VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE " +
                    "resume_status=?, aptitude_score=?, coding_score=?, " +
                    "technical_skills=?, mock_interview_status=?";

                try (Connection con = getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, studentId);
                    ps.setString(2, resumeStatus);
                    ps.setDouble(3, aptitudeScore);
                    ps.setDouble(4, codingScore);
                    ps.setString(5, technicalSkills);
                    ps.setString(6, mockStatus);

                    ps.setString(7, resumeStatus);
                    ps.setDouble(8, aptitudeScore);
                    ps.setDouble(9, codingScore);
                    ps.setString(10, technicalSkills);
                    ps.setString(11, mockStatus);

                    ps.executeUpdate();
                }

                response = "Placement Details Saved Successfully!";

            } catch (Exception e) {
                e.printStackTrace();
                response = "Error: " + e.getMessage();
            }

            sendResponse(exchange, response);
        });


        // =====================================
        // DISPLAY PLACEMENT READINESS
        // =====================================
        server.createContext("/placement", exchange -> {

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*"
            );

            StringBuilder json = new StringBuilder("[");
            String response;

            try (Connection con = getConnection();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(

                    "SELECT p.placement_id, p.student_id, s.student_name, " +
                    "p.resume_status, p.aptitude_score, p.coding_score, " +
                    "p.technical_skills, p.mock_interview_status, p.updated_at " +
                    "FROM placement_readiness p " +
                    "JOIN students s ON p.student_id = s.student_id " +
                    "ORDER BY p.student_id"

                 )) {

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    json.append("{")
                        .append("\"placement_id\":").append(rs.getInt("placement_id")).append(",")
                        .append("\"student_id\":").append(rs.getInt("student_id")).append(",")
                        .append("\"student_name\":\"").append(escapeJson(rs.getString("student_name"))).append("\",")
                        .append("\"resume_status\":\"").append(escapeJson(rs.getString("resume_status"))).append("\",")
                        .append("\"aptitude_score\":").append(rs.getDouble("aptitude_score")).append(",")
                        .append("\"coding_score\":").append(rs.getDouble("coding_score")).append(",")
                        .append("\"technical_skills\":\"").append(escapeJson(rs.getString("technical_skills"))).append("\",")
                        .append("\"mock_interview_status\":\"").append(escapeJson(rs.getString("mock_interview_status"))).append("\"")
                        .append("}");

                    first = false;
                }

                json.append("]");
                response = json.toString();

            } catch (Exception e) {
                e.printStackTrace();
                response = "[]";
            }

            sendJson(exchange, response);
        });




        server.start();

        System.out.println("Server running at http://localhost:8080");
    }


    // MYSQL CONNECTION
    private static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/StudentDB",
            "root",
            "root"
        );
    }


    // READ FORM DATA
    private static Map<String, String> readData(
        HttpExchange exchange
    ) throws IOException {

        String data = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> values = new HashMap<>();

        for (String pair : data.split("&")) {

            if (pair.isEmpty()) {
                continue;
            }

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                ? URLDecoder.decode(
                    parts[1], StandardCharsets.UTF_8
                  )
                : "";

            values.put(key, value);
        }

        return values;
    }


    // SEND TEXT RESPONSE
    private static void sendResponse(
        HttpExchange exchange,
        String response
    ) throws IOException {

        byte[] result = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        exchange.getResponseHeaders().set(
            "Content-Type", "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, result.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(result);
        }
    }


    // SEND JSON RESPONSE
    private static void sendJson(
        HttpExchange exchange,
        String response
    ) throws IOException {

        byte[] result = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, result.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(result);
        }
    }


    // JSON FORMAT
    private static String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}

 
 