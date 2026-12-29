package com.tcs.ecommerce.identity;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/signup") @ResponseStatus(HttpStatus.CREATED)
    public Dtos.Profile signup(@Valid @RequestBody Dtos.Signup body) { return auth.signup(body); }

    @PostMapping("/signin")
    public Dtos.Tokens signin(@Valid @RequestBody Dtos.Signin body) { return auth.signin(body); }

    @PostMapping("/refresh")
    public Dtos.Tokens refresh(@Valid @RequestBody Dtos.Refresh body) { return auth.refresh(body.refreshToken()); }

    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody Dtos.Refresh body) { auth.logout(body.refreshToken()); }

    @PostMapping("/forgot-password")
    public Dtos.Message forgot(@Valid @RequestBody Dtos.Forgot body) {
        auth.forgotPassword(body.email());
        return new Dtos.Message("If the account exists, reset instructions have been issued");
    }

    @PostMapping("/reset-password")
    public Dtos.Message reset(@Valid @RequestBody Dtos.Reset body) {
        auth.resetPassword(body);
        return new Dtos.Message("Password updated");
    }
}
