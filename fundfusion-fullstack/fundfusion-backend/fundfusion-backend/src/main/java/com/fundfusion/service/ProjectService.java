package com.fundfusion.service;

import com.fundfusion.entities.Project;
import com.fundfusion.dto.ProjectResponse;
import java.util.List;

public interface ProjectService {
    List<Project> listAll();
    List<ProjectResponse> listAllWithOwnerInfo();
    Project create(Project p);
    Project getById(Long id);
    Project update(Long id, Project p);
    void delete(Long id);
}
