package edu.gmu.campusly.model;
public class Activity extends BaseEntity {
 private String title;
 private String category;
 private String date;
 private String venue;
 private String organizer;
 private String status;
 public Activity() {}
 public Activity(String id) { super(id); }
 public String getTitle() { return title; }
 public void setTitle(String title) { this.title=title; }
 public String getCategory() { return category; }
 public void setCategory(String category) { this.category=category; }
 public String getDate() { return date; }
 public void setDate(String date) { this.date=date; }
 public String getVenue() { return venue; }
 public void setVenue(String venue) { this.venue=venue; }
 public String getOrganizer() { return organizer; }
 public void setOrganizer(String organizer) { this.organizer=organizer; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status=status; }
 @Override public String summary() { return "Activity: " + getTitle(); }
}
