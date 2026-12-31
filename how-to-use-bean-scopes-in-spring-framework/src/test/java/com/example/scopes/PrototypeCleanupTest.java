package com.example.scopes;

import jakarta.annotation.PreDestroy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Scope;

import static org.assertj.core.api.Assertions.assertThat;

class PrototypeCleanupTest {

    static class ExportFile {
        boolean closed;

        @PreDestroy
        void close() {
            closed = true;
        }
    }

    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    static class PrototypeExportFile extends ExportFile {
    }

    @Test
    void springDestroysSingletonsButNotPrototypes() {
        var context = new AnnotationConfigApplicationContext(ExportFile.class, PrototypeExportFile.class);
        ExportFile singleton = context.getBean("prototypeCleanupTest.ExportFile", ExportFile.class);
        ExportFile prototype = context.getBean(PrototypeExportFile.class);

        context.close();

        assertThat(singleton.closed).isTrue();
        assertThat(prototype.closed).isFalse(); // nobody called close()
    }

    @Test
    void youCanAskSpringToDestroyAPrototype() {
        try (var context = new AnnotationConfigApplicationContext(PrototypeExportFile.class)) {
            PrototypeExportFile file = context.getBean(PrototypeExportFile.class);

            context.getBeanFactory().destroyBean(file);

            assertThat(file.closed).isTrue();
        }
    }
}
