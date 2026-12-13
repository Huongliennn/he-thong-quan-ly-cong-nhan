package vn.lien.workers;
import java.math.*;import java.time.*;
import org.springframework.context.annotation.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration @Profile("demo") @ConditionalOnProperty(name="app.seed-demo",havingValue="true")
class DemoBootstrap {
 @Bean CommandLineRunner demoAccounts(WorkerRepository workers,DepartmentRepository departments,AccountRepository accounts,ShiftRepository shifts,PasswordEncoder encoder){return args->{
 if(accounts.findByUsername("congnhan").isPresent())return;
 Department d=new Department();d.setCode("DEMO-SX");d.setName("Xưởng sản xuất mẫu");d.setDescription("Dữ liệu minh họa");d=departments.save(d);
 Worker employee=person("DEMO-CN","Nguyễn An (mẫu)",d);employee=workers.save(employee);
 Worker manager=person("DEMO-QD","Trần Bình (mẫu)",d);manager.workerType="MANAGER";manager.position="Quản đốc";manager=workers.save(manager);
 Account emp=new Account();emp.username="congnhan";emp.password=encoder.encode("Demo@12345");emp.role="WORKER";emp.worker=employee;accounts.save(emp);
 Account boss=new Account();boss.username="quandoc";boss.password=encoder.encode("Demo@12345");boss.role="MANAGER";boss.worker=manager;boss.department=d;accounts.save(boss);
 for(String[] times:new String[][]{{"Ca sáng","06:00","14:00"},{"Ca chiều","14:00","22:00"},{"Ca đêm","22:00","06:00"}}){Shift s=new Shift();s.name=times[0];s.startTime=LocalTime.parse(times[1]);s.endTime=LocalTime.parse(times[2]);s.coefficient=BigDecimal.ONE;shifts.save(s);}
 };}
 static Worker person(String code,String name,Department department){Worker w=new Worker();w.setCode(code);w.setName(name);w.setBirthday(LocalDate.of(2000,1,1));w.setPhone("0901234567");w.setAddress("Hà Nội (mẫu)");w.setJoined(LocalDate.now());w.setDepartment(department);w.baseSalary=new BigDecimal("7800000");w.hourlyRate=new BigDecimal("30000");w.productRate=new BigDecimal("5000");w.contractStart=LocalDate.now();w.contractEnd=LocalDate.now().plusYears(1);return w;}
}
