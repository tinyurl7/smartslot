
package com.smartslot.service;

import com.smartslot.dto.ResourceRequest;
import com.smartslot.dto.ResourceResponse;
import com.smartslot.entity.Resource;
import com.smartslot.entity.User;
import com.smartslot.exception.ResourceNotFoundException;
import com.smartslot.exception.UserNotFoundException;
import com.smartslot.repository.ResourceRepository;
import com.smartslot.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public ResourceService(
            ResourceRepository resourceRepository,
            UserRepository userRepository) {

        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
    }

    private ResourceResponse mapToResponse(Resource resource) {

        ResourceResponse response = new ResourceResponse();

        response.setId(resource.getId());
        response.setName(resource.getName());
        response.setDescription(resource.getDescription());
        response.setLocation(resource.getLocation());
        response.setPricePerHour(resource.getPricePerHour());
        response.setOwnerId(resource.getOwner().getId());
        response.setActive(resource.isActive());

        return response;
    }

    public List<ResourceResponse> getAllResources() {

        return resourceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ResourceResponse getResourceById(Long id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Resource not found. Resource ID: {}", id);

                    return new ResourceNotFoundException(
                            "Resource not found with id: " + id
                    );
                });

        return mapToResponse(resource);
    }

    public ResourceResponse createResource(ResourceRequest request) {

        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> {
                    log.warn("Resource creation failed. Owner not found. Owner ID: {}",
                            request.getOwnerId());

                    return new UserNotFoundException(
                            "Owner not found with id: " + request.getOwnerId()
                    );
                });

        Resource resource = new Resource(
                request.getName(),
                request.getDescription(),
                request.getLocation(),
                request.getPricePerHour()
        );

        resource.setOwner(owner);

        Resource savedResource = resourceRepository.save(resource);

        log.info("Resource created successfully. Resource ID: {}, Owner ID: {}",
                savedResource.getId(), owner.getId());

        return mapToResponse(savedResource);
    }

    public ResourceResponse updateResource(
            Long resourceId,
            ResourceRequest request) {

        Resource existingResource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> {
                    log.warn("Resource update failed. Resource ID: {} not found",
                            resourceId);

                    return new ResourceNotFoundException(
                            "Resource not found with id: " + resourceId
                    );
                });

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

        log.info("Resource updated successfully. Resource ID: {}",
                savedResource.getId());

        return mapToResponse(savedResource);
    }

    public void deactivateResource(Long resourceId) {

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> {
                    log.warn("Resource deactivation failed. Resource ID: {} not found",
                            resourceId);

                    return new ResourceNotFoundException(
                            "Resource not found with id: " + resourceId
                    );
                });

        resource.setActive(false);

        resourceRepository.save(resource);

        log.info("Resource deactivated successfully. Resource ID: {}",
                resourceId);
    }
}
