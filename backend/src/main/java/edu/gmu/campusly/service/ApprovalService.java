package edu.gmu.campusly.service;
import edu.gmu.campusly.model.*;
import edu.gmu.campusly.repository.*;
import edu.gmu.campusly.exception.CampusException;
import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class ApprovalService {
 private final AccountRepository accounts;
 private final ResourceRequestRepository requests;
 private final CampusService campus;
 private final ObjectMapper mapper;
 public ApprovalService(AccountRepository accounts,ResourceRequestRepository requests,CampusService campus,ObjectMapper mapper) {
  this.accounts=accounts;this.requests=requests;this.campus=campus;this.mapper=mapper;
 }
 private void admin(UserAccount user) { if(!user.isAdmin())throw new CampusException(403,"Administrator access required."); }
 private void decision(ApprovalStatus status) { if(status==null||status==ApprovalStatus.PENDING)throw new CampusException(400,"Choose APPROVED or REJECTED."); }
 public List<UserAccount> accounts(UserAccount user) { admin(user);return accounts.all(); }
 public UserAccount reviewAccount(UserAccount admin,String uid,ApprovalStatus status) {
  admin(admin);decision(status);
  return campus.inTransaction(()->{accounts.review(uid,status,admin.email());return accounts.find(uid);});
 }
 public List<ResourceRequest> requests(UserAccount user) { user.requireApproved();return requests.list(user); }
 public ResourceRequest submit(UserAccount user,JsonNode body) {
  if(user.isAdmin())throw new CampusException(403,"Submit requests using an approved Google user account.");
  return campus.inTransaction(()->submitInside(accounts.find(user.uid()),body));
 }
 private ResourceRequest submitInside(UserAccount user,JsonNode body) {
  user.requireApproved();
  Booking proposal;
  try { proposal=mapper.treeToValue(body,Booking.class); }
  catch(Exception e) { throw new CampusException(400,"Invalid booking proposal."); }
  if(proposal==null)throw new CampusException(400,"A booking proposal is required.");
  // Ignore client-supplied identity. Ownership always comes from the verified account.
  proposal.setId(UUID.randomUUID().toString());proposal.setBookedBy(user.email());
  campus.validateBooking(proposal);
  return requests.insert(user,proposal);
 }
 /** Reservation and review commit together. Failure leaves the request pending. */
 public ResourceRequest reviewRequest(UserAccount admin,String id,ApprovalStatus status,String note) {
  return campus.inTransaction(()->reviewInside(admin,id,status,note));
 }
 private ResourceRequest reviewInside(UserAccount admin,String id,ApprovalStatus status,String note) {
  admin(admin);decision(status);
  if(note!=null&&note.length()>500)throw new CampusException(400,"Review note must be at most 500 characters.");
  ResourceRequest request=requests.find(id);
  if(request.status()!=ApprovalStatus.PENDING)throw new CampusException(409,"Request has already been reviewed.");
  String bookingId=null;
  if(status==ApprovalStatus.APPROVED) {
   accounts.find(request.userId()).requireApproved();
   var proposal=Map.of("resourceId",request.resourceId(),"date",request.date(),"start",request.start(),
    "end",request.end(),"purpose",request.purpose(),"bookedBy",request.email());
   bookingId=campus.save("bookings",null,mapper.valueToTree(proposal)).getId();
  }
  requests.review(id,status,admin.email(),note==null?"":note,bookingId);
  return requests.find(id);
 }
}

