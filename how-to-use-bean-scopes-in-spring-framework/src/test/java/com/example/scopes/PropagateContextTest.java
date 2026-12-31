package com.example.scopes;

import com.example.scopes.broken.BrokenAuditLog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.ScopeNotActiveException;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.task.execution.propagate-context=true")
class PropagateContextTest {

    @Test
    void propagateContextDoesNotCarryTheRequestScope(@Autowired BrokenAuditLog broken) {
        assertThatThrownBy(() -> broken.record(80).get())
                .hasCauseInstanceOf(ScopeNotActiveException.class);
    }
}
