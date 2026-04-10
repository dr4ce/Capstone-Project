package kz.sdu.cityhealth.booking.service;

import kz.sdu.cityhealth.booking.entity.Provider;
import kz.sdu.cityhealth.booking.exception.ResourceNotFoundException;
import kz.sdu.cityhealth.booking.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderService {

    private final ProviderRepository providerRepository;

    public List<Provider> getAllProviders() {
        return providerRepository.findAll();
    }

    public List<Provider> getProvidersByClinicId(Long clinicId) {
        return providerRepository.findByClinicId(clinicId);
    }

    public Provider getProviderById(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found with id: " + id));
    }
}
