package vn.lien.workers;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="work_requests") public class WorkRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Worker worker;
 public String type; public LocalDate startDate; public LocalDate endDate;
 @Column(length=1500) public String reason;
 public String status="PENDING";
 public String reviewedBy; public String response;
 public LocalDateTime createdAt=LocalDateTime.now();
}
