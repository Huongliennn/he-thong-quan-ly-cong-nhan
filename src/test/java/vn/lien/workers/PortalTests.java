package vn.lien.workers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;
import java.time.*;import java.math.*;import java.util.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:portaltest;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc @ActiveProfiles("demo")
class PortalTests {
 @Autowired MockMvc mvc;@Autowired AccountRepository accounts;@Autowired WorkerRepository workers;@Autowired DepartmentRepository departments;@Autowired ShiftRepository shifts;@Autowired AssignmentRepository assignments;@Autowired AttendanceRepository attendances;@Autowired WorkRequestRepository requests;@Autowired PayrollRepository payrolls;@Autowired PaySettingsRepository settings;@Autowired org.springframework.security.crypto.password.PasswordEncoder encoder;@Autowired PortalService s;
 Worker worker(String code,Department d){Worker w=new Worker();w.setCode(code);w.setName(code);w.setBirthday(LocalDate.of(2000,1,1));w.setPhone("0901234567");w.setJoined(LocalDate.now());w.setDepartment(d);w.baseSalary=new BigDecimal("2600000");w.allowance=new BigDecimal("10000");return workers.save(w);}
 Account account(String name,String role,Worker w,Department d){Account a=new Account();a.username=name;a.password=encoder.encode("Test@12345");a.role=role;a.worker=w;a.department=d;return accounts.save(a);}
 @Test void fullWorkflowAndIsolation()throws Exception{
  Department d=new Department();d.setCode("PORTAL");d.setName("Xưởng một");d=departments.save(d);Department other=new Department();other.setCode("OTHER");other.setName("Xưởng hai");other=departments.save(other);
  Worker w=worker("WORKER1",d),w2=worker("WORKER2",other);Account employee=account("worker1","WORKER",w,null);account("worker2","WORKER",w2,null);account("manager1","MANAGER",null,d);Account hr=accounts.findByUsername("nhansu").orElseThrow();
  String date=LocalDate.now().withDayOfMonth(1).toString(),period=YearMonth.now().toString();
  mvc.perform(post("/login").with(csrf()).param("username","worker1").param("password","Test@12345")).andExpect(redirectedUrl("/portal"));
  mvc.perform(get("/workers").with(user("worker1").roles("WORKER"))).andExpect(status().isForbidden());
  mvc.perform(post("/portal/action/shift").with(user("worker1").roles("WORKER")).with(csrf()).param("name","Ca trái phép")).andExpect(status().isForbidden());
  mvc.perform(post("/portal/action/shift").with(user("nhansu").roles("HR")).with(csrf()).param("name","Ca sáng").param("startTime","08:00").param("endTime","16:00").param("coefficient","1")).andExpect(flash().attributeExists("success"));Long shift=shifts.findAll().get(0).id;
  mvc.perform(post("/portal/action/assign").with(user("manager1").roles("MANAGER")).with(csrf()).param("workerId",w2.getId().toString()).param("shiftId",shift.toString()).param("workDate",date)).andExpect(status().isForbidden());
  mvc.perform(post("/portal/action/assign").with(user("manager1").roles("MANAGER")).with(csrf()).param("workerId",w.getId().toString()).param("shiftId",shift.toString()).param("workDate",date)).andExpect(flash().attributeExists("success"));Long assignment=assignments.findAll().get(0).id;
  mvc.perform(post("/portal/action/attendance").with(user("manager1").roles("MANAGER")).with(csrf()).param("assignmentId",assignment.toString()).param("status","PRESENT").param("hours","8").param("overtime","2").param("products","10")).andExpect(flash().attributeExists("success"));
  mvc.perform(post("/portal/action/request").with(user("worker1").roles("WORKER")).with(csrf()).param("type","LEAVE").param("startDate",date).param("endDate",date).param("reason","Việc gia đình")).andExpect(flash().attributeExists("success"));Long request=requests.findAll().get(0).id;
  mvc.perform(post("/portal/action/review").with(user("manager1").roles("MANAGER")).with(csrf()).param("id",request.toString()).param("status","APPROVED").param("response","Đồng ý")).andExpect(flash().attributeExists("success"));assertThat(requests.findById(request).orElseThrow().status).isEqualTo("APPROVED");
  mvc.perform(post("/portal/action/payroll").with(user("nhansu").roles("HR")).with(csrf()).param("workerId",w.getId().toString()).param("period",period).param("bonus","5000").param("deduction","2500").param("finalized","true")).andExpect(flash().attributeExists("success"));Payroll pay=payrolls.findByWorkerIdAndPeriod(w.getId(),period).orElseThrow();assertThat(pay.total).isEqualByComparingTo("150000");
  mvc.perform(post("/portal/action/attendance").with(user("manager1").roles("MANAGER")).with(csrf()).param("assignmentId",assignment.toString())).andExpect(flash().attributeExists("error"));
  mvc.perform(get("/portal/payroll/"+pay.id+"/export").with(user("worker2").roles("WORKER"))).andExpect(status().isForbidden());
  mvc.perform(get("/portal/payroll/"+pay.id+"/export").with(user("worker1").roles("WORKER"))).andExpect(status().isOk());mvc.perform(get("/portal/payroll/"+pay.id+"/excel").with(user("worker1").roles("WORKER"))).andExpect(status().isOk()).andExpect(header().string("Content-Disposition", "attachment; filename=phieu-luong-"+pay.id+".xlsx"));mvc.perform(get("/portal/payroll/"+pay.id+"/print").with(user("worker1").roles("WORKER"))).andExpect(status().isOk());
  for(String tab:List.of("overview","accounts","contracts","shifts","attendance","requests","payroll","profile","reports"))mvc.perform(get("/portal").param("tab",tab).with(user("nhansu").roles("HR"))).andExpect(status().isOk());
  for(String name:List.of("worker1","manager1"))for(String tab:List.of("overview","shifts","attendance","requests","payroll","profile"))mvc.perform(get("/portal").param("tab",tab).with(user(name).roles(name.startsWith("worker")?"WORKER":"MANAGER"))).andExpect(status().isOk());
  mvc.perform(get("/portal").param("tab","accounts").with(user("worker1").roles("WORKER"))).andExpect(status().isForbidden());
  mvc.perform(post("/portal/action/password").with(user("worker1").roles("WORKER")).with(csrf()).param("oldPassword","Test@12345").param("newPassword","Changed@12345")).andExpect(flash().attributeExists("success"));
  mvc.perform(post("/portal/action/toggle").with(user("nhansu").roles("HR")).with(csrf()).param("id",employee.id.toString())).andExpect(flash().attributeExists("success"));mvc.perform(get("/portal").with(user("worker1").roles("WORKER"))).andExpect(status().isForbidden());
 }
 @Test void polymorphicSalary(){Worker w=new Worker();w.baseSalary=new BigDecimal("2600000");w.hourlyRate=new BigDecimal("20000");w.productRate=new BigDecimal("3000");w.kpiBonus=new BigDecimal("100000");PaySettings c=new PaySettings();assertThat(SalaryPolicy.create("OFFICIAL").regular(w,new BigDecimal("13"),BigDecimal.ZERO,0,c)).isEqualByComparingTo("1300000");assertThat(SalaryPolicy.create("TEMPORARY").regular(w,BigDecimal.ZERO,new BigDecimal("8"),0,c)).isEqualByComparingTo("160000");assertThat(SalaryPolicy.create("PRODUCT").regular(w,BigDecimal.ZERO,BigDecimal.ZERO,20,c)).isEqualByComparingTo("60000");assertThat(SalaryPolicy.create("MANAGER").regular(w,BigDecimal.ZERO,BigDecimal.ZERO,0,c)).isEqualByComparingTo("2700000");}
}
