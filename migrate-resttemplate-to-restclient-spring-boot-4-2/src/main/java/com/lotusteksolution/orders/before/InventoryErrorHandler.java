package com.lotusteksolution.orders.before;

import java.io.IOException;
import java.net.URI;

import com.lotusteksolution.orders.StockNotFoundException;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.DefaultResponseErrorHandler;

public class InventoryErrorHandler extends DefaultResponseErrorHandler {

    @Override
    public void handleError(URI url, HttpMethod method, ClientHttpResponse response) throws IOException {
        if (response.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
            throw new StockNotFoundException("Nothing found at " + url.getPath());
        }
        super.handleError(url, method, response);
    }
}
