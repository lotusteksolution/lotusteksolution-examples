package com.example.names;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.tools.ToolProvider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.annotation.AliasFor;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.bind.annotation.GetMapping;

/** Compiles one controller twice, with and without -parameters, and calls it over HTTP. */
@ExtendWith(OutputCaptureExtension.class)
class ParameterNamesTest {

    private static final String SOURCE = """
            import org.springframework.web.bind.annotation.*;

            @RestController
            public class NamesController {

                @GetMapping("/implicit/{id}")
                public String implicit(@PathVariable long id) {
                    return "id=" + id;
                }

                @GetMapping("/explicit/{id}")
                public String explicit(@PathVariable("id") long id) {
                    return "id=" + id;
                }
            }
            """;

    @TempDir
    Path dir;

    @Test
    void withoutTheFlagOnlyTheExplicitNameWorks(CapturedOutput output) throws Exception {
        assertStatuses(compile(), 500, 200);
        assertThat(output).contains("Name for argument of type [long] not specified");
    }

    @Test
    void withTheFlagBothWork() throws Exception {
        assertStatuses(compile("-parameters"), 200, 200);
    }

    private void assertStatuses(Class<?> controller, int implicit, int explicit) {
        try (var context = new SpringApplicationBuilder(EmptyApp.class)
                .initializers((GenericApplicationContext c) -> c.registerBean(controller))
                .run("--server.port=0")) {
            String port = context.getEnvironment().getProperty("local.server.port");
            var client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
            client.get().uri("/implicit/7").exchange().expectStatus().isEqualTo(implicit);
            client.get().uri("/explicit/7").exchange().expectStatus().isEqualTo(explicit);
        }
    }

    private Class<?> compile(String... flags) throws Exception {
        Path source = Files.writeString(dir.resolve("NamesController.java"), SOURCE);
        List<String> args = new ArrayList<>(List.of(flags));
        args.addAll(List.of("-proc:none", "-d", dir.toString(),
                "-cp", jarOf(GetMapping.class) + File.pathSeparator + jarOf(AliasFor.class),
                source.toString()));
        int exitCode = ToolProvider.getSystemJavaCompiler()
                .run(null, null, null, args.toArray(String[]::new));
        assertThat(exitCode).isZero();
        URL[] classpath = {dir.toUri().toURL()};
        return new URLClassLoader(classpath, getClass().getClassLoader())
                .loadClass("NamesController");
    }

    private static Path jarOf(Class<?> type) throws Exception {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    @Configuration
    @EnableAutoConfiguration
    static class EmptyApp {
    }
}
