package vn.lien.workers;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="payrolls",uniqueConstraints=@UniqueConstraint(columnNames={"worker_id","period"})) public class Payroll {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Worker worker;
 public String period;
 public BigDecimal baseSalary; public BigDecimal days; public BigDecimal hours; public BigDecimal overtimeHours;
 public int products; public BigDecimal regularPay; public BigDecimal overtimePay;
 public BigDecimal allowance; public BigDecimal bonus; public BigDecimal deduction; public BigDecimal total;
 public String workerType; public boolean finalized; public String finalizedBy;
 public LocalDateTime createdAt=LocalDateTime.now();
}
