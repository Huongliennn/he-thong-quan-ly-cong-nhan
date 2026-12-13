package vn.lien.workers;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
@Entity public class Worker {
 public String workerType="OFFICIAL";
 public String position="Công nhân";
 public String employmentStatus="ACTIVE";
 public java.time.LocalDate contractStart;
 public java.time.LocalDate contractEnd;
 public java.math.BigDecimal baseSalary=java.math.BigDecimal.ZERO;
 public java.math.BigDecimal hourlyRate=java.math.BigDecimal.ZERO;
 public java.math.BigDecimal productRate=java.math.BigDecimal.ZERO;
 public java.math.BigDecimal allowance=java.math.BigDecimal.ZERO;
 public java.math.BigDecimal allowanceFactor=java.math.BigDecimal.ZERO;
 public java.math.BigDecimal kpiBonus=java.math.BigDecimal.ZERO;
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank(message="Vui lòng nhập mã công nhân") @Size(max=20) @Column(nullable=false,unique=true,length=20) private String code;
 @NotBlank(message="Vui lòng nhập họ tên") @Size(max=100) @Column(nullable=false,length=100) private String name;
 @NotNull(message="Vui lòng nhập ngày sinh") @Past(message="Ngày sinh phải trước hôm nay") @DateTimeFormat(pattern="yyyy-MM-dd") private LocalDate birthday;
 @NotBlank @Pattern(regexp="Nam|Nữ|Khác") private String gender="Nam";
 @NotBlank(message="Vui lòng nhập số điện thoại") @Pattern(regexp="[0-9+(). -]{9,20}",message="Số điện thoại không hợp lệ") private String phone;
 @Size(max=255) private String address;
 @NotNull(message="Vui lòng chọn phòng ban") @ManyToOne(fetch=FetchType.EAGER,optional=false) private Department department;
 @NotNull(message="Vui lòng nhập ngày vào làm") @DateTimeFormat(pattern="yyyy-MM-dd") private LocalDate joined;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCode(){return code;} public void setCode(String v){code=v==null?null:v.trim();}
 public String getName(){return name;} public void setName(String v){name=v==null?null:v.trim();}
 public LocalDate getBirthday(){return birthday;} public void setBirthday(LocalDate v){birthday=v;}
 public String getGender(){return gender;} public void setGender(String v){gender=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public Department getDepartment(){return department;} public void setDepartment(Department v){department=v;}
 public LocalDate getJoined(){return joined;} public void setJoined(LocalDate v){joined=v;}
}
