package edu.gmu.campusly.service;
import edu.gmu.campusly.model.*;
import edu.gmu.campusly.repository.AccountRepository;
import edu.gmu.campusly.security.IdentityVerifier;
import edu.gmu.campusly.exception.CampusException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class AuthenticationService {
 public static final String ADMIN_SESSION="CAMPUSLY_ADMIN";
 private final AccountRepository accounts;
 private final IdentityVerifier verifier;
 private final String email, passwordHash;
 private final BCryptPasswordEncoder passwords=new BCryptPasswordEncoder();
 private final Map<String,Attempt> attempts=new HashMap<>();
 private record Attempt(int count,long until) {}
 public AuthenticationService(AccountRepository accounts, IdentityVerifier verifier,
  @Value("${campusly.admin.email:}") String email,@Value("${campusly.admin.password-hash:}") String passwordHash,
  @Value("${campusly.admin.password:}") String password) {
  this.accounts=accounts;this.verifier=verifier;this.email=email;
  if(passwordHash.isBlank()&&!password.isEmpty()) {
   if(password.length()<12||password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
    throw new IllegalArgumentException("CAMPUSLY_ADMIN_PASSWORD must contain at least 12 characters and at most 72 UTF-8 bytes.");
   this.passwordHash=passwords.encode(password);
  } else this.passwordHash=passwordHash;
 }
 public UserAccount google(String token) { return accounts.register(verifier.verify(token)); }
 public synchronized UserAccount admin(String inputEmail,String password,String address) {
  long now=System.currentTimeMillis();
  attempts.entrySet().removeIf(e->e.getValue().until()<now);
  var a=attempts.getOrDefault(address,new Attempt(0,now+900000));
  if(a.count()>=5) throw new CampusException(429,"Too many attempts. Try again in 15 minutes.");
  if(email.isBlank()||passwordHash.isBlank()) throw new CampusException(503,"Administrator credentials are not configured.");
  boolean matches=false;
  if(password!=null && password.length()<=72) {
   try { matches=passwords.matches(password,passwordHash); } catch(IllegalArgumentException ignored) {}
  }
  if(inputEmail==null||!email.equalsIgnoreCase(inputEmail.trim())||!matches) {
   attempts.put(address,new Attempt(a.count()+1,a.until()));
   throw new CampusException(401,"Invalid administrator email or password.");
  }
  attempts.remove(address);
  return new UserAccount("admin",email,"Administrator","ADMIN",ApprovalStatus.APPROVED);
 }
}

