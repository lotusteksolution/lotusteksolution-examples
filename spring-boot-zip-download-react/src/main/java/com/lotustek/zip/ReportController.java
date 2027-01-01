package com.lotustek.zip;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportStore store;

    public ReportController(ReportStore store) {
        this.store = store;
    }

    @GetMapping
    public List<String> list() {
        return store.names();
    }

    @GetMapping("/zip")
    public ResponseEntity<StreamingResponseBody> downloadZip(@RequestParam List<String> names) {
        // 1. Check everything now, while we can still answer 400 or 404
        if (names.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick at least one report");
        }
        store.requireAll(names);

        // 2. Runs later, on another thread, writing straight to the browser
        StreamingResponseBody body = out -> {
            try (ZipOutputStream zip = new ZipOutputStream(out)) {
                for (String name : new LinkedHashSet<>(names)) {
                    zip.putNextEntry(new ZipEntry(name));
                    store.copyTo(name, zip);
                    zip.closeEntry();
                }
            } // no catch: the exception has to reach the server
        };

        ContentDisposition attachment = ContentDisposition.attachment()
                .filename("café-reports.zip", StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION, attachment.toString())
                .body(body);
    }
}
