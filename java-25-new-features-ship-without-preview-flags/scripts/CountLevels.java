void main(String[] args) throws IOException {
    try (Stream<String> lines = Files.lines(Path.of(args[0]))) {
        Map<String, Long> counts = lines.collect(Collectors.groupingBy(
                line -> line.split(" ")[0], TreeMap::new, Collectors.counting()));
        counts.forEach((level, count) -> IO.println(level + " " + count));
    }
}
