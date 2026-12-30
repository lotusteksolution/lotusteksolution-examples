package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemResponse;

class DynamoDbOrderStoreTest {

    @Test
    @SuppressWarnings("unchecked")
    void secondWriteOfTheSameOrderIsReportedAsDuplicate() {
        DynamoDbClient dynamo = mock(DynamoDbClient.class);
        when(dynamo.putItem(any(Consumer.class))).thenAnswer(call -> {
            PutItemRequest.Builder request = PutItemRequest.builder();
            call.<Consumer<PutItemRequest.Builder>>getArgument(0).accept(request);
            assertThat(request.build().conditionExpression()).isEqualTo("attribute_not_exists(orderId)");
            return PutItemResponse.builder().build();
        }).thenThrow(ConditionalCheckFailedException.builder().build());

        DynamoDbOrderStore store = new DynamoDbOrderStore(dynamo, "orders");
        Order order = new Order("A-1", "tea-green", 2);

        assertThat(store.saveIfNew(order)).isTrue();
        assertThat(store.saveIfNew(order)).isFalse();
    }
}
