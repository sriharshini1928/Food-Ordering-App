import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * ApiServer
 * ----------
 * Wraps the existing Food Ordering System (Food.java, CartItem.java) as a
 * small local web API, so the HTML/JS front-end can talk to real Java logic
 * instead of a hardcoded list. No external libraries needed — uses only the
 * JDK's built-in HTTP server (com.sun.net.httpserver).
 *
 * Run it exactly like Main.java:
 *   javac Food.java CartItem.java ApiServer.java
 *   java ApiServer
 *
 * Then open index.html in your browser. It will fetch the menu from
 * http://localhost:8080/api/menu and submit orders to /api/order.
 */
public class ApiServer {

    // Same menu data as Main.java
    static ArrayList<Food> menu = new ArrayList<>();

    public static void main(String[] args) throws IOException {

        menu.add(new Food(101, "Veg Burger", 120, "Veg"));
        menu.add(new Food(102, "Pizza", 250, "Veg"));
        menu.add(new Food(103, "Chicken Biryani", 220, "Non-Veg"));
        menu.add(new Food(104, "French Fries", 90, "Veg"));
        menu.add(new Food(105, "Coke", 40, "Drink"));
        menu.add(new Food(106, "Paneer Tikka", 180, "Veg"));
        menu.add(new Food(107, "Veg Noodles", 140, "Veg"));
        menu.add(new Food(108, "Chicken Burger", 160, "Non-Veg"));
        menu.add(new Food(109, "Mutton Curry", 290, "Non-Veg"));
        menu.add(new Food(110, "Egg Fried Rice", 130, "Non-Veg"));
        menu.add(new Food(111, "Chicken Wings", 200, "Non-Veg"));
        menu.add(new Food(112, "Veg Momos", 100, "Veg"));
        menu.add(new Food(113, "Masala Dosa", 110, "Veg"));
        menu.add(new Food(114, "Chole Bhature", 140, "Veg"));
        menu.add(new Food(115, "Gulab Jamun", 70, "Veg"));
        menu.add(new Food(116, "Chocolate Brownie", 90, "Veg"));
        menu.add(new Food(117, "Ice Cream Sundae", 120, "Veg"));
        menu.add(new Food(118, "Mango Lassi", 90, "Drink"));
        menu.add(new Food(119, "Cold Coffee", 80, "Drink"));
        menu.add(new Food(120, "Fresh Lime Soda", 60, "Drink"));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/menu", new MenuHandler());
        server.createContext("/api/order", new OrderHandler());
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("===================================================");
        System.out.println(" Food Ordering API is running at http://localhost:8080");
        System.out.println(" Open the app itself at: http://localhost:8080/index.html");
        System.out.println(" Endpoints:");
        System.out.println("   GET  /api/menu   -> returns the food menu as JSON");
        System.out.println("   POST /api/order  -> places an order, returns a bill");
        System.out.println(" Keep this terminal open while using the web app.");
        System.out.println(" Press CTRL+C to stop the server.");
        System.out.println("===================================================");
    }

    /* ================= Static file serving (index.html, manifest.json, icon.svg, sw.js) ================= */
    // Lets the app be opened via http://localhost:8080 instead of file://,
    // which is required for installing it as an app (PWA).
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            File file = new File("." + path);

            if (!file.exists() || file.isDirectory()) {
                String notFound = "404 - File not found: " + path;
                byte[] bytes = notFound.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(404, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
                return;
            }

            String contentType = "text/plain";
            if (path.endsWith(".html")) contentType = "text/html; charset=UTF-8";
            else if (path.endsWith(".json")) contentType = "application/json";
            else if (path.endsWith(".svg")) contentType = "image/svg+xml";
            else if (path.endsWith(".js")) contentType = "application/javascript";
            else if (path.endsWith(".css")) contentType = "text/css";

            byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    /* ================= GET /api/menu ================= */
    static class MenuHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < menu.size(); i++) {
                Food f = menu.get(i);
                json.append("{")
                    .append("\"id\":").append(f.id).append(",")
                    .append("\"name\":\"").append(escape(f.name)).append("\",")
                    .append("\"price\":").append(f.price).append(",")
                    .append("\"category\":\"").append(escape(f.category)).append("\"")
                    .append("}");
                if (i < menu.size() - 1) json.append(",");
            }
            json.append("]");

