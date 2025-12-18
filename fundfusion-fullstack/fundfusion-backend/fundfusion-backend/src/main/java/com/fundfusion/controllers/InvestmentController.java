package com.fundfusion.controllers;

import com.fundfusion.dto.*;
import com.fundfusion.entities.User;
import com.fundfusion.repository.UserRepository;
import com.fundfusion.service.InvestmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/investments")
@CrossOrigin(origins = "http://localhost:3000")
public class InvestmentController {

    private final InvestmentService investmentService;
    private final UserRepository userRepository;

    public InvestmentController(InvestmentService investmentService, UserRepository userRepository) {
        this.investmentService = investmentService;
        this.userRepository = userRepository;
    }

    /**
     * Create a new investment
     * POST /api/investments/invest
     */
    @PostMapping("/invest")
    public ResponseEntity<?> createInvestment(@RequestBody CreateInvestmentRequest request, 
                                              Authentication auth) {
        try {
            if (auth == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
            }
            String email = auth.getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            InvestmentResponse investment = investmentService.createInvestment(user.getId(), request);
            return ResponseEntity.status(HttpStatus.CREATED).body(investment);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all investments for the current user
     * GET /api/investments/my-investments
     */
    @GetMapping("/my-investments")
    public ResponseEntity<?> getMyInvestments(Authentication auth) {
        try {
            if (auth == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
            }
            String email = auth.getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<InvestmentResponse> investments = investmentService.getUserInvestments(user.getId());
            return ResponseEntity.ok(investments);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get user dashboard with investment summary
     * GET /api/investments/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<?> getUserDashboard(Authentication auth) {
        try {
            if (auth == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
            }
            String email = auth.getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            UserDashboardResponse dashboard = investmentService.getUserDashboard(user.getId());
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get investment plans
     * GET /api/investments/plans
     */
    @GetMapping("/plans")
    public ResponseEntity<?> getInvestmentPlans() {
        try {
            List<InvestmentPlanResponse> plans = investmentService.getAllInvestmentPlans();
            return ResponseEntity.ok(plans);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Admin: Create investment plan
     * POST /api/investments/plans (Admin only)
     */
    @PostMapping("/plans")
    public ResponseEntity<?> createInvestmentPlan(@RequestBody InvestmentPlanResponse planResponse,
                                                   Authentication auth) {
        try {
            if (auth == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
            }
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
            if (!isAdmin) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden: admin only"));
            }

            InvestmentPlanResponse createdPlan = investmentService.createInvestmentPlan(planResponse);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPlan);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get investments for a specific project (Admin)
     * GET /api/investments/project/{projectId}
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getProjectInvestments(@PathVariable Long projectId) {
        try {
            List<InvestmentResponse> investments = investmentService.getProjectInvestments(projectId);
            return ResponseEntity.ok(investments);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
