package vn.lien.workers;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="pay_settings") public class PaySettings {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public BigDecimal standardDays=new BigDecimal("26");
 public BigDecimal overtimeFactor=new BigDecimal("1.5");
}
