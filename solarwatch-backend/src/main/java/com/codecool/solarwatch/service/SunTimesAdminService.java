package com.codecool.solarwatch.service;

import com.codecool.solarwatch.dto.admin.SunTimesAdminDto;
import com.codecool.solarwatch.dto.admin.SunTimesPatchDto;
import com.codecool.solarwatch.dto.admin.SunTimesUpsertDto;
import com.codecool.solarwatch.entity.City;
import com.codecool.solarwatch.entity.SunTimes;
import com.codecool.solarwatch.exception.ResourceNotFoundException;
import com.codecool.solarwatch.mapper.SunTimesMapper;
import com.codecool.solarwatch.repository.CityRepository;
import com.codecool.solarwatch.repository.SunTimesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SunTimesAdminService {

    private final SunTimesRepository sunTimesRepository;
    private final CityRepository cityRepository;
    private final SunTimesMapper mapper;

    public List<SunTimesAdminDto> findAll() {
        return mapper.toDtoList(sunTimesRepository.findAll());
    }

    @Transactional
    public SunTimesAdminDto create(SunTimesUpsertDto dto) {
        City city = cityRepository.findById(dto.cityId())
                .orElseThrow(() -> new ResourceNotFoundException("City", dto.cityId()));
        SunTimes saved = sunTimesRepository.save(mapper.toEntity(dto, city));
        return mapper.toDto(saved);
    }

    @Transactional
    public SunTimesAdminDto patch(Long id, SunTimesPatchDto dto) {
        SunTimes sunTimes = sunTimesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SunTimes", id));
        mapper.patch(sunTimes, dto);
        return mapper.toDto(sunTimes);
    }

    @Transactional
    public void delete(Long id) {
        sunTimesRepository.deleteById(id);
    }
}
