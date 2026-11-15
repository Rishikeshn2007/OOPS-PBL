package edu.gmu.campusly.model;
public class Resource extends BaseEntity implements Bookable {
 private String name;
 private String type;
 private String building;
 private Integer capacity;
 private String status;
 public Resource() {}
 public Resource(String id) { super(id); }
 public String getName() { return name; }
 public void setName(String name) { this.name=name; }
 public String getType() { return type; }
 public void setType(String type) { this.type=type; }
 public String getBuilding() { return building; }
 public void setBuilding(String building) { this.building=building; }
 public Integer getCapacity() { return capacity; }
 public void setCapacity(Integer capacity) { this.capacity=capacity; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status=status; }
 @Override public String summary() { return "Resource: " + getName(); }
 @Override public boolean canBook() { return "Available".equals(status); }
}
