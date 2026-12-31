package com.example.userservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.userservice.broken.BrokenSignupService;
import com.example.userservice.service.UserService;
import com.example.userservice.service.WelcomeService;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class ServiceProxyTest {

    @Autowired ApplicationContext context;
    @Autowired WelcomeService welcomeService;
    @Autowired UserService userService;
    @Autowired BrokenSignupService broken;

    @Test
    void serviceIsOneSharedBeanNamedAfterTheClass() {
        assertThat(context.getBean("welcomeService")).isSameAs(welcomeService);
        assertThat(context.isSingleton("welcomeService")).isTrue();
    }

    @Test
    void serviceAloneIsAPlainObject() {
        assertThat(AopUtils.isAopProxy(welcomeService)).isFalse();
        assertThat(welcomeService.getClass()).isEqualTo(WelcomeService.class);
    }

    @Test
    void transactionalIsWhatAddsTheProxy() {
        assertThat(AopUtils.isCglibProxy(userService)).isTrue();
    }

    @Test
    void finalMethodRunsOnTheEmptyProxy() {
        assertThatThrownBy(() -> broken.countUsers())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("this.users");
    }
}
