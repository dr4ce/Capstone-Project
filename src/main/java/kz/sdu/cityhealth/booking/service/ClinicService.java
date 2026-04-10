package kz.sdu.cityhealth.booking.service;

import com.uber.h3core.H3Core;
import com.uber.h3core.util.LatLng;
import kz.sdu.cityhealth.booking.dto.ClinicWithDistanceDTO;
import kz.sdu.cityhealth.booking.entity.Clinic;
import kz.sdu.cityhealth.booking.exception.ResourceNotFoundException;
import kz.sdu.cityhealth.booking.repository.ClinicRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClinicService {
    private final ClinicRepository clinicRepository;
    private H3Core h3;

    @jakarta.annotation.PostConstruct
    public void init() throws IOException {
        this.h3 = H3Core.newInstance();
    }

    public List<Clinic> getAllClinics() {
        return clinicRepository.findAll();
    }

    public Clinic getClinicById(Long id) {
        return clinicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with id: " + id));
    }

    public List<ClinicWithDistanceDTO> findNearbyClinics(double lat, double lng, int kRingRadius) {
        int resolution = 8;
        String userHexagon = h3.latLngToCellAddress(lat, lng, resolution);
        log.info("User location mapped to H3 Hexagon: {}", userHexagon);

        List<String> nearbyHexagons = h3.gridDisk(userHexagon, kRingRadius);
        log.info("Searching clinics in {} nearby hexagons", nearbyHexagons.size());

        List<Clinic> clinics = clinicRepository.findNearbyClinics(nearbyHexagons);

        // Calculate distances and sort
        return clinics.stream()
                .map(clinic -> {
                    try {
                        LatLng clinicLocation = h3.cellToLatLng(clinic.getH3Index());
                        double distance = calculateDistance(lat, lng, clinicLocation.lat, clinicLocation.lng);
                        return ClinicWithDistanceDTO.fromClinic(clinic, distance);
                    } catch (Exception e) {
                        log.warn("Could not calculate distance for clinic {}: {}", clinic.getId(), e.getMessage());
                        return ClinicWithDistanceDTO.fromClinic(clinic, 999.0); // Far away if error
                    }
                })
                .sorted(Comparator.comparing(ClinicWithDistanceDTO::distanceKm))
                .collect(Collectors.toList());
    }

    /**
     * Calculate distance between two points using Haversine formula
     * @return distance in kilometers
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
