package vn.lien.workers;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration class AccountBootstrap {
 @Bean CommandLineRunner admin(AccountRepository repo,PasswordEncoder encoder,@Value("${app.admin.username}") String username,@Value("${app.admin.password}") String password,WorkerRepository workers){return args->{for(Worker w:workers.findAll()){if(w.workerType==null)w.workerType="OFFICIAL";if(w.position==null)w.position="Công nhân";if(w.employmentStatus==null)w.employmentStatus="ACTIVE";if(w.baseSalary==null)w.baseSalary=java.math.BigDecimal.ZERO;if(w.hourlyRate==null)w.hourlyRate=java.math.BigDecimal.ZERO;if(w.productRate==null)w.productRate=java.math.BigDecimal.ZERO;if(w.allowance==null)w.allowance=java.math.BigDecimal.ZERO;if(w.allowanceFactor==null)w.allowanceFactor=java.math.BigDecimal.ZERO;if(w.kpiBonus==null)w.kpiBonus=java.math.BigDecimal.ZERO;workers.save(w);}if(repo.findByUsername(username).isEmpty()){Account a=new Account();a.username=username;a.password=encoder.encode(password);a.role="HR";repo.save(a);}};}
}
