package com.smartslot.controller;

import com.smartslot.dto.ErrorResponse;
import com.smartslot.dto.ResourceRequest;
import com.smartslot.dto.ResourceResponse;
import com.smartslot.service.ResourceService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
@Tag(
        name = "Resources",
        description = "APIs for managing SmartSlot resources"
)
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    @Operation(
            summary = "Get all resources",
            description = "Retrieves all resources registered in SmartSlot"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Resources retrieved successfully"
    )
    public List<ResourceResponse> getAllResources() {
        return resourceService.getAllResources();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get resource by ID",
            description = "Retrieves a specific resource using its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Resource retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Resource not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResourceResponse getResourceById(@PathVariable Long id) {
        return resourceService.getResourceById(id);
    }

    @PostMapping
    @Operation(
            summary = "Create a resource",
            description = "Creates a new resource under an existing owner"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Resource created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Owner not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResourceResponse createResource(
            @Valid @RequestBody ResourceRequest request) {
        return resourceService.createResource(request);
    }

    @PatchMapping("/{id}")
    @Operation(
            summary = "Update a resource",
            description = "Updates the details of an existing resource"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Resource updated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Resource or owner not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResourceResponse updateResource(
            @PathVariable Long id,
            @RequestBody ResourceRequest request) {
        return resourceService.updateResource(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(
            summary = "Deactivate a resource",
            description = "Deactivates a resource without deleting its booking history"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Resource deactivated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Resource not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Resource cannot be deactivated in its current state",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public void deactivateResource(@PathVariable Long id) {
        resourceService.deactivateResource(id);
    }
}
