package com.example.demo;

import com.example.demo.controller.UserController;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;

class SliceContentsTest {

    @Nested
    @SpringBootTest
    class FullContext {

        @Test
        void loadsEveryLayer(@Autowired ApplicationContext context) {
            report("@SpringBootTest", context);
            assertThat(has(context, UserController.class)).isTrue();
            assertThat(has(context, UserService.class)).isTrue();
            assertThat(has(context, UserRepository.class)).isTrue();
        }
    }

    @Nested
    @WebMvcTest(UserController.class)
    class WebSlice {

        @MockitoBean
        private UserService userService;

        @Test
        void loadsTheControllerButNoRepository(@Autowired ApplicationContext context) {
            report("@WebMvcTest", context);
            assertThat(has(context, UserController.class)).isTrue();
            assertThat(has(context, UserRepository.class)).isFalse();
        }
    }

    @Nested
    @DataJpaTest
    class JpaSlice {

        @Test
        void loadsTheRepositoryButNoServiceOrController(@Autowired ApplicationContext context) {
            report("@DataJpaTest", context);
            assertThat(has(context, UserRepository.class)).isTrue();
            assertThat(has(context, UserService.class)).isFalse();
            assertThat(has(context, UserController.class)).isFalse();
        }
    }

    private static boolean has(ApplicationContext context, Class<?> type) {
        return context.getBeanNamesForType(type).length > 0;
    }

    private static void report(String annotation, ApplicationContext context) {
        System.out.println("BEANS " + annotation + " = " + context.getBeanDefinitionCount());
    }
}
