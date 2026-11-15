package edu.gmu.campusly.repository;
import edu.gmu.campusly.model.BaseEntity;
import java.util.*;
public interface CrudRepository<T extends BaseEntity> {
 List<T> findAll();
 Optional<T> findById(String id);
 T save(T entity);
 boolean delete(String id);
}
