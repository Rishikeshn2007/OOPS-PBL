package edu.gmu.campusly.security;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.*;
import com.google.firebase.auth.*;
import edu.gmu.campusly.exception.CampusException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
@Component
public class FirebaseIdentityVerifier implements IdentityVerifier {
 private final String projectId;
 private final String credentialsFile;
 private FirebaseAuth auth;
 public FirebaseIdentityVerifier(@Value("${campusly.firebase.project-id:}") String projectId,
  @Value("${campusly.firebase.credentials-file:}") String credentialsFile) {
  this.projectId=projectId;this.credentialsFile=credentialsFile;
 }
 private synchronized FirebaseAuth auth() {
  if(projectId.isBlank()) throw new CampusException(503,"Firebase is not configured. Set FIREBASE_PROJECT_ID and GOOGLE_APPLICATION_CREDENTIALS.");
  if(auth==null) {
   try {
    GoogleCredentials credentials;
    if(credentialsFile.isBlank())credentials=GoogleCredentials.getApplicationDefault();
    else {
     try(var input=java.nio.file.Files.newInputStream(java.nio.file.Path.of(credentialsFile))) {
      credentials=GoogleCredentials.fromStream(input);
     }
    }
    var options=FirebaseOptions.builder().setProjectId(projectId).setCredentials(credentials).build();
    auth=FirebaseAuth.getInstance(FirebaseApp.initializeApp(options,"campusly"));
   } catch(Exception e) { throw new CampusException(503,"Firebase server credentials are unavailable. Contact the administrator."); }
  }
  return auth;
 }
 public VerifiedIdentity verify(String token) {
  FirebaseAuth firebase=auth();
  try {
   FirebaseToken decoded=firebase.verifyIdToken(token,true);
   Object provider=decoded.getClaims().get("firebase");
   if(!decoded.isEmailVerified() || !(provider instanceof java.util.Map<?,?> claims)
      || !"google.com".equals(claims.get("sign_in_provider")))
    throw new CampusException(401,"Sign in using a verified Google account.");
   return new VerifiedIdentity(decoded.getUid(),decoded.getEmail(),decoded.getName()==null?decoded.getEmail():decoded.getName());
  } catch(FirebaseAuthException | IllegalArgumentException e) { throw new CampusException(401,"Invalid or expired Google sign-in. Sign in again."); }
 }
}