            sendJson(exchange, 200, json.toString());
        }
    }

    /* ================= POST /api/order ================= */
    // Expects form-encoded body: items=101:2,103:1&payment=UPI
    static class OrderHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendJson(exchange, 405, "{\"error\":\"Use POST\"}");
                return;
            }

            String body = readBody(exchange);
            String itemsParam = getParam(body, "items");
            String payment = getParam(body, "payment");
            if (payment == null || payment.isEmpty()) payment = "Cash";

            if (itemsParam == null || itemsParam.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"No items in order\"}");
                return;
            }

            ArrayList<CartItem> orderCart = new ArrayList<>();
            String[] pairs = itemsParam.split(",");
            for (String pair : pairs) {
                String[] parts = pair.split(":");
                if (parts.length != 2) continue;
                int id = Integer.parseInt(parts[0].trim());
                int qty = Integer.parseInt(parts[1].trim());

                for (Food f : menu) {
                    if (f.id == id) {
                        orderCart.add(new CartItem(f, qty));
                        break;
                    }
                }
            }

            if (orderCart.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"No valid items found for those IDs\"}");
                return;
            }

            // ---- Same billing logic as Main.java case 6 ----
            double subtotal = 0;
            StringBuilder itemsJson = new StringBuilder("[");
            for (int i = 0; i < orderCart.size(); i++) {
                CartItem item = orderCart.get(i);
                double lineTotal = item.food.price * item.quantity;
                subtotal += lineTotal;

                itemsJson.append("{")
                    .append("\"name\":\"").append(escape(item.food.name)).append("\",")
                    .append("\"qty\":").append(item.quantity).append(",")
                    .append("\"price\":").append(item.food.price).append(",")
                    .append("\"total\":").append(lineTotal)
                    .append("}");
                if (i < orderCart.size() - 1) itemsJson.append(",");
            }
            itemsJson.append("]");

            double gst = subtotal * 0.05;
            double grandTotal = subtotal + gst;

            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            String timestamp = dtf.format(now);

            // ---- Same order-history logging as Main.java case 8 ----
            try (FileWriter writer = new FileWriter("OrderHistory.txt", true)) {
                writer.write("----- Order (" + timestamp + ") -----\n");
                for (CartItem item : orderCart) {
                    writer.write(item.food.name + "  Qty: " + item.quantity
                            + "  Price: Rs." + item.food.price + "\n");
                }
                writer.write("Payment Method: " + payment + "\n");
                writer.write("Grand Total: Rs." + grandTotal + "\n");
                writer.write("-------------------------\n\n");
            } catch (IOException e) {
                System.out.println("Error saving order: " + e.getMessage());
            }

            String responseJson = "{"
                    + "\"items\":" + itemsJson + ","
                    + "\"subtotal\":" + subtotal + ","
                    + "\"gst\":" + gst + ","
                    + "\"grandTotal\":" + grandTotal + ","
                    + "\"payment\":\"" + escape(payment) + "\","
                    + "\"timestamp\":\"" + timestamp + "\""
                    + "}";

            sendJson(exchange, 200, responseJson);
        }
    }

    /* ================= helpers ================= */

    static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    static String readBody(HttpExchange exchange) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream is = exchange.getRequestBody();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = is.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        return out.toString(StandardCharsets.UTF_8.name());
    }

    // Reads a value from a form-encoded body like "items=101:2,103:1&payment=UPI"
    static String getParam(String body, String key) {
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx < 0) continue;
            String k = pair.substring(0, idx);
            String v = pair.substring(idx + 1);
            if (k.equals(key)) {
                try {
                    return java.net.URLDecoder.decode(v, "UTF-8");
                } catch (Exception e) {
                    return v;
                }
            }
        }
        return null;
    }

    static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}