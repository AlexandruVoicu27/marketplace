package ro.alexandru.marketplace.service.User;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.dto.Auth.AdminUserResponse;
import ro.alexandru.marketplace.dto.Auth.UserResponse;
import ro.alexandru.marketplace.entity.User.Role;
import ro.alexandru.marketplace.entity.User.User;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.User.UserRepository;
import ro.alexandru.marketplace.cache.UserCache;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;
    private final UserCache userCache;

    // everyone who ticked "I want to sell" and hasn't got an answer yet
    @Transactional(readOnly = true)
    public List<UserResponse> getSellerRequests() {
        return userRepository.findBySellerRequestTrue().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse approveSeller(Long id) {
        User user = findPendingRequest(id);
        user.setRole(Role.SELLER);
        user.setSellerRequest(false);
        userCache.evict(user.getEmail());  // the role changed: forget the cached copy
        return UserResponse.from(user);    // no save() needed: the transaction saves the change
    }

    @Transactional
    public UserResponse rejectSeller(Long id) {
        User user = findPendingRequest(id);
        user.setSellerRequest(false);      // stays BUYER
        return UserResponse.from(user);
    }

    // all the accounts, newest first
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    // enabled = false: the user can't log in anymore, and if they are logged in, they can't buy or sell
    @Transactional
    public AdminUserResponse setEnabled(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User " + id + " not found"));
        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("An admin account can't be blocked");   // nobody could unblock it
        }
        user.setEnabled(enabled);
        userCache.evict(user.getEmail());
        return AdminUserResponse.from(user);
    }

    private User findPendingRequest(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User " + id + " not found"));
        if (!user.isSellerRequest() || user.getRole() != Role.BUYER) {
            throw new BadRequestException("User " + id + " has no pending seller request");
        }
        return user;
    }
}