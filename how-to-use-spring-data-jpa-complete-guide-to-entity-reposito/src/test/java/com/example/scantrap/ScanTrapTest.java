package com.example.scantrap;

import com.example.scantrap.gadget.Gadget;
import com.example.scantrap.gadget.GadgetRepository;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ScanTrapTest {

    @Autowired
    ObjectProvider<GadgetRepository> repository;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Test
    void enableJpaRepositoriesInAConfigPackageHidesTheRepository() {
        // the entity is found, because Boot still scans from the main class ...
        assertThat(entityManagerFactory.getMetamodel().entity(Gadget.class)).isNotNull();
        // ... but the repository bean does not exist
        assertThat(repository.getIfAvailable()).isNull();
    }
}
