package com.example.scantrap.gadget;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // does not help: only the @EnableJpaRepositories packages are searched
public interface GadgetRepository extends JpaRepository<Gadget, Long> {
}
