package edu.gmu.campusly.repository;
import edu.gmu.campusly.model.*;
import edu.gmu.campusly.security.IdentityVerifier.VerifiedIdentity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public class AccountRepository {
 private final JdbcTemplate jdbc;
 public AccountRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 private UserAccount read(java.sql.ResultSet r) throws java.sql.SQLException {
  return new UserAccount(r.getString("uid"),r.getString("email"),r.getString("name"),"USER",ApprovalStatus.valueOf(r.getString("status")));
 }
 public UserAccount register(VerifiedIdentity identity) {
  jdbc.update("INSERT INTO user_accounts(uid,email,name,status,createdAt) VALUES(?,?,?,'PENDING',?) ON CONFLICT(uid) DO UPDATE SET email=excluded.email,name=excluded.name",
   identity.uid(),identity.email(),identity.name(),java.time.Instant.now().toString());
  return find(identity.uid());
 }
 public UserAccount find(String uid) {
  return jdbc.query("SELECT * FROM user_accounts WHERE uid=?",(r,n)->read(r),uid).stream().findFirst()
   .orElseThrow(()->new edu.gmu.campusly.exception.CampusException(401,"Sign in again."));
 }
 public List<UserAccount> all() { return jdbc.query("SELECT * FROM user_accounts ORDER BY createdAt DESC",(r,n)->read(r)); }
 public void review(String uid, ApprovalStatus status, String admin) {
  if(jdbc.update("UPDATE user_accounts SET status=?,reviewedBy=?,reviewedAt=? WHERE uid=?",status.name(),admin,java.time.Instant.now().toString(),uid)==0)
   throw new edu.gmu.campusly.exception.CampusException(404,"Account not found");
 }
}

