package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.model.Address;
import co.karyasetu.model.UserAccount;
import co.karyasetu.repository.AddressRepository;
import co.karyasetu.repository.BookingRepository;
import co.karyasetu.repository.UserRepository;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<Address>>> getAddresses(Principal principal) {
        UserAccount user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Address> addresses = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(user.getId());
        return ResponseEntity.ok(ApiResponse.ok("Addresses fetched", addresses));
    }

    @PostMapping("/addresses")
    public ResponseEntity<ApiResponse<Address>> addAddress(Principal principal, @RequestBody Address address) {
        UserAccount user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        address.setUser(user);
        if (address.isDefault()) {
            List<Address> existing = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(user.getId());
            for (Address a : existing) {
                if (a.isDefault()) {
                    a.setDefault(false);
                    addressRepository.save(a);
                }
            }
        }
        Address saved = addressRepository.save(address);
        return ResponseEntity.ok(ApiResponse.ok("Address added successfully", saved));
    }

    @PutMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<Address>> updateAddress(
            Principal principal, @PathVariable Long id, @RequestBody Address req) {
        UserAccount user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Address existing = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        if (!existing.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        existing.setLabel(req.getLabel());
        existing.setLine1(req.getLine1());
        existing.setLine2(req.getLine2());
        existing.setCity(req.getCity());
        existing.setPincode(req.getPincode());
        existing.setDefault(req.isDefault());
        Address saved = addressRepository.save(existing);
        return ResponseEntity.ok(ApiResponse.ok("Address updated successfully", saved));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(Principal principal, @PathVariable Long id) {
        UserAccount user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Address existing = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        if (!existing.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        addressRepository.delete(existing);
        return ResponseEntity.ok(ApiResponse.ok("Address deleted successfully", null));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(Principal principal) {
        UserAccount user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Map<String, Object> data = new HashMap<>();
        data.put("totalBookings", bookingRepository.findByCustomerIdOrderByCreatedAtDesc(user.getId()).size());
        data.put("savedAddresses", addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(user.getId()).size());
        return ResponseEntity.ok(ApiResponse.ok("Customer dashboard metrics", data));
    }
}
