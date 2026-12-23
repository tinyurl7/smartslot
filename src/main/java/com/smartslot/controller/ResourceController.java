package com.smartslot.controller;

import com.smartslot.dto.ResourceRequest;
import com.smartslot.dto.ResourceResponse;
import com.smartslot.service.ResourceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    // Get all resources
    @GetMapping
    public List<ResourceResponse> getAllResources() {
        return resourceService.getAllResources();
    }

    // Get resource by ID
    @GetMapping("/{id}")
    public ResourceResponse getResourceById(@PathVariable Long id) {
        return resourceService.getResourceById(id);
    }

    // Create resource
    @PostMapping
    public ResourceResponse createResource(
            @RequestBody ResourceRequest request) {

        return resourceService.createResource(request);
    }

    // Update resource
    @PatchMapping("/{id}")
    public ResourceResponse updateResource(
            @PathVariable Long id,
            @RequestBody ResourceRequest request) {

        return resourceService.updateResource(id, request);
    }

    // Deactivate resource
    @PatchMapping("/{id}/deactivate")
    public void deactivateResource(@PathVariable Long id) {

        resourceService.deactivateResource(id);
    }
}