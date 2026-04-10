package kz.sdu.cityhealth.booking.controller;

import kz.sdu.cityhealth.booking.entity.Provider;
import kz.sdu.cityhealth.booking.service.ProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/providers")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;

    @GetMapping
    public ResponseEntity<List<Provider>> getProviders(
            @RequestParam(required = false) Long clinicId) {
        if (clinicId != null) {
            return ResponseEntity.ok(providerService.getProvidersByClinicId(clinicId));
        }
        return ResponseEntity.ok(providerService.getAllProviders());
    }
}
