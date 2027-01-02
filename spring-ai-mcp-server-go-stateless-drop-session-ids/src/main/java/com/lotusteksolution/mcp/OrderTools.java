package com.lotusteksolution.mcp;

import io.modelcontextprotocol.modern.McpSchema.CallToolOutcome;
import io.modelcontextprotocol.modern.McpSchema.CallToolResult;
import io.modelcontextprotocol.modern.McpSchema.ElicitFormRequest;
import io.modelcontextprotocol.modern.McpSchema.ElicitResult;
import io.modelcontextprotocol.modern.McpSchema.InputRequiredResult;
import io.modelcontextprotocol.modern.McpSchema.TextContent;
import java.util.Map;
import org.springframework.ai.mcp.annotation.McpClientCapability;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpModernRequestContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {

    private static final Map<String, OrderRecord> ORDERS = Map.of(
            "ORD-1001", new OrderRecord("ORD-1001", "SHIPPED", "Mechanical Keyboard"),
            "ORD-1002", new OrderRecord("ORD-1002", "PROCESSING", "USB-C Dock")
    );

    private final String instanceId;

    public OrderTools(@Value("${app.instance-id:instance-local}") String instanceId) {
        this.instanceId = instanceId;
    }

    @McpTool(name = "lookup_order", description = "Look up an order status by order ID")
    public OrderStatus lookupOrder(
            @McpToolParam(description = "Order ID, for example ORD-1001", required = true) String orderId) {
        OrderRecord order = ORDERS.get(orderId);
        if (order == null) {
            return new OrderStatus(orderId, "NOT_FOUND", "Unknown", instanceId);
        }
        return new OrderStatus(order.orderId(), order.status(), order.item(), instanceId);
    }

    @McpTool(
            name = "cancel_order",
            description = "Cancel an order after asking the caller to confirm",
            requiredCapabilities = McpClientCapability.ELICITATION_FORM)
    public CallToolOutcome cancelOrder(
            McpModernRequestContext ctx,
            @McpToolParam(description = "Order ID to cancel", required = true) String orderId) {
        ElicitResult confirmation = ctx.inputResponse("confirm", ElicitResult.class);
        if (confirmation == null) {
            return InputRequiredResult.builder()
                    .elicit("confirm", ElicitFormRequest.builder(
                            "Confirm cancelling order " + orderId + "?",
                            Map.of(
                                    "type", "object",
                                    "properties", Map.of("ok", Map.of("type", "boolean")),
                                    "required", java.util.List.of("ok")
                            )).build())
                    .requestState("cancel:" + orderId)
                    .build();
        }

        boolean approved = confirmation.action() == ElicitResult.Action.ACCEPT
                && Boolean.TRUE.equals(confirmation.content().get("ok"));
        String message = approved
                ? "Cancelled " + orderId + " on " + instanceId
                : "Kept " + orderId + " open on " + instanceId;
        return CallToolResult.builder()
                .addContent(TextContent.builder(message).build())
                .build();
    }

    public record OrderRecord(String orderId, String status, String item) {}

    public record OrderStatus(String orderId, String status, String item, String servedBy) {}
}
