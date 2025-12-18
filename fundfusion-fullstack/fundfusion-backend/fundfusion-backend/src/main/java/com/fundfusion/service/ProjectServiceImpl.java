package com.fundfusion.service;

import com.fundfusion.entities.Project;
import com.fundfusion.dto.ProjectResponse;
import com.fundfusion.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProjectServiceImpl implements ProjectService {
	private final ProjectRepository repo;

	public ProjectServiceImpl(ProjectRepository repo) {
		this.repo = repo;
	}

	@Override
	public List<Project> listAll() {
		return repo.findAll();
	}

	@Override
	public List<ProjectResponse> listAllWithOwnerInfo() {
		return repo.findAllProjectsWithOwnerInfo();
	}

	@Override
	public Project create(Project p) {
		return repo.save(p);
	}

	@Override
	public Project getById(Long id) {
		return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Project not found"));
	}

	@Override
	public Project update(Long id, Project p) {
		Project existing = getById(id);
		existing.setTitle(p.getTitle());
		existing.setDescription(p.getDescription());
		existing.setTargetAmount(p.getTargetAmount());
		existing.setRaisedAmount(p.getRaisedAmount());
		return repo.save(existing);
	}

	@Override
	public void delete(Long id) {
		repo.deleteById(id);
	}
}
