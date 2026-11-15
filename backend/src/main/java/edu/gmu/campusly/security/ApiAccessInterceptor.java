package edu.gmu.campusly.security;
import edu.gmu.campusly.model.UserAccount;
import edu.gmu.campusly.service.AuthenticationService;
import edu.gmu.campusly.exception.CampusException;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
@Component
public class ApiAccessInterceptor implements HandlerInterceptor {
 public static final String PRINCIPAL="campusly.principal";
 private final AuthenticationService authentication;
 public ApiAccessInterceptor(AuthenticationService authentication) { this.authentication=authentication; }
 public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) {
  response.setHeader("Cache-Control","no-store");
  boolean read="GET".equals(request.getMethod());
  // A custom header on every write prevents cross-site form submission. No CORS origins are allowed.
  if(!read && !"true".equals(request.getHeader("X-Campusly-Request")))
   throw new CampusException(403,"Missing same-origin request header.");
  String path=request.getRequestURI().substring(request.getContextPath().length());
  if(path.equals("/api/auth/admin/login") && "POST".equals(request.getMethod())) return true;
  if(path.equals("/api/auth/logout") && "POST".equals(request.getMethod())) return true;
  UserAccount user=null;
  var session=request.getSession(false);
  if(session!=null) user=(UserAccount)session.getAttribute(AuthenticationService.ADMIN_SESSION);
  if(user==null) {
   String bearer=request.getHeader("Authorization");
   if(bearer==null || !bearer.startsWith("Bearer ")) throw new CampusException(401,"Sign in required.");
   user=authentication.google(bearer.substring(7));
  }
  request.setAttribute(PRINCIPAL,user);
  if(path.equals("/api/auth/me") && read) return true;
  user.requireApproved();
  if(user.isAdmin()) return true;
  if((path.equals("/api/state") || path.equals("/api/resources") || path.startsWith("/api/resources/") || path.equals("/api/requests")) && read) return true;
  if(path.equals("/api/requests") && "POST".equals(request.getMethod())) return true;
  throw new CampusException(403,"Administrator access required.");
 }
}

