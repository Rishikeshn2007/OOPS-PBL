package edu.gmu.campusly.model;
/** Common identity. Subclasses supply their own summary through dynamic dispatch. */
public abstract class BaseEntity {
 private String id;
 public BaseEntity() {}
 public BaseEntity(String id) { this.id=id; }
 public String getId() { return id; }
 public void setId(String id) { this.id=id; }
 public abstract String summary();
}
