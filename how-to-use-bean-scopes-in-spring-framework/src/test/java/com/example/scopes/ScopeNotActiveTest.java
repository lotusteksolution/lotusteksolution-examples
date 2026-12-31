package com.example.scopes;

import com.example.scopes.broken.BrokenAuditLog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.ScopeNotActiveException;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest // also binds a mock request to the test thread
class ScopeNotActiveTest {

    @Autowired
    RequestInfo requestInfo;

    @Test
    void asyncThreadHasNoRequest(@Autowired BrokenAuditLog broken) {
        assertThat(requestInfo.id()).isNotBlank(); // works on the request thread

        assertThatThrownBy(() -> broken.record(80).get())
                .hasCauseInstanceOf(ScopeNotActiveException.class)
                .hasMessageContaining("Scope 'request' is not active for the current thread");
    }

    @Test
    void passingTheValueWorks(@Autowired AuditLog auditLog) throws Exception {
        String id = requestInfo.id();

        assertThat(auditLog.record(id, 80).get()).isEqualTo("request " + id + " paid 80");
    }
}
