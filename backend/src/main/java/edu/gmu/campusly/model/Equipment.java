package edu.gmu.campusly.model;
public class Equipment extends Resource {
 public Equipment() { super(); }
 @Override public String summary() { return "Shared equipment: " + getName(); }
}
