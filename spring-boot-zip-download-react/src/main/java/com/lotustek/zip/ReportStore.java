package com.lotustek.zip;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ReportStore {

    private final Path folder;

    public ReportStore(@Value("${reports.folder}") Path folder) {
        this.folder = folder;
    }

    public List<String> names() {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .map(file -> file.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Fails with a 404 unless every name is a file that is really in the folder. */
    public void requireAll(List<String> names) {
        List<String> known = names();
        for (String name : names) {
            if (!known.contains(name)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such report: " + name);
            }
        }
    }

    public void copyTo(String name, OutputStream out) throws IOException {
        Files.copy(folder.resolve(name), out);
    }
}
