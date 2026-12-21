package ro.alexandru.marketplace.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Auth.UserResponse;
import ro.alexandru.marketplace.service.AdminUserService;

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