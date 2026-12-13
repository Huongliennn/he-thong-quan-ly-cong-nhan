package vn.lien.workers;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="assignments",uniqueConstraints=@UniqueConstraint(columnNames={"worker_id","workDate","shift_id"})) public class Assignment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Worker worker;
 @ManyToOne(optional=false) public Shift shift;
 public LocalDate workDate;
}
