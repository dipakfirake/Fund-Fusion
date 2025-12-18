package com.fundfusion.repository;

import com.fundfusion.entities.Project;
import com.fundfusion.dto.ProjectResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwnerId(Long ownerId);

    @Query("SELECT new com.fundfusion.dto.ProjectResponse(p.id, p.title, p.description, p.targetAmount, p.raisedAmount, p.createdAt, p.owner.id, p.owner.name, p.isInvestmentOpportunity, p.profitPercentagePerAnnum, p.totalShares, p.soldShares, p.sharePrice) FROM Project p LEFT JOIN p.owner")
    List<ProjectResponse> findAllProjectsWithOwnerInfo();
}
