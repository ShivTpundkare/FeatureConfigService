package feature.config;

import module java.base;
import module jdk.httpserver;
import feature.config.handler.FeatureConfigHandler;


public class Application {



    public static void main(String[] args) throws IOException {
        int port = 8088;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Endpoint to GET configurations
        server.createContext("/api/v1/config", new FeatureConfigHandler());
        server.start();
        System.out.println("Config Service running on port " + port);
    }
}
