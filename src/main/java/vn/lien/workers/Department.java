package vn.lien.workers;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity public class Department {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank(message="Vui lòng nhập mã phòng ban") @Size(max=20) @Column(nullable=false,unique=true,length=20) private String code;
 @NotBlank(message="Vui lòng nhập tên phòng ban") @Size(max=100) @Column(nullable=false,length=100) private String name;
 @Size(max=255) private String description;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCode(){return code;} public void setCode(String v){code=v==null?null:v.trim();}
 public String getName(){return name;} public void setName(String v){name=v==null?null:v.trim();}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
}
