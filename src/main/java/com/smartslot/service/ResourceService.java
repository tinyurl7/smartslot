package com.smartslot.service;

import com.smartslot.entity.Resource;
import com.smartslot.entity.User;
import com.smartslot.repository.ResourceRepository;
import com.smartslot.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public ResourceService(ResourceRepository resourceRepository,
                           UserRepository userRepository) {
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
    }

    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    public Optional<Resource> getResourceById(Long id) {
        return resourceRepository.findById(id);
    }

    public Resource createResource(Resource resource, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow();
        resource.setOwner(owner);
        return resourceRepository.save(resource);
    }

    public Resource updateResource(Long resourceId, Resource updatedResource) {
        Resource existingResource = resourceRepository.findById(resourceId)
                .orElseThrow();
        if (updatedResource.getName() != null) {
            existingResource.setName(updatedResource.getName());
        }

        if (updatedResource.getDescription() != null) {
            existingResource.setDescription(updatedResource.getDescription());
        }

        if (updatedResource.getLocation() != null) {
            existingResource.setLocation(updatedResource.getLocation());
        }

        if (updatedResource.getPricePerHour() != null) {
            existingResource.setPricePerHour(updatedResource.getPricePerHour());
        }
        return resourceRepository.save(existingResource);
    }

    public void deactivateResource(Long resourceId) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow();
        resource.setActive(false);
        resourceRepository.save(resource);
    }
}