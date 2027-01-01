import java.math.BigDecimal;

@FunctionalInterface
interface TwoAbstractMethods {
    BigDecimal apply(BigDecimal price);

    String describe();
}
