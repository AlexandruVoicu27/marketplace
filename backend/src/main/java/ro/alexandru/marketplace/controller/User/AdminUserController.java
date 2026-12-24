package ro.alexandru.marketplace.controller.User;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Auth.AdminUserResponse;
import ro.alexandru.marketplace.dto.Auth.UserResponse;
import ro.alexandru.marketplace.service.User.AdminUserService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    //cererile de seller care asteapta raspuns
    @GetMapping("/seller-requests")
    public List<UserResponse> getSellerRequests() {
        return adminUserService.getSellerRequests();
    }

    //toti userii
    @GetMapping("/users")
    public List<AdminUserResponse> getUsers() {
        return adminUserService.getUsers();
    }

    //blocheaza contul
    @PutMapping("/users/{id}/block")
    public AdminUserResponse block(@PathVariable Long id) {
        return adminUserService.setEnabled(id, false);
    }

    //deblocheaza contul
    @PutMapping("/users/{id}/unblock")
    public AdminUserResponse unblock(@PathVariable Long id) {
        return adminUserService.setEnabled(id, true);
    }

    //aproba: userul devine SELLER
    @PutMapping("/users/{id}/approve-seller")
    public UserResponse approveSeller(@PathVariable Long id) {
        return adminUserService.approveSeller(id);
    }

    //respinge: userul ramane BUYER
    @PutMapping("/users/{id}/reject-seller")
    public UserResponse rejectSeller(@PathVariable Long id) {
        return adminUserService.rejectSeller(id);
    }
}