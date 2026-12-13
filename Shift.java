package vn.lien.workers;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="shifts") public class Shift {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String name; public LocalTime startTime; public LocalTime endTime;
 public BigDecimal coefficient;
}
