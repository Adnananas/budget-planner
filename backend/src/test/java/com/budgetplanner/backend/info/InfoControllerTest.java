package com.budgetplanner.backend.info;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InfoControllerTest {

    @Test
    void returnsConfiguredVersion() {
        assertEquals("v9.9.9", new InfoController("v9.9.9").version().get("version"));
    }
}
