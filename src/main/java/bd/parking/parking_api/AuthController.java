package bd.parking.parking_api;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final String adminUser;
    private final String adminPassword;

    public AuthController(JwtUtil jwtUtil,
                          @Value("${app.admin.username}") String adminUser,
                          @Value("${app.admin.password}") String adminPassword) {
        this.jwtUtil = jwtUtil;
        this.adminUser = adminUser;
        this.adminPassword = adminPassword;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {
        boolean ok = request.username != null && request.password != null
                && request.username.equals(adminUser)
                && request.password.equals(adminPassword);

        if (ok) {
            return ResponseEntity.ok(Map.of("token", jwtUtil.generateToken(request.username)));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid username or password"));
    }
}
