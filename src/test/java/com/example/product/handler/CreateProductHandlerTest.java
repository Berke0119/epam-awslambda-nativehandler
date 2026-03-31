package com.example.product.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.example.product.entity.Product;
import com.example.product.exception.ResourceNotFoundException;
import com.example.product.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateProductHandlerTest {

    @Mock
    private ProductService productService;

    @Mock
    private Context lambdaContext;

    @Mock
    private LambdaLogger logger;

    private CreateProductHandler handler;

    @BeforeEach
    void setup() {
        when(lambdaContext.getLogger()).thenReturn(logger);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        // @Component olduğu için constructor injection ile test ediyoruz
        handler = new CreateProductHandler(productService, mapper);
    }

    @Test
    void shouldReturn201WhenProductCreated() throws Exception {
        Product savedProduct = new Product();
        savedProduct.setId("prod-123");
        savedProduct.setName("Laptop");
        savedProduct.setPrice(new BigDecimal("15000"));
        savedProduct.setStock(50);
        when(productService.createProduct(any())).thenReturn(savedProduct);

        APIGatewayProxyRequestEvent event = new APIGatewayProxyRequestEvent();
        event.setBody("{\"name\": \"Laptop\", \"price\": 15000, \"stock\": 50}");

        APIGatewayProxyResponseEvent response = handler.handleRequest(event, lambdaContext);

        assertThat(response.getStatusCode()).isEqualTo(201);
        assertThat(response.getBody()).contains("prod-123");
    }

    @Test
    void shouldReturn400WhenBodyIsInvalid() {
        APIGatewayProxyRequestEvent event = new APIGatewayProxyRequestEvent();
        event.setBody("{ gecersiz json }");

        APIGatewayProxyResponseEvent response = handler.handleRequest(event, lambdaContext);

        assertThat(response.getStatusCode()).isEqualTo(400);
    }
}
