import java.util.List;

public class PrintLatest {
    public static void main(String[] args) {
        List<String> orders = List.of("ORD-1001", "ORD-1002");
        System.out.println("Latest: " + orders.getLast());
    }
}
