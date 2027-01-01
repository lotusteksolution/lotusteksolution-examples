package com.lotustek.zip;

import java.io.IOException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

/** The mistake, kept in the test folder so a test can prove what it does. */
@RestController
class NaiveZipController {

    private static final Logger log = LoggerFactory.getLogger(NaiveZipController.class);

    private final ReportStore store;

    NaiveZipController(ReportStore store) {
        this.store = store;
    }

    @GetMapping("/naive/zip")
    ResponseEntity<StreamingResponseBody> downloadZip(@RequestParam List<String> names) {
        StreamingResponseBody body = out -> {
            try (ZipOutputStream zip = new ZipOutputStream(out)) {
                for (String name : names) {
                    zip.putNextEntry(new ZipEntry(name));
                    store.copyTo(name, zip);
                    zip.closeEntry();
                }
            } catch (IOException e) {
                log.error("ZIP failed", e); // the browser never hears about it
            }
        };
        return ResponseEntity.ok().body(body);
    }
}
