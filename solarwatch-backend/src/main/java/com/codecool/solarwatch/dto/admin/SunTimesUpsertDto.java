package com.codecool.solarwatch.dto.admin;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;

public record SunTimesUpsertDto(
        @NotNull Long cityId,
        @NotNull LocalDate date,
        @NotNull Instant sunriseUtc,
        @NotNull Instant sunsetUtc,
        @NotNull Integer dayLengthSec
) {}
