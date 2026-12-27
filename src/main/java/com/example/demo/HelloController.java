package com.example.demo;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
@RestController
public class HelloController {
    @Value("${app.message:Bonjour depuis Spring Boot!}") private String message;
    @Value("${app.environment:local}") private String environment;
    @Value("${spring.datasource.url:}") private String url;
    @Value("${spring.datasource.username:}") private String username;
    @Value("${spring.datasource.password:}") private String password;
    @GetMapping({"/hello","/"})
    public Map<String,Object> hello() { return ConfigView.response(message,environment,password); }
    @GetMapping("/db-check")
    public ResponseEntity<Map<String,String>> dbCheck() {
        if (url.isBlank() || username.isBlank() || password.isBlank())
            return ResponseEntity.status(503).body(Map.of("status","NOT_CONFIGURED"));
        try (var conn=DriverManager.getConnection(url,username,password);
             var statement=conn.createStatement();
             var rs=statement.executeQuery("SELECT 1")) {
            return rs.next() && rs.getInt(1)==1 ? ResponseEntity.ok(Map.of("status","UP")) :
                ResponseEntity.status(503).body(Map.of("status","DOWN"));
        } catch (SQLException ex) {
            return ResponseEntity.status(503).body(Map.of("status","DOWN"));
        }
    }
}
