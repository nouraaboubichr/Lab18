package com.example.demo;
import java.util.Map;
public final class ConfigView {
    private ConfigView() {}
    public static Map<String,Object> response(String message, String environment, String password) {
        return Map.of("message",message,"environment",environment,
            "databasePasswordConfigured",password != null && !password.isBlank());
    }
}
