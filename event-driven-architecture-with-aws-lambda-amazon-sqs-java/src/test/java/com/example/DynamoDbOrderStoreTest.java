package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemResponse;

class DynamoDbOrderStoreTest {

    @Test
    void secondSaveOfTheSameOrderReturnsFalse() {
        OrderStore store = new DynamoDbOrderStore(new FakeDynamoDb(), "orders");
        OrderPlaced order = new OrderPlaced("order-1", "Ana", 1999);

        assertTrue(store.saveIfNew(order));
        assertFalse(store.saveIfNew(order));
    }

    /** Rejects a second put of the same key, like DynamoDB does when the condition is present. */
    private static class FakeDynamoDb implements DynamoDbClient {

        private final Set<String> keys = new HashSet<>();

        @Override
        public PutItemResponse putItem(PutItemRequest request) {
            assertEquals("attribute_not_exists(orderId)", request.conditionExpression());
            if (!keys.add(request.item().get("orderId").s())) {
                throw ConditionalCheckFailedException.builder().message("The conditional request failed").build();
            }
            return PutItemResponse.builder().build();
        }

        @Override
        public String serviceName() {
            return "dynamodb";
        }

        @Override
        public void close() {
        }
    }
}
