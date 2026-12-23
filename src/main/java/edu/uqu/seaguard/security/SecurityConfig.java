package edu.uqu.seaguard.security;
import edu.uqu.seaguard.repository.UserRepository;
import edu.uqu.seaguard.service.AccountService;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfException;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmail(AccountService.email(email)).map(u -> User.withUsername(u.email).password(u.passwordHash).roles(u.role.name()).build()).orElseThrow(()->new UsernameNotFoundException("Invalid credentials"));
    }
    @Bean SecurityFilterChain security(HttpSecurity http,ObjectMapper mapper) throws Exception {
        http.authorizeHttpRequests(a->a.requestMatchers("/","/login","/register","/css/**","/js/**","/error").permitAll()
            .requestMatchers("/owner/**").hasRole("OWNER").requestMatchers("/passenger/**").hasRole("PASSENGER")
            .requestMatchers("/officer/**").hasRole("OFFICER").anyRequest().authenticated())
            .formLogin(f->f.loginPage("/login").usernameParameter("email").defaultSuccessUrl("/dashboard",true).permitAll())
            .logout(l->l.logoutSuccessUrl("/login?logout"))
            .exceptionHandling(e->e.accessDeniedHandler((request,response,ex)->{
                if(request.getRequestURI().startsWith("/api/")) {
                    response.setStatus(403); response.setContentType("application/json");
                    mapper.writeValue(response.getOutputStream(),Map.of("timestamp",Instant.now(),"status",403,"error","FORBIDDEN","message","Access denied.","path",request.getRequestURI()));
                } else response.sendError(403);
            }).defaultAuthenticationEntryPointFor((request,response,ex)->{
                response.setStatus(401); response.setContentType("application/json");
                mapper.writeValue(response.getOutputStream(),Map.of("timestamp",Instant.now(),"status",401,"error","UNAUTHORIZED","message","Sign in first.","path",request.getRequestURI()));
            }, new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/api/**")));
        return http.build();
    }
}
