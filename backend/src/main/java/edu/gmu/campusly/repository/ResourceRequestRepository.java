package edu.gmu.campusly.repository;
import edu.gmu.campusly.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public class ResourceRequestRepository {
 private final JdbcTemplate jdbc;
 public ResourceRequestRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 private ResourceRequest read(java.sql.ResultSet r) throws java.sql.SQLException {
  return new ResourceRequest(r.getString("id"),r.getString("userId"),r.getString("email"),r.getString("resourceId"),
   r.getString("date"),r.getInt("start"),r.getInt("end"),r.getString("purpose"),ApprovalStatus.valueOf(r.getString("status")),
   r.getString("createdAt"),r.getString("reviewedAt"),r.getString("reviewedBy"),r.getString("reviewNote"),r.getString("bookingId"));
 }
 public List<ResourceRequest> list(UserAccount user) {
  return user.isAdmin()?jdbc.query("SELECT * FROM resource_requests ORDER BY createdAt DESC",(r,n)->read(r)):
   jdbc.query("SELECT * FROM resource_requests WHERE userId=? ORDER BY createdAt DESC",(r,n)->read(r),user.uid());
 }
 public ResourceRequest find(String id) {
  return jdbc.query("SELECT * FROM resource_requests WHERE id=?",(r,n)->read(r),id).stream().findFirst()
   .orElseThrow(()->new edu.gmu.campusly.exception.CampusException(404,"Request not found"));
 }
 public ResourceRequest insert(UserAccount user,Booking b) {
  String id=UUID.randomUUID().toString();
  jdbc.update("INSERT INTO resource_requests(id,userId,email,resourceId,date,start,end,purpose,status,createdAt) VALUES(?,?,?,?,?,?,?,?,'PENDING',?)",
   id,user.uid(),user.email(),b.getResourceId(),b.getDate(),b.getStart(),b.getEnd(),b.getPurpose(),java.time.Instant.now().toString());
  return find(id);
 }
 public void review(String id,ApprovalStatus status,String admin,String note,String bookingId) {
  int changed=jdbc.update("UPDATE resource_requests SET status=?,reviewedAt=?,reviewedBy=?,reviewNote=?,bookingId=? WHERE id=? AND status='PENDING'",
   status.name(),java.time.Instant.now().toString(),admin,note,bookingId,id);
  if(changed!=1)throw new edu.gmu.campusly.exception.CampusException(409,"Request has already been reviewed.");
 }
}

