package com.example.orders;

import java.util.Map;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

public class DynamoDbOrderStore implements OrderStore {

    private final DynamoDbClient dynamo;
    private final String table;

    public DynamoDbOrderStore(DynamoDbClient dynamo, String table) {
        this.dynamo = dynamo;
        this.table = table;
    }

    @Override
    public boolean saveIfNew(Order order) {
        try {
            dynamo.putItem(request -> request
                    .tableName(table)
                    .item(Map.of(
                            "orderId", AttributeValue.fromS(order.orderId()),
                            "sku", AttributeValue.fromS(order.sku()),
                            "quantity", AttributeValue.fromN(String.valueOf(order.quantity()))))
                    .conditionExpression("attribute_not_exists(orderId)"));
            return true;
        } catch (ConditionalCheckFailedException alreadySaved) {
            return false;
        }
    }
}
