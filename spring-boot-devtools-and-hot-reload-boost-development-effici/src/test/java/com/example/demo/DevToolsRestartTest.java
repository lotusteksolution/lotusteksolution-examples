package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class DevToolsRestartTest {

    @TempDir
    Path workDir;

    @Test
    void javaChangeRestartsTheContextInsideTheSameJvm() throws Exception {
        try (RunningApp app = new RunningApp(workDir)) {
            JsonNode before = runtime(app);
            assertThat(before.get("yourCode").asString()).isEqualTo("RestartClassLoader");
            assertThat(before.get("libraries").asString()).isEqualTo("AppClassLoader");

            app.editJava("HelloController.java", "Hello World!", "Hello DevTools!");
            app.waitUntil("the new greeting", () -> app.body("/hello").equals("Hello DevTools!"));

            JsonNode after = runtime(app);
            assertThat(after.get("pid")).isEqualTo(before.get("pid"));
            assertThat(after.get("contextId")).isNotEqualTo(before.get("contextId"));
        }
    }

    @Test
    void templateChangeShowsUpWithoutARestart() throws Exception {
        try (RunningApp app = new RunningApp(workDir)) {
            assertThat(app.body("/")).contains("Original heading");
            JsonNode before = runtime(app);

            app.editResource("templates/index.html", "Original heading", "Edited heading");
            app.waitUntil("the new heading", () -> app.body("/").contains("Edited heading"));
            RunningApp.pause(Duration.ofSeconds(3)); // longer than DevTools needs to notice a change

            assertThat(runtime(app).get("contextId")).isEqualTo(before.get("contextId"));
        }
    }

    @Test
    void triggerFileHoldsTheRestartUntilYouAskForIt() throws Exception {
        try (RunningApp app = new RunningApp(workDir,
                "-Dspring.devtools.restart.trigger-file=.reloadtrigger")) {
            app.editJava("HelloController.java", "Hello World!", "Hello DevTools!");
            RunningApp.pause(Duration.ofSeconds(3));
            assertThat(app.body("/hello")).isEqualTo("Hello World!");

            app.writeResource(".reloadtrigger", "1");
            app.waitUntil("the new greeting", () -> app.body("/hello").equals("Hello DevTools!"));
        }
    }

    @Test
    void deserializingWithoutAClassLoaderBreaksOnlyUnderDevTools() throws Exception {
        try (RunningApp app = new RunningApp(workDir)) {
            assertThat(app.statusOf("/note/broken")).isEqualTo(500);
            assertThat(app.body("/note/broken"))
                    .contains("com.example.demo.Note cannot be cast to class com.example.demo.Note");
            assertThat(app.body("/note/fixed")).isEqualTo("saved note");
        }
    }

    @Test
    void sameCodeWorksWhenRestartIsSwitchedOff() throws Exception {
        try (RunningApp app = new RunningApp(workDir, "-Dspring.devtools.restart.enabled=false")) {
            assertThat(runtime(app).get("yourCode").asString()).isEqualTo("AppClassLoader");
            assertThat(app.body("/note/broken")).isEqualTo("saved note");
        }
    }

    @Test
    void liveReloadIsOffUnlessYouEnableIt() throws Exception {
        try (RunningApp app = new RunningApp(workDir)) {
            assertThat(app.log()).doesNotContain("LiveReload server is running");
        }
    }

    @Test
    void liveReloadStillStartsWhenEnabled() throws Exception {
        try (RunningApp app = new RunningApp(workDir,
                "-Dspring.devtools.livereload.enabled=true", "-Dspring.devtools.livereload.port=0")) {
            app.waitUntil("LiveReload", () -> contains(app, "LiveReload server is running"));
        }
    }

    private static boolean contains(RunningApp app, String text) {
        try {
            return app.log().contains(text);
        } catch (java.io.IOException e) {
            return false;
        }
    }

    private static JsonNode runtime(RunningApp app) {
        return JsonMapper.shared().readTree(app.body("/runtime"));
    }
}
