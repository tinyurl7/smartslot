package com.smartslot.service;

import com.smartslot.dto.ResourceResponse;
import com.smartslot.entity.Resource;
import com.smartslot.entity.User;
import com.smartslot.repository.ResourceRepository;
import com.smartslot.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.smartslot.dto.ResourceRequest;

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

    public List<ResourceResponse> getAllResources() {

        return resourceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public Optional<ResourceResponse> getResourceById(Long id) {

        return resourceRepository.findById(id)
                .map(this::mapToResponse);
    }
    public ResourceResponse createResource(ResourceRequest request) {

        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow();

        Resource resource = new Resource(
                request.getName(),
                request.getDescription(),
                request.getLocation(),
                request.getPricePerHour()
        );

        resource.setOwner(owner);

        Resource savedResource = resourceRepository.save(resource);

        return mapToResponse(savedResource);
    }

    public ResourceResponse updateResource(Long resourceId, ResourceRequest request) {

        Resource existingResource = resourceRepository.findById(resourceId)
                .orElseThrow();

        if (request.getName() != null) {
            existingResource.setName(request.getName());
        }

        if (request.getDescription() != null) {
            existingResource.setDescription(request.getDescription());
        }

        if (request.getLocation() != null) {
            existingResource.setLocation(request.getLocation());
        }

        if (request.getPricePerHour() != null) {
            existingResource.setPricePerHour(request.getPricePerHour());
        }

        Resource savedResource = resourceRepository.save(existingResource);

        return mapToResponse(savedResource);
    }

    public void deactivateResource(Long resourceId) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow();
        resource.setActive(false);
        resourceRepository.save(resource);
    }

    private ResourceResponse mapToResponse(Resource resource) {
        ResourceResponse resourceResponse = new ResourceResponse();
        resourceResponse.setId(resource.getId());
        resourceResponse.setName(resource.getName());
        resourceResponse.setDescription(resource.getDescription());
        resourceResponse.setLocation(resource.getLocation());
        resourceResponse.setPricePerHour(resource.getPricePerHour());
        resourceResponse.setOwnerId(resource.getOwner().getId());
        resourceResponse.setActive(resource.isActive());
        return resourceResponse;
    }
}