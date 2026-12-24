package ro.alexandru.marketplace.controller.Auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Auth.LoginRequest;
import ro.alexandru.marketplace.dto.Auth.RegisterRequest;
import ro.alexandru.marketplace.dto.Auth.UserResponse;
import ro.alexandru.marketplace.dto.Auth.VerifyEmail.ResendEmailRequest;
import ro.alexandru.marketplace.dto.Auth.VerifyEmail.VerifyEmailRequest;
import ro.alexandru.marketplace.service.Auth.AuthService;
import ro.alexandru.marketplace.service.Verification.VerificationService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final VerificationService verificationService;


    //creeaza cont nou (mereu BUYER)
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    //verifica emailul si parola si salveaza loginul in sesiune
    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request,
                              HttpServletRequest httpRequest,
                              HttpServletResponse httpResponse) {
        return authService.login(request, httpRequest, httpResponse);
    }

    //cine este logat acum
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal UserDetails principal) {
        return authService.me(principal.getUsername());   // username = emailul
    }

    //sterge sesiunea, devii guest
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
    }


    @PostMapping("/verify-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        verificationService.verify(request.token());
    }

    @PostMapping("/resend-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resendEmail(@Valid @RequestBody ResendEmailRequest request) {
        verificationService.resend(request.email());
    }
}