package co.edu.eci.blueprints.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBlueprintRequest(@NotBlank String name) {}
