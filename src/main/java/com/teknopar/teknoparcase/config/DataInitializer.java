package com.teknopar.teknoparcase.config;

import com.teknopar.teknoparcase.model.Profession;
import com.teknopar.teknoparcase.model.Role;
import com.teknopar.teknoparcase.model.User;
import com.teknopar.teknoparcase.model.ERole;
import com.teknopar.teknoparcase.repository.ProfessionRepository;
import com.teknopar.teknoparcase.repository.RoleRepository;
import com.teknopar.teknoparcase.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProfessionRepository professionRepository;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder, ProfessionRepository professionRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.professionRepository = professionRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.findByName(ERole.ROLE_USER).isEmpty()) {
            roleRepository.save(new Role(ERole.ROLE_USER));
        }
        if (roleRepository.findByName(ERole.ROLE_MODERATOR).isEmpty()) {
            roleRepository.save(new Role(ERole.ROLE_MODERATOR));
        }
        if (roleRepository.findByName(ERole.ROLE_ADMIN).isEmpty()) {
            roleRepository.save(new Role(ERole.ROLE_ADMIN));
        }

        if (!professionRepository.existsByName("Mühendis")){
            professionRepository.save(new Profession("Mühendis"));
            professionRepository.save(new Profession("Öğretmen"));
            professionRepository.save(new Profession("Doktor"));
            professionRepository.save(new Profession("Danışman"));
        }

        if (userRepository.findByUsername("admin").isEmpty()) {
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Hata: ROLE_ADMIN bulunamadı."));

            User adminUser = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123")).firstName("admin").lastName("admin")
                    .nationalId("12345678910").email("admin@ex.com")
                    .phoneNumber("05300000000").createdAt(OffsetDateTime.now()).updatedAt(OffsetDateTime.now())
                    .roles(Set.of(adminRole))
                    .build();

            userRepository.save(adminUser);
            System.out.println("Varsayılan admin kullanıcısı oluşturuldu.");
        }
    }
}
