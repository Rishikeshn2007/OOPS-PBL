package edu.gmu.campusly.controller;
import edu.gmu.campusly.model.UserAccount;
import edu.gmu.campusly.service.AuthenticationService;
import edu.gmu.campusly.security.ApiAccessInterceptor;
import jakarta.servlet.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
 private final AuthenticationService authentication;
 public AuthController(AuthenticationService authentication) { this.authentication=authentication; }
 public record AdminLogin(String email,String password) {}
 @PostMapping("/admin/login") public UserAccount login(@RequestBody AdminLogin input,HttpServletRequest request) {
  var admin=authentication.admin(input.email(),input.password(),request.getRemoteAddr());
  var old=request.getSession(false);if(old!=null)old.invalidate();
  request.getSession(true).setAttribute(AuthenticationService.ADMIN_SESSION,admin);
  return admin;
 }
 @GetMapping("/me") public UserAccount me(@RequestAttribute(ApiAccessInterceptor.PRINCIPAL) UserAccount user) { return user; }
 @PostMapping("/logout") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
 public void logout(HttpServletRequest request) { var session=request.getSession(false);if(session!=null)session.invalidate(); }
}

