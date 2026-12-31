package com.example;

import java.util.Map;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

public class DynamoDbOrderStore implements OrderStore {

    private final DynamoDbClient dynamoDb;
    private final String tableName;

    public DynamoDbOrderStore(DynamoDbClient dynamoDb, String tableName) {
        this.dynamoDb = dynamoDb;
        this.tableName = tableName;
    }

    @Override
    public boolean saveIfNew(OrderPlaced order) {
        try {
            dynamoDb.putItem(request -> request
                    .tableName(tableName)
                    .item(Map.of(
                            "orderId", AttributeValue.fromS(order.orderId()),
                            "customer", AttributeValue.fromS(order.customer()),
                            "amountCents", AttributeValue.fromN(Long.toString(order.amountCents()))))
                    .conditionExpression("attribute_not_exists(orderId)"));
            return true;
        } catch (ConditionalCheckFailedException alreadySaved) {
            return false;
        }
    }
}
