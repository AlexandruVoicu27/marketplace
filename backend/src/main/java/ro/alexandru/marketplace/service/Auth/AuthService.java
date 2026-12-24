package ro.alexandru.marketplace.service.Auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.dto.Auth.LoginRequest;
import ro.alexandru.marketplace.dto.Auth.RegisterRequest;
import ro.alexandru.marketplace.dto.Auth.UserResponse;
import ro.alexandru.marketplace.entity.User.Role;
import ro.alexandru.marketplace.entity.User.User;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.ForbiddenException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.User.UserRepository;
import ro.alexandru.marketplace.service.Verification.VerificationService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();
    private final VerificationService verificationService;

    @Transactional
    public UserResponse register(RegisterRequest request)
    {
        String email= request.email().trim();

        if(userRepository.existsByEmail(email))
        {
            throw new BadRequestException("Email already in use!!!");
        }
        User user= new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password())); //hashuieste parola
        user.setFullName(request.fullName().trim());
        user.setRole(Role.BUYER);
        user.setSellerRequest(Boolean.TRUE.equals(request.wantsToSell())); //adminul decide din dashboardul lui


        User saved = userRepository.save(user);
        verificationService.sendLink(saved);     // if the email cant be sent, the account isnt created either
        return UserResponse.from(saved);

    }

    public UserResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        // Spring verifica mail si parola

        String email=request.email().trim();

        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));

        // after the password check, so a stranger cant find out which accounts are unconfirmed
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (!user.isEmailVerified()) {
            throw new ForbiddenException("Confirm your email first. We sent you a link.");
        }


        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }

        // 2. tine minte loginul
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);


        return me(email);
    }

    @Transactional(readOnly = true)
    public UserResponse me(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return UserResponse.from(user);
    }
}
