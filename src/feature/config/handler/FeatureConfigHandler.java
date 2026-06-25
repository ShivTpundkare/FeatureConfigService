package feature.config.handler;

import module java.base;
import module jdk.httpserver;


public class FeatureConfigHandler implements HttpHandler {

    private static final Map<String, String> configStore = new ConcurrentHashMap<>();

    public FeatureConfigHandler() {
        configStore.put("weather.url", "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&current=temperature_2m,wind_speed_10m");
        configStore.put("feature.premium_weather", "false");
        configStore.put("timeout.seconds", "3");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            String key = query != null && query.startsWith("key=") ? query.substring(4) : null;

            String responseBody;
            int statusCode;

            if (key != null && configStore.containsKey(key)) {
                responseBody = "{\"key\":\"%s\",\"value\":\"%s\"}".formatted(key, configStore.get(key));
                statusCode = 200;
            } else {
                responseBody = "{\"error\":\"Key not found\"}";
                statusCode = 404;
            }

            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, responseBody.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBody.getBytes());
            }
        } else if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            // Simple path to update flags at runtime via POST query parameters (e.g., /config?key=feature.premium_weather&value=true)
            String query = exchange.getRequestURI().getQuery();
            try {
                String[] params = query.split("&");
                String key = params[0].substring(4);
                String value = params[1].substring(6);
                configStore.put(key, value);

                String response = "{\"status\":\"Updated\",\"%s\":\"%s\"}".formatted(key, value);
                exchange.sendResponseHeaders(200, response.length());
                try (OutputStream os = exchange.getResponseBody()) { os.write(response.getBytes()); }
            } catch (Exception e) {
                exchange.sendResponseHeaders(400, -1);
            }
        } else {
            exchange.sendResponseHeaders(405, -1);
        }
    }
}
