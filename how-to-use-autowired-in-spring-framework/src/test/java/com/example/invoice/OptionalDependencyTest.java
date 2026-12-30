package com.example.invoice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.stereotype.Component;

/** What each style does when there are zero or two AuditLog beans. */
class OptionalDependencyTest {

    private final ApplicationContextRunner noAuditLog = new ApplicationContextRunner()
            .withBean(TaxRates.class);

    private final ApplicationContextRunner twoAuditLogs = noAuditLog
            .withBean("fileLog", AuditLog.class, () -> entry -> { })
            .withBean("dbLog", AuditLog.class, () -> entry -> { });

    @Component
    static class RequiredParameter {
        RequiredParameter(AuditLog auditLog) {
        }
    }

    @Component
    static class OptionalField {
        @Autowired(required = false)
        private AuditLog auditLog;
    }

    @Component
    static class OptionalParameter {
        final Optional<AuditLog> auditLog;

        OptionalParameter(Optional<AuditLog> auditLog) {
            this.auditLog = auditLog;
        }
    }

    @Component
    static class NullableParameter {
        final @Nullable AuditLog auditLog;

        NullableParameter(@Nullable AuditLog auditLog) {
            this.auditLog = auditLog;
        }
    }

    @Component
    static class ProviderParameter {
        final ObjectProvider<AuditLog> auditLog;

        ProviderParameter(ObjectProvider<AuditLog> auditLog) {
            this.auditLog = auditLog;
        }
    }

    @Component
    static class ListParameter {
        final List<AuditLog> auditLogs;

        ListParameter(List<AuditLog> auditLogs) {
            this.auditLogs = auditLogs;
        }
    }

    @Component
    static class ListField {
        @Autowired
        private List<AuditLog> auditLogs;
    }

    @Component
    static class TwoArgumentSetter {

        private TaxRates taxRates;
        private AuditLog auditLog;

        @Autowired(required = false)
        void configure(TaxRates taxRates, AuditLog auditLog) {
            this.taxRates = taxRates;
            this.auditLog = auditLog;
        }
    }

    @Test
    void requiredParameterStopsStartup() {
        noAuditLog.withUserConfiguration(RequiredParameter.class).run(context ->
                assertThat(context).getFailure().hasRootCauseInstanceOf(NoSuchBeanDefinitionException.class));
    }

    @Test
    void optionalStylesStartWithoutTheBean() {
        noAuditLog.withUserConfiguration(OptionalField.class, OptionalParameter.class,
                NullableParameter.class, ProviderParameter.class).run(context -> {
            assertThat(context.getBean(OptionalField.class).auditLog).isNull();
            assertThat(context.getBean(OptionalParameter.class).auditLog).isEmpty();
            assertThat(context.getBean(NullableParameter.class).auditLog).isNull();
            assertThat(context.getBean(ProviderParameter.class).auditLog.getIfAvailable()).isNull();
        });
    }

    @Test
    void optionalStylesStillFailWithTwoBeans() {
        for (Class<?> style : List.of(OptionalField.class, OptionalParameter.class, NullableParameter.class)) {
            twoAuditLogs.withUserConfiguration(style).run(context ->
                    assertThat(context).getFailure()
                            .hasRootCauseInstanceOf(NoUniqueBeanDefinitionException.class));
        }
    }

    @Test
    void providerLetsYouHandleTwoBeans() {
        twoAuditLogs.withUserConfiguration(ProviderParameter.class).run(context -> {
            ObjectProvider<AuditLog> provider = context.getBean(ProviderParameter.class).auditLog;
            assertThat(provider.getIfUnique()).isNull();
            assertThat(provider.stream()).hasSize(2);
            assertThatExceptionOfType(NoUniqueBeanDefinitionException.class)
                    .isThrownBy(() -> provider.ifAvailable(log -> log.record("entry")));
        });
    }

    @Test
    void requiredParameterFailsWithTwoBeansButListTakesBoth() {
        twoAuditLogs.withUserConfiguration(RequiredParameter.class).run(context ->
                assertThat(context).getFailure()
                        .hasRootCauseInstanceOf(NoUniqueBeanDefinitionException.class));
        twoAuditLogs.withUserConfiguration(ListParameter.class).run(context ->
                assertThat(context.getBean(ListParameter.class).auditLogs).hasSize(2));
    }

    @Test
    void emptyListWorksInAConstructorButNotInAField() {
        noAuditLog.withUserConfiguration(ListParameter.class).run(context ->
                assertThat(context.getBean(ListParameter.class).auditLogs).isEmpty());
        noAuditLog.withUserConfiguration(ListField.class).run(context ->
                assertThat(context).getFailure().hasRootCauseInstanceOf(NoSuchBeanDefinitionException.class));
    }

    @Test
    void optionalSetterIsSkippedAsAWhole() {
        noAuditLog.withUserConfiguration(TwoArgumentSetter.class).run(context -> {
            TwoArgumentSetter bean = context.getBean(TwoArgumentSetter.class);
            assertThat(bean.auditLog).isNull();
            assertThat(bean.taxRates).isNull();
        });
    }
}
