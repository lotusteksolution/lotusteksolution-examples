package com.lotusteksolution.allof;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class AllOfExample {

    public static void main(String[] args) {
        QuoteClient client = new SimulatedShops(Duration.ofSeconds(2));

        CompletableFuture<Quote> books = CompletableFuture.supplyAsync(() -> client.fetch("books"));
        CompletableFuture<Quote> music = CompletableFuture.supplyAsync(() -> client.fetch("music"));
        CompletableFuture<Quote> games = CompletableFuture.supplyAsync(() -> client.fetch("games"));

        CompletableFuture<Void> all = CompletableFuture.allOf(books, music, games);
        all.join();

        System.out.println(books.join());
        System.out.println(music.join());
        System.out.println(games.join());
    }
}
