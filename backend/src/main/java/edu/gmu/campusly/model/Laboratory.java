package edu.gmu.campusly.model;
public class Laboratory extends Resource {
 public Laboratory() { super(); }
 @Override public String summary() { return "Practical laboratory: " + getName(); }
}
