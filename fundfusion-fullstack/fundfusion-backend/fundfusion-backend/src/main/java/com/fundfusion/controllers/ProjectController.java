package com.fundfusion.controllers;

import com.fundfusion.entities.Project;
import com.fundfusion.entities.User;
import com.fundfusion.dto.ProjectResponse;
import com.fundfusion.repository.UserRepository;
import com.fundfusion.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "http://localhost:3000")
public class ProjectController {
    private final ProjectService service;
    private final UserRepository userRepository;
    public ProjectController(ProjectService service, UserRepository userRepository){this.service=service; this.userRepository = userRepository;}

    @GetMapping
    public List<ProjectResponse> list(){ return service.listAllWithOwnerInfo(); }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Project p){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || auth.getName()==null) return ResponseEntity.status(401).build();
        Optional<User> ou = userRepository.findByEmail(auth.getName());
        if(ou.isEmpty()) return ResponseEntity.status(401).build();
        User user = ou.get();
        // set owner automatically
        p.setOwner(user);
        Project created = service.create(p);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id){
        try{
            Project p = service.getById(id);
            return ResponseEntity.ok(p);
        }catch(NoSuchElementException ex){
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Project p){
        try{
            Project existing = service.getById(id);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if(auth==null || auth.getName()==null) return ResponseEntity.status(401).build();
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if(!isAdmin){
                Optional<User> ou = userRepository.findByEmail(auth.getName());
                if(ou.isEmpty()) return ResponseEntity.status(401).build();
                User user = ou.get();
                if(existing.getOwner()==null || !user.getId().equals(existing.getOwner().getId())){
                    return ResponseEntity.status(403).body("Only owner or admin can modify the project");
                }
            }
            Project updated = service.update(id,p);
            return ResponseEntity.ok(updated);
        }catch(NoSuchElementException ex){
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id){
        try{
            Project existing = service.getById(id);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if(auth==null || auth.getName()==null) return ResponseEntity.status(401).build();
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if(!isAdmin){
                Optional<User> ou = userRepository.findByEmail(auth.getName());
                if(ou.isEmpty()) return ResponseEntity.status(401).build();
                User user = ou.get();
                if(existing.getOwner()==null || !user.getId().equals(existing.getOwner().getId())){
                    return ResponseEntity.status(403).body("Only owner or admin can delete the project");
                }
            }
            service.delete(id);
            return ResponseEntity.ok().build();
        }catch(NoSuchElementException ex){
            return ResponseEntity.notFound().build();
        }catch(Exception ex){
            return ResponseEntity.status(500).body("Delete failed");
        }
    }
}
