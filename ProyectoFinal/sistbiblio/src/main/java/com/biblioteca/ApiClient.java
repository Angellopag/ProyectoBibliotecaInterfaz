package com.biblioteca;

import java.net.http.HttpClient;
import java.time.Duration;

public class ApiClient {
    // Servidor Spring-Boot
    public static final String BASE_URL = "http://localhost:8080/api";

    // Un único cliente para toda la aplicación (ahorra memoria)
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static HttpClient getClient() {
        return client;
    }
}