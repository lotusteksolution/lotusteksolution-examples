package com.example.xpath;

public final class App {

    public static void main(String[] args) throws Exception {
        LibraryReader reader = new LibraryReader(XmlLoader.loadResource("/library.xml"));

        System.out.println("Titles:          " + reader.titles());
        System.out.println("After 2010:      " + reader.titlesAfter2010());
        System.out.println("Martin's genres: " + reader.genresByMartin());
        System.out.println("Publisher 101:   " + reader.publisherOf101().orElse("unknown"));
        System.out.println("By Thomas:       " + reader.titlesByAuthor("Thomas"));
        reader.books().forEach(System.out::println);
    }
}
