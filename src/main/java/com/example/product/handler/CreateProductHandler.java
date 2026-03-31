package com.example.product.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.example.product.dto.CreateProductRequest;
import com.example.product.dto.ProductResponse;
import com.example.product.entity.Product;
import com.example.product.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class CreateProductHandler
        implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final ProductService productService;
    private final ObjectMapper mapper;

    @Override
    public APIGatewayProxyResponseEvent handleRequest(
            APIGatewayProxyRequestEvent event, Context ctx) {

        try {
            CreateProductRequest request =
                    mapper.readValue(event.getBody(), CreateProductRequest.class);

            Product product = productService.createProduct(request);

            return ApiGatewayResponse.created(
                    mapper.writeValueAsString(ProductResponse.from(product)));

        } catch (IllegalArgumentException e) {
            return ApiGatewayResponse.error(400, e.getMessage());
        } catch (Exception e) {
            ctx.getLogger().log("HATA: " + e.getMessage());
            return ApiGatewayResponse.error(500, "Sunucu hatası");
        }
    }
}
