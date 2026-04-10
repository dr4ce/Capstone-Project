package kz.sdu.cityhealth.booking.service;

import kz.sdu.cityhealth.booking.entity.Service;
import kz.sdu.cityhealth.booking.exception.ResourceNotFoundException;
import kz.sdu.cityhealth.booking.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import java.util.List;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceService {

    private final ServiceRepository serviceRepository;

    public List<Service> getAllServices() {
        return serviceRepository.findByIsActiveTrue();
    }

    public List<Service> getServicesByProvider(Long providerId) {
        return serviceRepository.findByProviderId(providerId);
    }

    public Service getServiceById(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));
    }
}

