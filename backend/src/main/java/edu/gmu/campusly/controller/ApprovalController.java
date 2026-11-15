package edu.gmu.campusly.controller;
import edu.gmu.campusly.model.*;
import edu.gmu.campusly.service.ApprovalService;
import edu.gmu.campusly.security.ApiAccessInterceptor;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api")
public class ApprovalController {
 private final ApprovalService approvals;
 public ApprovalController(ApprovalService approvals) { this.approvals=approvals; }
 public record Review(ApprovalStatus status,String note) {}
 @GetMapping("/admin/users") public List<UserAccount> users(@RequestAttribute(ApiAccessInterceptor.PRINCIPAL) UserAccount user) { return approvals.accounts(user); }
 @PutMapping("/admin/users/{uid}") public UserAccount reviewUser(@RequestAttribute(ApiAccessInterceptor.PRINCIPAL) UserAccount user,@PathVariable String uid,@RequestBody Review review) {
  return approvals.reviewAccount(user,uid,review.status());
 }
 @GetMapping("/requests") public List<ResourceRequest> requests(@RequestAttribute(ApiAccessInterceptor.PRINCIPAL) UserAccount user) { return approvals.requests(user); }
 @PostMapping("/requests") @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
 public ResourceRequest submit(@RequestAttribute(ApiAccessInterceptor.PRINCIPAL) UserAccount user,@RequestBody JsonNode body) { return approvals.submit(user,body); }
 @PutMapping("/admin/requests/{id}") public ResourceRequest reviewRequest(@RequestAttribute(ApiAccessInterceptor.PRINCIPAL) UserAccount user,@PathVariable String id,@RequestBody Review review) {
  return approvals.reviewRequest(user,id,review.status(),review.note());
 }
}

