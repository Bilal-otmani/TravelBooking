package com.elsewhere.travel.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserApplicationService users;

    public UserController(UserApplicationService users) {
        this.users = users;
    }

    @PostMapping("/register")
    public ResponseEntity<UserApplicationService.UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(users.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserApplicationService.AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(users.authenticate(request));
    }

    @org.springframework.web.bind.annotation.GetMapping("/me")
    public ResponseEntity<UserApplicationService.UserResponse> currentUser(Principal principal) {
        return ResponseEntity.ok(users.currentUser(principal.getName()));
    }

    public record RegisterRequest(@NotBlank @Size(max = 100) String name,
                                  @NotBlank @Email @Size(max = 254) String email,
                                  @NotBlank @Size(min = 10, max = 72) String password) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
}
