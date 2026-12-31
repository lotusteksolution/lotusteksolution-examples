package com.example.scopes;

import java.util.List;

import com.example.scopes.broken.BrokenCheckoutService;
import com.example.scopes.broken.ProxiedReceipt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PrototypeScopeTest {

    @Autowired
    ApplicationContext context;

    @Autowired
    CheckoutService checkoutService;

    @Test
    void singletonIsSharedAndPrototypeIsNot() {
        assertThat(context.getBean(PriceCatalog.class)).isSameAs(context.getBean(PriceCatalog.class));
        assertThat(context.getBean(Receipt.class)).isNotSameAs(context.getBean(Receipt.class));
    }

    @Test
    @DirtiesContext // the broken service keeps its state
    void injectedPrototypeBillsBobForAnnsKeyboard(@Autowired BrokenCheckoutService broken) {
        assertThat(broken.checkout(List.of("keyboard")).total()).isEqualTo(80);

        Receipt bob = broken.checkout(List.of("mouse"));

        assertThat(bob.items()).containsExactly("keyboard", "mouse");
        assertThat(bob.total()).isEqualTo(105); // should be 25
    }

    @Test
    void objectProviderGivesEveryCheckoutItsOwnReceipt() {
        Receipt ann = checkoutService.checkout(List.of("keyboard"));
        Receipt bob = checkoutService.checkout(List.of("mouse"));

        assertThat(ann.total()).isEqualTo(80);
        assertThat(bob.total()).isEqualTo(25);
    }

    @Test
    void scopedProxyOnPrototypeForgetsEverything(@Autowired ProxiedReceipt receipt) {
        receipt.add("keyboard");

        assertThat(receipt.total()).isZero(); // total() ran on a new object
    }
}
