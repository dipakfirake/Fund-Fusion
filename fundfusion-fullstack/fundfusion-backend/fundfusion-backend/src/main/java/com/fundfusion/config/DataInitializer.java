package com.fundfusion.config;

import com.fundfusion.entities.Role;
import com.fundfusion.entities.User;
import com.fundfusion.entities.Investment;
import com.fundfusion.entities.InvestmentPlan;
import com.fundfusion.entities.Project;
import com.fundfusion.repository.RoleRepository;
import com.fundfusion.repository.UserRepository;
import com.fundfusion.repository.InvestmentPlanRepository;
import com.fundfusion.repository.InvestmentRepository;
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
    private final InvestmentRepository investmentRepository;
    private final ProjectRepository projectRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository, 
                          InvestmentPlanRepository investmentPlanRepository,
                          InvestmentRepository investmentRepository,
                          ProjectRepository projectRepository,
                          PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.investmentPlanRepository = investmentPlanRepository;
        this.investmentRepository = investmentRepository;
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

        // ensure seeded demo Maharashtrian investor accounts exist
        String[][] demoUsers = {
                {"aarav.deshmukh@fundfusion.com", "Aarav Deshmukh"},
                {"priya.sawant@fundfusion.com", "Priya Sawant"},
                {"omkar.chavan@fundfusion.com", "Omkar Chavan"},
                {"neha.gokhale@fundfusion.com", "Neha Gokhale"}
        };
        for (String[] entry : demoUsers) {
            if (userRepository.findByEmail(entry[0]).isEmpty()) {
                User demoUser = User.builder()
                        .email(entry[0])
                        .name(entry[1])
                        .password(passwordEncoder.encode("User@123"))
                        .build();
                demoUser.getRoles().add(userRole);
                userRepository.save(demoUser);
            }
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

        // Seed sample investments so User & Admin dashboards are populated
        if (investmentRepository.count() == 0) {
            User aarav = userRepository.findByEmail("aarav.deshmukh@fundfusion.com").orElse(null);
            User priya = userRepository.findByEmail("priya.sawant@fundfusion.com").orElse(null);
            var projects = projectRepository.findAll();
            var plans = investmentPlanRepository.findAll();
            if (aarav != null && priya != null && projects.size() >= 2 && plans.size() >= 2) {
                Project p1 = projects.get(0);
                Project p2 = projects.get(1);
                InvestmentPlan plan1 = plans.get(0);
                InvestmentPlan plan2 = plans.get(1);

                LocalDateTime now = LocalDateTime.now();
                double amt1 = 15000.0;
                double total1 = amt1 * Math.pow(1 + plan1.getReturnPercentagePerAnnum() / 100.0, plan1.getDurationYears());
                investmentRepository.save(Investment.builder()
                        .investor(aarav)
                        .project(p1)
                        .plan(plan1)
                        .investedAmount(amt1)
                        .annualReturnPercentage(plan1.getReturnPercentagePerAnnum())
                        .investmentDurationYears(plan1.getDurationYears())
                        .investmentDate(now.minusDays(45))
                        .maturityDate(now.minusDays(45).plusYears(plan1.getDurationYears()))
                        .totalReturnAmount(total1)
                        .currentValue(amt1 * 1.03)
                        .status("ACTIVE")
                        .build());

                double amt2 = 25000.0;
                double total2 = amt2 * Math.pow(1 + plan2.getReturnPercentagePerAnnum() / 100.0, plan2.getDurationYears());
                investmentRepository.save(Investment.builder()
                        .investor(aarav)
                        .project(p2)
                        .plan(plan2)
                        .investedAmount(amt2)
                        .annualReturnPercentage(plan2.getReturnPercentagePerAnnum())
                        .investmentDurationYears(plan2.getDurationYears())
                        .investmentDate(now.minusDays(20))
                        .maturityDate(now.minusDays(20).plusYears(plan2.getDurationYears()))
                        .totalReturnAmount(total2)
                        .currentValue(amt2 * 1.02)
                        .status("ACTIVE")
                        .build());

                double amt3 = 20000.0;
                double total3 = amt3 * Math.pow(1 + plan2.getReturnPercentagePerAnnum() / 100.0, plan2.getDurationYears());
                investmentRepository.save(Investment.builder()
                        .investor(priya)
                        .project(p1)
                        .plan(plan2)
                        .investedAmount(amt3)
                        .annualReturnPercentage(plan2.getReturnPercentagePerAnnum())
                        .investmentDurationYears(plan2.getDurationYears())
                        .investmentDate(now.minusDays(10))
                        .maturityDate(now.minusDays(10).plusYears(plan2.getDurationYears()))
                        .totalReturnAmount(total3)
                        .currentValue(amt3 * 1.01)
                        .status("ACTIVE")
                        .build());

                p1.setRaisedAmount((p1.getRaisedAmount() == null ? 0.0 : p1.getRaisedAmount()) + amt1 + amt3);
                p1.setSoldShares((p1.getSoldShares() == null ? 0L : p1.getSoldShares()) + (long) ((amt1 + amt3) / 10));
                projectRepository.save(p1);

                p2.setRaisedAmount((p2.getRaisedAmount() == null ? 0.0 : p2.getRaisedAmount()) + amt2);
                p2.setSoldShares((p2.getSoldShares() == null ? 0L : p2.getSoldShares()) + (long) (amt2 / 10));
                projectRepository.save(p2);
            }
        }
    }
}
