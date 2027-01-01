import com.lotusteksolution.functional.Order;
import java.util.function.Function;
import java.util.function.ToIntFunction;

class AmbiguousOverload {
    void sortBy(Function<Order, String> key) { }

    void sortBy(ToIntFunction<Order> key) { }

    void sort() {
        sortBy(order -> order.id());
    }
}
