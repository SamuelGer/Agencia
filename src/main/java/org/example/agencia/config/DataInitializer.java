package org.example.agencia.config;

import org.example.agencia.model.Roles;
import org.example.agencia.model.User;
import org.example.agencia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner{
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    @Value("${admin.password}")
    private String adminPassword;
    @Autowired
    public DataInitializer(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if(userRepository.findByUsername("admin").isEmpty()){
            User user = new User("admin", passwordEncoder.encode(adminPassword), Roles.ADMIN, "admin123@email.com");
            userRepository.save(user);
        }
    }
}
