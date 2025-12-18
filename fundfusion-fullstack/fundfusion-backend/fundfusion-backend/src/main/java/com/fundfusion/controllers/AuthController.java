package com.fundfusion.controllers;

import com.fundfusion.dto.AuthRequest;
import com.fundfusion.dto.AuthResponse;
import com.fundfusion.dto.RegisterRequest;
import com.fundfusion.entities.User;
import com.fundfusion.repository.UserRepository;
import com.fundfusion.repository.RoleRepository;
import com.fundfusion.entities.Role;
import com.fundfusion.dto.UserResponse;
import com.fundfusion.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request){
        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        }catch (BadCredentialsException ex){
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        String token = jwtUtil.generateToken(request.getEmail());
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req){
        if(userRepository.findByEmail(req.getEmail()).isPresent()){
            return ResponseEntity.badRequest().body("Email already in use");
        }

        User u = User.builder()
                .email(req.getEmail())
                .name(req.getName())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();

        // ensure ROLE_USER exists
        Role role = roleRepository.findByName("ROLE_USER").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
        u.getRoles().add(role);

        userRepository.save(u);
        return ResponseEntity.ok("User created");
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Principal principal){
        if(principal==null) return ResponseEntity.status(401).build();
        String email = principal.getName();
        return userRepository.findByEmail(email)
                .map(u -> {
                    // map to safe DTO
                    UserResponse resp = new UserResponse();
                    resp.setId(u.getId());
                    resp.setEmail(u.getEmail());
                    resp.setName(u.getName());
                    resp.setRoles(u.getRoles().stream().map(Role::getName).toList());
                    return ResponseEntity.ok(resp);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
