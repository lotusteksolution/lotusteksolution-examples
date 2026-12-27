package com.lotustek.openmodels;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("local")
class OpenModelsApplicationTest {

    @Autowired
    OpenModelProperties props;

    @Test
    void localProfileSwapsOnlyUrlAndModel() {
        assertThat(props.baseUrl()).isEqualTo("http://127.0.0.1:8080/v1");
        assertThat(props.model()).isEqualTo("qwen4-35b-a3b");
        assertThat(props.routing()).isNull();
        assertThat(props.hasApiKey()).isFalse();
    }
}
