package edu.gmu.campusly.model;
public class Booking extends BaseEntity {
 private String resourceId;
 private String date;
 private Integer start;
 private Integer end;
 private String purpose;
 private String bookedBy;
 public Booking() {}
 public Booking(String id) { super(id); }
 public String getResourceId() { return resourceId; }
 public void setResourceId(String resourceId) { this.resourceId=resourceId; }
 public String getDate() { return date; }
 public void setDate(String date) { this.date=date; }
 public Integer getStart() { return start; }
 public void setStart(Integer start) { this.start=start; }
 public Integer getEnd() { return end; }
 public void setEnd(Integer end) { this.end=end; }
 public String getPurpose() { return purpose; }
 public void setPurpose(String purpose) { this.purpose=purpose; }
 public String getBookedBy() { return bookedBy; }
 public void setBookedBy(String bookedBy) { this.bookedBy=bookedBy; }
 @Override public String summary() { return "Booking: " + getPurpose(); }
}
