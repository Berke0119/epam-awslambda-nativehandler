package com.example.product.handler;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;

import java.util.Map;

public class ApiGatewayResponse {

    private static final Map<String, String> HEADERS = Map.of(
            "Content-Type", "application/json",
            "Access-Control-Allow-Origin", "*"
    );

    public static APIGatewayProxyResponseEvent ok(String body) {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(200)
                .withHeaders(HEADERS)
                .withBody(body);
    }

    public static APIGatewayProxyResponseEvent created(String body) {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(201)
                .withHeaders(HEADERS)
                .withBody(body);
    }

    public static APIGatewayProxyResponseEvent error(int statusCode, String message) {
        String body = String.format("{\"error\": \"%s\"}", message);
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(statusCode)
                .withHeaders(HEADERS)
                .withBody(body);
    }
}
