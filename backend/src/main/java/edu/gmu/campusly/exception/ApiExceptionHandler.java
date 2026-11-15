package edu.gmu.campusly.exception;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataAccessException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(CampusException.class) public ResponseEntity<?> campus(CampusException e){return ResponseEntity.status(e.getStatus()).body(Map.of("message",e.getMessage()));}
 @ExceptionHandler(DataAccessException.class) public ResponseEntity<?> database(DataAccessException e){return ResponseEntity.status(409).body(Map.of("message","Database conflict: duplicate identifier, assigned record, unavailable resource or overlapping booking. Refresh and retry."));}
 @ExceptionHandler({HttpMessageNotReadableException.class,IllegalArgumentException.class}) public ResponseEntity<?> invalid(Exception e){return ResponseEntity.badRequest().body(Map.of("message","Invalid request fields or values"));}
}
