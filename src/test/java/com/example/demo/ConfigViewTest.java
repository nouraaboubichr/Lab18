package com.example.demo;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ConfigViewTest {
    @Test void noPasswordLeak() {
        var result=ConfigView.response("Bonjour","staging","test-only");
        assertEquals(true,result.get("databasePasswordConfigured"));
        assertFalse(result.toString().contains("test-only"));
    }
    @Test void missingPassword() {
        assertEquals(false,ConfigView.response("Bonjour","dev","").get("databasePasswordConfigured"));
    }
}
