package com.codecool.solarwatch.controller;

import com.codecool.solarwatch.dto.admin.SunTimesAdminDto;
import com.codecool.solarwatch.dto.admin.SunTimesPatchDto;
import com.codecool.solarwatch.dto.admin.SunTimesUpsertDto;
import com.codecool.solarwatch.service.SunTimesAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/suntimes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin: sun times", description = "Manage stored sunrise/sunset records (ADMIN role only)")
public class AdminSunTimesController {

    private final SunTimesAdminService service;

    @GetMapping
    @Operation(summary = "List all stored sunrise/sunset records")
    public List<SunTimesAdminDto> all() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a sunrise/sunset record for a city and date")
    public SunTimesAdminDto create(@Valid @RequestBody SunTimesUpsertDto dto) {
        return service.create(dto);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update some fields of a sunrise/sunset record")
    public SunTimesAdminDto patch(@PathVariable Long id, @RequestBody SunTimesPatchDto dto) {
        return service.patch(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a sunrise/sunset record")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
