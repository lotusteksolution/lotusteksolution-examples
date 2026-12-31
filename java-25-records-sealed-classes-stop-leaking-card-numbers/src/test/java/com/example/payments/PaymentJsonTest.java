package com.example.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.exc.InvalidTypeIdException;
import tools.jackson.databind.json.JsonMapper;

class PaymentJsonTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void readsTheRightRecordWithoutJsonSubTypes() {
        var json = """
                {"type":"card","number":"4111111111111111","holderName":"John Doe","expiry":"2028-12"}
                """;

        var method = mapper.readValue(json, PaymentMethod.class);

        assertEquals(new CreditCardPayment("4111111111111111", "John Doe", "12/28"), method);
    }

    @Test
    void writesTheMaskedNumber() {
        PaymentMethod method = new CreditCardPayment("4111111111111111", "John Doe", "12/28");

        assertEquals("""
                {"type":"card","number":"****1111","holderName":"John Doe","expiry":"2028-12"}""",
                mapper.writeValueAsString(method));
    }

    @Test
    void rejectsATypeThatIsNotPermitted() {
        assertThrows(InvalidTypeIdException.class,
                () -> mapper.readValue("{\"type\":\"cash\"}", PaymentMethod.class));
    }
}
