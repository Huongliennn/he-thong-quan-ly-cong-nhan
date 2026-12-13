package vn.lien.workers;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration public class SecurityConfig {
 @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService users(AccountRepository accounts){return name->{Account a=accounts.findByUsername(name).orElseThrow(()->new UsernameNotFoundException("Không tìm thấy tài khoản"));return User.withUsername(a.username).password(a.password).roles(a.role).disabled(!a.enabled).build();};}
 @Bean SecurityFilterChain security(HttpSecurity h,AccountRepository accounts)throws Exception{return h.addFilterAfter(new AccountSessionFilter(accounts),org.springframework.security.web.context.SecurityContextHolderFilter.class).authorizeHttpRequests(a->a.requestMatchers("/login","/style.css","/error").permitAll().requestMatchers("/portal/**").hasAnyRole("HR","MANAGER","WORKER").anyRequest().hasRole("HR")).formLogin(f->f.loginPage("/login").defaultSuccessUrl("/portal",true).permitAll()).logout(l->l.logoutSuccessUrl("/login?logout")).build();}
}
