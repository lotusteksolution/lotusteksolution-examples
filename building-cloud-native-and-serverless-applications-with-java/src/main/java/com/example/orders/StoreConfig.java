package com.example.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Configuration
public class StoreConfig {

    @Bean
    @ConditionalOnProperty(name = "orders.store", havingValue = "dynamodb")
    DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.create();
    }

    @Bean
    @ConditionalOnProperty(name = "orders.store", havingValue = "dynamodb")
    OrderStore dynamoDbOrderStore(DynamoDbClient client, @Value("${orders.table}") String table) {
        return new DynamoDbOrderStore(client, table);
    }

    @Bean
    @ConditionalOnProperty(name = "orders.store", havingValue = "memory")
    OrderStore inMemoryOrderStore() {
        return new InMemoryOrderStore();
    }
}
