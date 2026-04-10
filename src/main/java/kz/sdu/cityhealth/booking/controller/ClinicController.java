package kz.sdu.cityhealth.booking.controller;

import kz.sdu.cityhealth.booking.dto.ClinicWithDistanceDTO;
import kz.sdu.cityhealth.booking.entity.Clinic;
import kz.sdu.cityhealth.booking.service.ClinicService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clinics")
@RequiredArgsConstructor
public class ClinicController {
    private final ClinicService clinicService;

    @GetMapping
    public ResponseEntity<List<Clinic>> getAllClinics() {
        return ResponseEntity.ok(clinicService.getAllClinics());
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<ClinicWithDistanceDTO>> getNearbyClinics(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "2") int radius) {

        List<ClinicWithDistanceDTO> clinics = clinicService.findNearbyClinics(lat, lng, radius);
        return ResponseEntity.ok(clinics);
    }
}
