package edu.uqu.seaguard.service;
import edu.uqu.seaguard.dto.Registration;
import edu.uqu.seaguard.entity.User;
import edu.uqu.seaguard.exception.DomainException;
import edu.uqu.seaguard.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.Locale;
@Service
public class AccountService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AccountService(UserRepository users, PasswordEncoder encoder) { this.users=users; this.encoder=encoder; }
    public static String email(String value) { return value.strip().toLowerCase(Locale.ROOT); }
    public User current(String login) { return users.findByEmail(email(login)).orElseThrow(DomainException::forbidden); }
    @Transactional public User register(Registration form) {
        if (form.role()==null || form.role()==User.Role.OFFICER) throw DomainException.bad("Select Owner or Passenger.");
        String email=email(form.email());
        if(users.existsByEmail(email)||users.existsByNationalId(form.nationalId())) throw DomainException.bad("An account with those details already exists.");
        if(form.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw DomainException.bad("Password exceeds the supported length.");
        User u=new User(); u.fullName=form.fullName().strip(); u.email=email; u.phone=form.phone(); u.nationalId=form.nationalId();
        u.passwordHash=encoder.encode(form.password()); u.role=form.role(); u.createdAt=LocalDateTime.now(ZoneId.of("Asia/Riyadh"));
        return users.save(u);
    }
}
