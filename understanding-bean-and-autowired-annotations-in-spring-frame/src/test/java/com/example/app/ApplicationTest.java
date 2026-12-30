package com.example.app;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class ApplicationTest {

    @Autowired
    UserService userService;

    @Autowired
    PurgeService purgeService;

    @Test
    void eachServiceGetsTheRightRepository() {
        assertThat(userService.getUserInfo()).isEqualTo("Live users: [Ana, Minh]");
        assertThat(purgeService.nextBatch()).isEqualTo("To purge: [Old Bob, Old Eve]");
    }

    @Test
    void mainPrintsBothLists(CapturedOutput output) {
        Application.main(new String[0]);

        assertThat(output).contains("Live users: [Ana, Minh]", "To purge: [Old Bob, Old Eve]");
    }
}
