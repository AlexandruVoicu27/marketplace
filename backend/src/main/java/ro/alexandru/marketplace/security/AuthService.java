package ro.alexandru.marketplace.security;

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
import ro.alexandru.marketplace.entity.Role;
import ro.alexandru.marketplace.entity.User;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Transactional
    public UserResponse register(RegisterRequest request)
    {
        if(userRepository.existsByEmail(request.email()))
        {
            throw new BadRequestException("Email already in use!!!");
        }
        User user= new User();
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password())); //hashioeste parola
        user.setFullName(request.fullName());
        user.setRole(Role.BUYER);
        user.setSellerRequest(request.wantsToSell()); //adminul decide din dashboardul lui
        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        // Spring verifica mail si parola

        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));

        // 2. tine minte loginul
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);


        return me(request.email());
    }

    @Transactional(readOnly = true)
    public UserResponse me(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return UserResponse.from(user);
    }
}
