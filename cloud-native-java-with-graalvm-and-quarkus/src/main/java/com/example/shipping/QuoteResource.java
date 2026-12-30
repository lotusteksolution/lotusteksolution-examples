package com.example.shipping;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;

import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestQuery;

@Path("/quotes")
public class QuoteResource {

    private final RateCatalog catalog;

    public QuoteResource(RateCatalog catalog) {
        this.catalog = catalog;
    }

    @GET
    @Path("/{carrier}")
    public Quote quote(@RestPath String carrier, @RestQuery @DefaultValue("1") int kg) {
        RateCalculator calculator = catalog.find(carrier).orElseThrow(NotFoundException::new);
        return new Quote(carrier, kg, calculator.priceFor(kg));
    }
}
