package com.exam;

import com.exam.model.Question;
import com.exam.model.Result;
import com.exam.model.Student;
import com.exam.service.ExamManager;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Main {
    private static ExamManager examManager = new ExamManager();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/questions", new QuestionsHandler());
        server.createContext("/api/submit", new SubmitHandler());
        
        // Handling CORS
        server.createContext("/", exchange -> {
            addCorsHeaders(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            String response = "Backend is running!";
            exchange.sendResponseHeaders(200, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Backend REST Server started on port 8080...");
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                // Simple JSON extraction: {"id":"123","name":"John"}
                String id = extractJsonValue(body, "id");
                String name = extractJsonValue(body, "name");

                Student student = examManager.registerStudent(id, name);
                
                String response = String.format("{\"success\":true, \"student\":{\"id\":\"%s\",\"name\":\"%s\"}}", student.getId(), student.getName());
                sendJsonResponse(exchange, 200, response);
            } else {
                exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            }
        }
    }

    static class QuestionsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                List<Question> questions = examManager.getAllQuestions();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < questions.size(); i++) {
                    Question q = questions.get(i);
                    json.append(String.format("{\"id\":%d, \"text\":\"%s\", \"options\":[", q.getId(), q.getText().replace("\"", "\\\"")));
                    List<String> opts = q.getOptions();
                    for (int j = 0; j < opts.size(); j++) {
                        json.append(String.format("\"%s\"", opts.get(j).replace("\"", "\\\"")));
                        if (j < opts.size() - 1) json.append(",");
                    }
                    json.append("]}");
                    if (i < questions.size() - 1) json.append(",");
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    static class SubmitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                // Body: {"studentId":"123", "answers":[1,2,3,4,0]}
                String studentId = extractJsonValue(body, "studentId");
                List<Integer> answers = extractJsonArray(body, "answers");

                Result result = examManager.submitExam(studentId, answers);
                
                String response = String.format("{\"success\":true, \"score\":%d, \"total\":%d, \"percentage\":%.2f}", 
                        result.getScore(), result.getTotalQuestions(), result.getPercentage());
                sendJsonResponse(exchange, 200, response);
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private static void sendJsonResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }

    // Very naive JSON string extractor for micro projects without external dependencies
    private static String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int index = json.indexOf(searchKey);
        if (index == -1) return "";
        int start = json.indexOf("\"", index + searchKey.length());
        if (start == -1) return "";
        int end = json.indexOf("\"", start + 1);
        if (end == -1) return "";
        return json.substring(start + 1, end).trim();
    }

    // Naive JSON Array extractor [1, 2, 3]
    private static List<Integer> extractJsonArray(String json, String key) {
        List<Integer> list = new ArrayList<>();
        String searchKey = "\"" + key + "\":";
        int index = json.indexOf(searchKey);
        if (index == -1) return list;
        int start = json.indexOf("[", index + searchKey.length());
        if (start == -1) return list;
        int end = json.indexOf("]", start + 1);
        if (end == -1) return list;
        String arrayContent = json.substring(start + 1, end).trim();
        if (arrayContent.isEmpty()) return list;
        
        String[] parts = arrayContent.split(",");
        for (String p : parts) {
            try {
                list.add(Integer.parseInt(p.trim()));
            } catch (NumberFormatException e) {
                list.add(-1); // Invalid choice fallback
            }
        }
        return list;
    }
}
