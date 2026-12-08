package org.thecouponbureau.validate.basket;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class BasketValidationSdkTest {

    @Test
    void exposesMavenProjectVersion() {
        assertEquals("1.0.0", BasketValidationSdk.getVersion());
    }
}
