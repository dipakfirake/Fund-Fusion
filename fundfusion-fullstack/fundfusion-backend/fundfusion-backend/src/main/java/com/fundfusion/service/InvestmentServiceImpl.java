package com.fundfusion.service;

import com.fundfusion.dto.*;
import com.fundfusion.entities.Investment;
import com.fundfusion.entities.InvestmentPlan;
import com.fundfusion.entities.Project;
import com.fundfusion.entities.User;
import com.fundfusion.repository.InvestmentPlanRepository;
import com.fundfusion.repository.InvestmentRepository;
import com.fundfusion.repository.ProjectRepository;
import com.fundfusion.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InvestmentServiceImpl implements InvestmentService {

	private final InvestmentRepository investmentRepository;
	private final InvestmentPlanRepository investmentPlanRepository;
	private final UserRepository userRepository;
	private final ProjectRepository projectRepository;

	public InvestmentServiceImpl(InvestmentRepository investmentRepository,
			InvestmentPlanRepository investmentPlanRepository, UserRepository userRepository,
			ProjectRepository projectRepository) {
		this.investmentRepository = investmentRepository;
		this.investmentPlanRepository = investmentPlanRepository;
		this.userRepository = userRepository;
		this.projectRepository = projectRepository;
	}

	@Override
	public InvestmentResponse createInvestment(Long userId, CreateInvestmentRequest request) {
		User investor = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		Project project = projectRepository.findById(request.getProjectId())
				.orElseThrow(() -> new RuntimeException("Project not found"));

		InvestmentPlan plan = investmentPlanRepository.findById(request.getPlanId())
				.orElseThrow(() -> new RuntimeException("Investment plan not found"));

		// Validate investment opportunity
		if (!project.getIsInvestmentOpportunity()) {
			throw new RuntimeException("This project is not an investment opportunity");
		}

		LocalDateTime investmentDate = LocalDateTime.now();
		LocalDateTime maturityDate = investmentDate.plusYears(plan.getDurationYears());

		// Calculate returns
		Double totalReturn = calculateReturnAmount(request.getInvestedAmount(), plan.getReturnPercentagePerAnnum(),
				plan.getDurationYears());

		Investment investment = Investment.builder().investor(investor).project(project).plan(plan)
				.investedAmount(request.getInvestedAmount()).annualReturnPercentage(plan.getReturnPercentagePerAnnum())
				.investmentDurationYears(plan.getDurationYears()).investmentDate(investmentDate)
				.maturityDate(maturityDate).totalReturnAmount(totalReturn).currentValue(request.getInvestedAmount())
				.status("ACTIVE").build();

		Investment saved = investmentRepository.save(investment);

		// Update project's raised amount
		project.setRaisedAmount(
				(project.getRaisedAmount() != null ? project.getRaisedAmount() : 0.0) + request.getInvestedAmount());
		projectRepository.save(project);

		return mapToInvestmentResponse(saved);
	}

	@Override
	public List<InvestmentResponse> getUserInvestments(Long userId) {
		return investmentRepository.findByInvestorId(userId).stream().map(this::mapToInvestmentResponse)
				.collect(Collectors.toList());
	}

	@Override
	public List<InvestmentResponse> getProjectInvestments(Long projectId) {
		return investmentRepository.findByProjectId(projectId).stream().map(this::mapToInvestmentResponse)
				.collect(Collectors.toList());
	}

	@Override
	public UserDashboardResponse getUserDashboard(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		List<Investment> userInvestments = investmentRepository.findByInvestorId(userId);

		Double totalInvestedAmount = userInvestments.stream().mapToDouble(Investment::getInvestedAmount).sum();

		Double totalCurrentValue = userInvestments.stream()
				.mapToDouble(inv -> calculateCurrentValue(inv.getInvestedAmount(), inv.getAnnualReturnPercentage(),
						getYearsInvested(inv)))
				.sum();

		Double totalCurrentProfit = totalCurrentValue - totalInvestedAmount;
		Double profitPercentage = totalInvestedAmount > 0 ? (totalCurrentProfit / totalInvestedAmount) * 100 : 0.0;

		List<InvestmentResponse> investmentResponses = userInvestments.stream().map(this::mapToInvestmentResponse)
				.collect(Collectors.toList());

		// Get investment opportunities (projects marked as investment opportunities)
		List<ProjectResponse> recommendedProjects = projectRepository.findAll().stream()
				.filter(Project::getIsInvestmentOpportunity).map(this::mapToProjectResponse)
				.collect(Collectors.toList());
		List<InvestmentPlanResponse> plans = investmentPlanRepository.findByIsActiveTrue().stream()
				.map(this::mapToInvestmentPlanResponse).collect(Collectors.toList());

		return UserDashboardResponse.builder().userId(user.getId()).userName(user.getName()).userEmail(user.getEmail())
				.totalInvestments(userInvestments.size()).totalInvestedAmount(totalInvestedAmount)
				.totalCurrentValue(totalCurrentValue).totalCurrentProfit(totalCurrentProfit)
				.profitPercentage(profitPercentage).investments(investmentResponses)
				.recommendedProjects(recommendedProjects).availablePlans(plans).build();
	}

	@Override
	public List<InvestmentPlanResponse> getAllInvestmentPlans() {
		return investmentPlanRepository.findByIsActiveTrue().stream().map(this::mapToInvestmentPlanResponse)
				.collect(Collectors.toList());
	}

	@Override
	public InvestmentPlanResponse createInvestmentPlan(InvestmentPlanResponse planResponse) {
		InvestmentPlan plan = InvestmentPlan.builder().durationYears(planResponse.getDurationYears())
				.returnPercentagePerAnnum(planResponse.getReturnPercentagePerAnnum())
				.planName(planResponse.getPlanName()).description(planResponse.getDescription()).isActive(true).build();

		InvestmentPlan saved = investmentPlanRepository.save(plan);
		return mapToInvestmentPlanResponse(saved);
	}

	@Override
	public Double calculateReturnAmount(Double principal, Double annualRate, Integer years) {
		// Compound Interest Formula: A = P(1 + r/100)^t
		double rate = annualRate / 100.0;
		return principal * Math.pow(1 + rate, years);
	}

	@Override
	public Double calculateCurrentValue(Double principal, Double annualRate, Integer yearsInvested) {
		// Same formula but with years actually invested
		double rate = annualRate / 100.0;
		return principal * Math.pow(1 + rate, yearsInvested);
	}

	// Helper methods
	private InvestmentResponse mapToInvestmentResponse(Investment investment) {
		Double currentValue = calculateCurrentValue(investment.getInvestedAmount(),
				investment.getAnnualReturnPercentage(), getYearsInvested(investment));

		return InvestmentResponse.builder().id(investment.getId()).investorId(investment.getInvestor().getId())
				.investorName(investment.getInvestor().getName()).projectId(investment.getProject().getId())
				.projectTitle(investment.getProject().getTitle()).investedAmount(investment.getInvestedAmount())
				.annualReturnPercentage(investment.getAnnualReturnPercentage())
				.investmentDurationYears(investment.getInvestmentDurationYears())
				.investmentDate(investment.getInvestmentDate()).maturityDate(investment.getMaturityDate())
				.totalReturnAmount(investment.getTotalReturnAmount()).currentValue(currentValue)
				.currentProfit(currentValue - investment.getInvestedAmount()).status(investment.getStatus()).build();
	}

	private InvestmentPlanResponse mapToInvestmentPlanResponse(InvestmentPlan plan) {
		return InvestmentPlanResponse.builder().id(plan.getId()).durationYears(plan.getDurationYears())
				.returnPercentagePerAnnum(plan.getReturnPercentagePerAnnum()).planName(plan.getPlanName())
				.description(plan.getDescription()).isActive(plan.getIsActive()).build();
	}

	private ProjectResponse mapToProjectResponse(Project project) {
		return ProjectResponse.builder().id(project.getId()).title(project.getTitle())
				.description(project.getDescription()).targetAmount(project.getTargetAmount())
				.raisedAmount(project.getRaisedAmount()).createdAt(project.getCreatedAt())
				.ownerId(project.getOwner() != null ? project.getOwner().getId() : null)
				.ownerName(project.getOwner() != null ? project.getOwner().getName() : null)
				.isInvestmentOpportunity(project.getIsInvestmentOpportunity())
				.profitPercentagePerAnnum(project.getProfitPercentagePerAnnum()).totalShares(project.getTotalShares())
				.soldShares(project.getSoldShares()).sharePrice(project.getSharePrice()).build();
	}

	private Integer getYearsInvested(Investment investment) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime investmentDate = investment.getInvestmentDate();
		long months = java.time.temporal.ChronoUnit.MONTHS.between(investmentDate, now);
		return (int) (months / 12); // Convert to years
	}
}
