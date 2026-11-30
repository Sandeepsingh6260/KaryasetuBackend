package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.model.Category;
import co.karyasetu.model.Service;
import co.karyasetu.repository.CategoryRepository;
import co.karyasetu.repository.ServiceRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ServiceCatalogController {

    private final ServiceRepository serviceRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<Service>>> getServices(
            @RequestParam(required = false) String categoryId) {
        List<Service> services;
        if (categoryId != null && !categoryId.trim().isEmpty()) {
            String trimmed = categoryId.trim();
            try {
                services = serviceRepository.findByCategoryIdAndActiveTrueOrderBySortOrderAsc(Long.valueOf(trimmed));
            } catch (NumberFormatException ex) {
                services = List.of();
            }
            if (services.isEmpty()) {
                services = serviceRepository.findByCategorySlugAndActiveTrueOrderBySortOrderAsc(trimmed);
            }
        } else {
            services = serviceRepository.findByActiveTrueOrderBySortOrderAsc();
        }
        return ResponseEntity.ok(ApiResponse.ok("Services fetched successfully", services));
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<ApiResponse<Service>> getServiceById(@PathVariable Long id) {
        Service s = serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));
        return ResponseEntity.ok(ApiResponse.ok("Service details", s));
    }

    @PostMapping("/admin/services")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Service>> createService(@RequestBody Service service) {
        if (service.getCategory() != null && service.getCategory().getId() != null) {
            Category cat = categoryRepository.findById(service.getCategory().getId()).orElse(null);
            service.setCategory(cat);
        }
        Service saved = serviceRepository.save(service);
        return ResponseEntity.ok(ApiResponse.ok("Service created successfully", saved));
    }

    @PutMapping("/admin/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Service>> updateService(@PathVariable Long id, @RequestBody Service req) {
        Service existing = serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));
        existing.setName(req.getName());
        existing.setDescription(req.getDescription());
        existing.setBasePrice(req.getBasePrice());
        existing.setPriceType(req.getPriceType());
        existing.setUnit(req.getUnit());
        existing.setActive(req.isActive());
        existing.setSortOrder(req.getSortOrder());
        Service saved = serviceRepository.save(existing);
        return ResponseEntity.ok(ApiResponse.ok("Service updated successfully", saved));
    }

    @DeleteMapping("/admin/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable Long id) {
        serviceRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("Service deleted successfully", null));
    }
}
