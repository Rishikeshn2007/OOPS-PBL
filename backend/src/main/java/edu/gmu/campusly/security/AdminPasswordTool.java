package edu.gmu.campusly.security;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
/** Runs before Spring starts: no web server or database is needed to generate a hash. */
public final class AdminPasswordTool {
 private AdminPasswordTool() {}
 public static void main(String[] args) {
  var console=System.console();
  if(console==null)throw new IllegalStateException("Run from an interactive terminal: java -jar campusly.jar --hash-admin-password");
  char[] password=console.readPassword("Choose a Campusly admin password (12+ characters): ");
  char[] confirm=console.readPassword("Confirm password: ");
  try {
   if(password.length<12 || new String(password).getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
    throw new IllegalArgumentException("Use at least 12 characters and at most 72 UTF-8 bytes.");
   if(!java.util.Arrays.equals(password,confirm))throw new IllegalArgumentException("Passwords do not match.");
   console.printf("%s%n",new BCryptPasswordEncoder(12).encode(new String(password)));
  } finally { java.util.Arrays.fill(password,'\0');java.util.Arrays.fill(confirm,'\0'); }
 }
}
