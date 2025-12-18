package com.fundfusion.controllers;

import com.fundfusion.dto.AdminUpdateUserRequest;
import com.fundfusion.dto.ProjectAdminResponse;
import com.fundfusion.dto.UserResponse;
import com.fundfusion.entities.Project;
import com.fundfusion.entities.Role;
import com.fundfusion.entities.User;
import com.fundfusion.repository.ProjectRepository;
import com.fundfusion.repository.RoleRepository;
import com.fundfusion.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class UserAdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ProjectRepository projectRepository;

    // list all users (admin only)
    @GetMapping("/users")
    public List<UserResponse> listUsers(){
        return userRepository.findAll().stream().map(u -> {
            UserResponse r = new UserResponse();
            r.setId(u.getId());
            r.setEmail(u.getEmail());
            r.setName(u.getName());
            r.setRoles(u.getRoles().stream().map(Role::getName).toList());
            return r;
        }).collect(Collectors.toList());
    }

    // update user (roles / name / email)
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody AdminUpdateUserRequest req){
        Optional<User> ou = userRepository.findById(id);
        if(ou.isEmpty()) return ResponseEntity.notFound().build();
        User u = ou.get();
        if(req.getName()!=null) u.setName(req.getName());
        if(req.getEmail()!=null) u.setEmail(req.getEmail());

        if(req.getRoles()!=null){
            u.getRoles().clear();
            for(String rname: req.getRoles()){
                String name = rname.startsWith("ROLE_") ? rname : "ROLE_"+rname;
                Role r = roleRepository.findByName(name).orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
                u.getRoles().add(r);
            }
        }

        userRepository.save(u);
        return ResponseEntity.ok("User updated");
    }

    // delete user and their projects
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id){
        Optional<User> ou = userRepository.findById(id);
        if(ou.isEmpty()) return ResponseEntity.notFound().build();

        // delete projects owned by user
        List<Project> projects = projectRepository.findByOwnerId(id);
        if(!projects.isEmpty()){
            projectRepository.deleteAll(projects);
        }

        userRepository.deleteById(id);
        return ResponseEntity.ok("User and their projects deleted");
    }

    // list all projects (admin view)
    @GetMapping("/projects")
    public List<ProjectAdminResponse> listAllProjects(){
        return projectRepository.findAll().stream().map(p -> {
            ProjectAdminResponse resp = new ProjectAdminResponse();
            resp.setId(p.getId());
            resp.setTitle(p.getTitle());
            resp.setDescription(p.getDescription());
            resp.setTargetAmount(p.getTargetAmount());
            resp.setRaisedAmount(p.getRaisedAmount());
            resp.setCreatedAt(p.getCreatedAt());
            if(p.getOwner()!=null){
                resp.setOwnerId(p.getOwner().getId());
                resp.setOwnerName(p.getOwner().getName());
                resp.setOwnerEmail(p.getOwner().getEmail());
            }
            return resp;
        }).collect(Collectors.toList());
    }
}
