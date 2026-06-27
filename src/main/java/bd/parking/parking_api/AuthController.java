package bd.parking.parking_api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
  private final JwtUtil jwtUtil;

  public AuthController(JwtUtil jwtUtil){
    this.jwtUtil=jwtUtil;
  }

  @PostMapping("/login")
   public String login(@RequestBody LoginRequest request) {
        if (request.username.equals("admin") && request.password.equals("1234")) {
            return jwtUtil.generateToken(request.username);
        }
        return "Invalid credentials";
    }
}
