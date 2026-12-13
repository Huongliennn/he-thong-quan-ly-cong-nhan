package vn.lien.workers;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="attendances") public class Attendance {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @OneToOne(optional=false) @JoinColumn(unique=true) public Assignment assignment;
 public String status; public BigDecimal hours; public BigDecimal overtime; public int products;
 public String note;
}
