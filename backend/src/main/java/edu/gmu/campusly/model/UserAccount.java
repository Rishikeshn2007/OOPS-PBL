package edu.gmu.campusly.model;
/** Immutable identity and approval snapshot. Roles are assigned only by the server. */
public record UserAccount(String uid, String email, String name, String role, ApprovalStatus status) {
 public boolean isAdmin() { return "ADMIN".equals(role); }
 public void requireApproved() {
  if (status != ApprovalStatus.APPROVED)
   throw new edu.gmu.campusly.exception.CampusException(403, "Account approval is " + status);
 }
}

