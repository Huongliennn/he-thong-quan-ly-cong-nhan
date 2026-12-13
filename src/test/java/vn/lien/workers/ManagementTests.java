package vn.lien.workers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:lientest;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc @ActiveProfiles("demo")
class ManagementTests {
 @Autowired MockMvc mvc; @Autowired WorkerRepository workers; @Autowired DepartmentRepository departments;
 @Test void loginProtection()throws Exception {mvc.perform(get("/workers")).andExpect(status().is3xxRedirection());mvc.perform(get("/login")).andExpect(status().isOk());}
 @Test @WithMockUser(username="nhansu",roles="HR") void completeWorkflow()throws Exception {
  mvc.perform(get("/")).andExpect(status().isOk());
  mvc.perform(post("/departments/save").with(csrf()).param("code","SX01").param("name","Sản xuất")).andExpect(redirectedUrl("/departments"));
  Long d=departments.findAll().get(0).getId();
  mvc.perform(post("/departments/save").with(csrf()).param("code","SX01").param("name","Trùng")).andExpect(model().attributeHasFieldErrors("department","code"));
  mvc.perform(post("/workers/save").with(csrf()).param("code","CN01").param("name","Nguyễn Thị An").param("birthday","2000-01-01").param("gender","Nữ").param("phone","0901234567").param("joined","2025-01-01").param("department",d.toString())).andExpect(redirectedUrl("/workers"));
  Long w=workers.findAll().get(0).getId();
  for(String path:new String[]{"/workers","/departments","/workers/new","/departments/new","/workers/"+w+"/edit","/departments/"+d+"/edit"})mvc.perform(get(path)).andExpect(status().isOk());
  mvc.perform(get("/workers").param("q","Không tồn tại")).andExpect(model().attribute("items",org.hamcrest.Matchers.empty()));
  mvc.perform(post("/departments/"+d+"/delete").with(csrf())).andExpect(flash().attributeExists("error"));assertThat(departments.count()).isEqualTo(1);
  mvc.perform(post("/workers/save").with(csrf()).param("id",w.toString()).param("code","CN01").param("name","Tên mới").param("birthday","2000-01-01").param("gender","Nữ").param("phone","0901234567").param("joined","2025-01-01").param("department",d.toString())).andExpect(redirectedUrl("/workers"));
  assertThat(workers.findById(w).orElseThrow().getName()).isEqualTo("Tên mới");
  mvc.perform(post("/workers/"+w+"/delete")).andExpect(status().isForbidden());
  mvc.perform(post("/workers/"+w+"/delete").with(csrf())).andExpect(status().is3xxRedirection());
  mvc.perform(post("/departments/"+d+"/delete").with(csrf())).andExpect(status().is3xxRedirection());
  assertThat(workers.count()).isZero();assertThat(departments.count()).isZero();
 }
}
