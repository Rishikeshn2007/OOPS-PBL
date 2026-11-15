package edu.gmu.campusly.model;
/** A request owns a booking proposal; approval creates the actual reservation. */
public record ResourceRequest(String id, String userId, String email, String resourceId,
 String date, Integer start, Integer end, String purpose, ApprovalStatus status,
 String createdAt, String reviewedAt, String reviewedBy, String reviewNote, String bookingId) {}

