package com.fundfusion.config;

import com.fundfusion.entities.Role;
import com.fundfusion.entities.User;
import com.fundfusion.entities.InvestmentPlan;
import com.fundfusion.entities.Project;
import com.fundfusion.repository.RoleRepository;
import com.fundfusion.repository.UserRepository;
import com.fundfusion.repository.InvestmentPlanRepository;
import com.fundfusion.repository.ProjectRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final InvestmentPlanRepository investmentPlanRepository;
    private final ProjectRepository projectRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository, 
                          InvestmentPlanRepository investmentPlanRepository,
                          ProjectRepository projectRepository,
                          PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.investmentPlanRepository = investmentPlanRepository;
        this.projectRepository = projectRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // ensure roles exist
        Role userRole = roleRepository.findByName("ROLE_USER").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));

        // ensure there is an admin account for the known admin email
        String adminEmail = "admin@gmail.com";
        userRepository.findByEmail(adminEmail).ifPresentOrElse(u -> {
            boolean changed = false;
            if(!u.getRoles().contains(adminRole)) { u.getRoles().add(adminRole); changed = true; }
            // remove ROLE_USER if present (admin should only have ROLE_ADMIN)
            if(u.getRoles().contains(userRole)) { u.getRoles().remove(userRole); changed = true; }
            if(changed) userRepository.save(u);
        }, () -> {
            User admin = User.builder()
                    .email(adminEmail)
                    .name("Rajesh Kulkarni")
                    .password(passwordEncoder.encode("Admin@123"))
                    .build();
            admin.getRoles().add(adminRole);
            userRepository.save(admin);
        });

        // ensure there is a seeded demo user account
        String demoUserEmail = "aarav.deshmukh@fundfusion.com";
        if (userRepository.findByEmail(demoUserEmail).isEmpty()) {
            User demoUser = User.builder()
                    .email(demoUserEmail)
                    .name("Aarav Deshmukh")
                    .password(passwordEncoder.encode("User@123"))
                    .build();
            demoUser.getRoles().add(userRole);
            userRepository.save(demoUser);
        }

        // Create investment plans if they don't exist
        if(investmentPlanRepository.count() == 0) {
            investmentPlanRepository.save(InvestmentPlan.builder()
                    .planName("7% - 1 Year")
                    .durationYears(1)
                    .returnPercentagePerAnnum(7.0)
                    .description("Earn 7% annual returns in 1 year")
                    .isActive(true)
                    .build());

            investmentPlanRepository.save(InvestmentPlan.builder()
                    .planName("9% - 3 Years")
                    .durationYears(3)
                    .returnPercentagePerAnnum(9.0)
                    .description("Earn 9% annual returns over 3 years")
                    .isActive(true)
                    .build());

            investmentPlanRepository.save(InvestmentPlan.builder()
                    .planName("12% - 5 Years")
                    .durationYears(5)
                    .returnPercentagePerAnnum(12.0)
                    .description("Earn 12% annual returns over 5 years")
                    .isActive(true)
                    .build());
        }

        // Create sample investment opportunities (projects) created by admin
        if(projectRepository.count() == 0) {
            User admin = userRepository.findByEmail(adminEmail).orElse(null);
            if(admin != null) {
                // Tech Startup Fund
                projectRepository.save(Project.builder()
                        .title("Tech Startup Fund")
                        .description("Invest in emerging technology startups. Share in their success and growth potential.")
                        .targetAmount(100000.0)
                        .raisedAmount(0.0)
                        .createdAt(LocalDateTime.now())
                        .owner(admin)
                        .isInvestmentOpportunity(true)
                        .profitPercentagePerAnnum(10.0)
                        .totalShares(10000L)
                        .soldShares(0L)
                        .sharePrice(10.0)
                        .build());

                // Real Estate Investment Fund
                projectRepository.save(Project.builder()
                        .title("Real Estate Investment Fund")
                        .description("Premium real estate projects with guaranteed returns. Low risk, steady income.")
                        .targetAmount(500000.0)
                        .raisedAmount(0.0)
                        .createdAt(LocalDateTime.now())
                        .owner(admin)
                        .isInvestmentOpportunity(true)
                        .profitPercentagePerAnnum(8.5)
                        .totalShares(50000L)
                        .soldShares(0L)
                        .sharePrice(10.0)
                        .build());

                // Green Energy Project
                projectRepository.save(Project.builder()
                        .title("Green Energy Project")
                        .description("Solar and renewable energy projects. Invest in sustainable future and earn steady returns.")
                        .targetAmount(250000.0)
                        .raisedAmount(0.0)
                        .createdAt(LocalDateTime.now())
                        .owner(admin)
                        .isInvestmentOpportunity(true)
                        .profitPercentagePerAnnum(11.0)
                        .totalShares(25000L)
                        .soldShares(0L)
                        .sharePrice(10.0)
                        .build());
            }
        }
    }
}
