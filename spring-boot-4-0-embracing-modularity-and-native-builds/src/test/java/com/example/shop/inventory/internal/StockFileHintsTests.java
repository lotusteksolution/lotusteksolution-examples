package com.example.shop.inventory.internal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.aot.generate.GenerationContext;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.aot.test.generate.TestGenerationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.aot.ApplicationContextAotGenerator;

class StockFileHintsTests {

    @Test
    void aotProcessingKeepsTheStockFileAndItsRecord() {
        GenerationContext generation = new TestGenerationContext();
        try (var context = new AnnotationConfigApplicationContext()) {
            context.register(StockFile.class);
            new ApplicationContextAotGenerator().processAheadOfTime(context, generation);
        }

        RuntimeHints hints = generation.getRuntimeHints();
        assertThat(RuntimeHintsPredicates.resource().forResource("stock.json")).accepts(hints);
        assertThat(RuntimeHintsPredicates.reflection().onType(StockItem.class)
                .withMemberCategory(MemberCategory.INVOKE_DECLARED_CONSTRUCTORS)).accepts(hints);
    }
}
