public class PatternSwitch {

    public static String describe(Object value) {
        return switch (value) {
            case null -> "Null value";
            case String s when s.length() > 20 -> "Long string starting with " + s.substring(0, 20);
            case String s -> "String of length " + s.length();
            case Integer i -> "Integer value " + i;
            default -> "Unknown type";
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(123));
    }
}
