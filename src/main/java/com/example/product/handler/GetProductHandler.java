package com.example.product.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.example.product.dto.ProductResponse;
import com.example.product.entity.Product;
import com.example.product.exception.ResourceNotFoundException;
import com.example.product.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetProductHandler
        implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final ProductService productService;
    private final ObjectMapper mapper;

    @Override
    public APIGatewayProxyResponseEvent handleRequest(
            APIGatewayProxyRequestEvent event, Context ctx) {

        try {
            String productId = event.getPathParameters().get("id");

            if (productId == null || productId.isBlank()) {
                return ApiGatewayResponse.error(400, "id parametresi gerekli");
            }

            Product product = productService.getProduct(productId);

            return ApiGatewayResponse.ok(
                    mapper.writeValueAsString(ProductResponse.from(product)));

        } catch (ResourceNotFoundException e) {
            return ApiGatewayResponse.error(404, e.getMessage());
        } catch (Exception e) {
            ctx.getLogger().log("HATA: " + e.getMessage());
            return ApiGatewayResponse.error(500, "Sunucu hatası");
        }
    }
}
