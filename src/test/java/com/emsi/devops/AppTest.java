package com.emsi.devops;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests unitaires JUnit 5 pour la classe App.
 */
class AppTest {

    private final App app = new App();

    @Test
    void testEnvironment() {
        assertEquals("DEVELOPPEMENT (dev)", app.getEnvironment());
    }

    @Test
    void testGreeting() {
        assertEquals("Hello DevOps & Multibranch Pipeline!", app.getGreeting());
    }

    @Test
    void testAdd() {
        assertEquals(15, app.add(10, 5));
    }
}
