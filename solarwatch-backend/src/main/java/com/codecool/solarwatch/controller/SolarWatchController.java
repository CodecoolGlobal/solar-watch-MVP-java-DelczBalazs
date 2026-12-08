package com.codecool.solarwatch.controller;

import com.codecool.solarwatch.dto.SunTimesResponseDto;
import com.codecool.solarwatch.service.SolarWatchFacade;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/solarwatch")
@Tag(name = "SolarWatch", description = "Sunrise, sunset and weather for a city")
public class SolarWatchController {

    private final SolarWatchFacade facade;

    public SolarWatchController(SolarWatchFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    @Operation(summary = "Sunrise and sunset for a city",
            description = "Looks the city up in the database first and calls the external APIs only when it is missing.")
    public SunTimesResponseDto getSunTimes(
            @Parameter(example = "Budapest") @RequestParam String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "IANA time zone, e.g. Europe/Budapest")
            @RequestParam(defaultValue = "UTC") String tz
    ) {
        return facade.getSunTimes(city, country, state, date, tz);
    }
}
