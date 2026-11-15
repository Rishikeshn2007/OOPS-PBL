package edu.gmu.campusly.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.gmu.campusly.exception.CampusException;
import org.springframework.stereotype.Service;
import jakarta.annotation.PreDestroy;
import java.nio.file.*;
import java.util.concurrent.*;
@Service
public class ExportService {
 private final CampusService campus;private final ObjectMapper mapper;
 private final ExecutorService worker=Executors.newSingleThreadExecutor(r->new Thread(r,"campusly-export"));
 public ExportService(CampusService campus,ObjectMapper mapper) {this.campus=campus;this.mapper=mapper;}
 public byte[] export() {
  var snapshot=campus.snapshot();
  try { return worker.submit(()->{
   Path dir=Path.of("exports");Files.createDirectories(dir);
   Path file=Files.createTempFile(dir,"campusly-",".json");
   try { mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(),snapshot);return Files.readAllBytes(file); }
   finally {Files.deleteIfExists(file);}
  }).get(30,TimeUnit.SECONDS); }
  catch(InterruptedException e) {Thread.currentThread().interrupt();throw new CampusException(503,"Export interrupted");}
  catch(Exception e) {throw new CampusException(503,"Export failed");}
 }
 @PreDestroy public void close() {worker.shutdown();}
}
