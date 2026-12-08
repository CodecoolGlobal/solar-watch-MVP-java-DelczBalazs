package com.codecool.solarwatch.controller;

import com.codecool.solarwatch.dto.SolarWatchDashboardDto;
import com.codecool.solarwatch.dto.SunTimesResponseDto;
import com.codecool.solarwatch.dto.WeatherDetailsDto;
import com.codecool.solarwatch.service.SolarWatchFacade;
import com.codecool.solarwatch.weather.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/solarwatch")
@Tag(name = "SolarWatch")
public class SolarWatchDashboardController {

    private final SolarWatchFacade facade;
    private final WeatherService weatherService;

    public SolarWatchDashboardController(SolarWatchFacade facade, WeatherService weatherService) {
        this.facade = facade;
        this.weatherService = weatherService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Sunrise, sunset and current weather for a city in one response")
    public SolarWatchDashboardDto getDashboard(
            @Parameter(example = "Budapest") @RequestParam String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        if (city.isBlank()) {
            throw new IllegalArgumentException("city is required");
        }

        SunTimesResponseDto sunTimes = facade.getSunTimes(city.trim(), null, null, date, "UTC");
        WeatherDetailsDto weather = weatherService.getWeather(sunTimes.city(), sunTimes.date());

        return new SolarWatchDashboardDto(
                sunTimes.city(),
                sunTimes.country(),
                sunTimes.state(),
                sunTimes.coordinates(),
                sunTimes.date(),
                sunTimes.timezone(),
                sunTimes.sunrise(),
                sunTimes.sunset(),
                weather
        );
    }
}
