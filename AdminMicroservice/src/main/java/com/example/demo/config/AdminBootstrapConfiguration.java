package com.example.demo.config;

import com.example.demo.entity.AdminModel;
import com.example.demo.repository.AdminRepository;
import com.example.demo.service.AdminService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminBootstrapConfiguration {

    @Bean
    public CommandLineRunner seedDefaultAdmin(
            AdminRepository adminRepository,
            AdminService adminService,
            @Value("${admin.bootstrap.email:admin@loanportal.com}") String email,
            @Value("${admin.bootstrap.password:Admin@123}") String password) {
        return args -> {
            if (adminRepository.count() != 0) {
                return;
            }

            AdminModel admin = new AdminModel();
            admin.setFirstName("Loan Portal");
            admin.setLastName("Administrator");
            admin.setEmail(email);
            admin.setPassword(password);
            admin.setRole("ADMIN");
            admin.setIsActive(true);
            adminService.createAdmin(admin);
        };
    }
}
