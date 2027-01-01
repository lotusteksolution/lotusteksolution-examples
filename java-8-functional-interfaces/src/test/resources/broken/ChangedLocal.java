import com.lotusteksolution.functional.Order;
import java.util.List;

class ChangedLocal {
    long countPaid(List<Order> orders) {
        long paid = 0;
        orders.forEach(order -> {
            if (order.paid()) {
                paid++;
            }
        });
        return paid;
    }
}
