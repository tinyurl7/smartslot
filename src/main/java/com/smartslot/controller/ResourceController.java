
package com.smartslot.controller;

import com.smartslot.dto.ResourceRequest;
import com.smartslot.dto.ResourceResponse;
import com.smartslot.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public List<ResourceResponse> getAllResources() {
        return resourceService.getAllResources();
    }

    @GetMapping("/{id}")
    public ResourceResponse getResourceById(@PathVariable Long id) {
        return resourceService.getResourceById(id);
    }

    @PostMapping
    public ResourceResponse createResource(
            @Valid @RequestBody ResourceRequest request) {

        return resourceService.createResource(request);
    }

    @PatchMapping("/{id}")
    public ResourceResponse updateResource(
            @PathVariable Long id,
            @RequestBody ResourceRequest request) {

        return resourceService.updateResource(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivateResource(@PathVariable Long id) {
        resourceService.deactivateResource(id);
    }
}
