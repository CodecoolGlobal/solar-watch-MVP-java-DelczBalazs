package com.codecool.solarwatch.service;

import com.codecool.solarwatch.dto.admin.CityAdminDto;
import com.codecool.solarwatch.dto.admin.CityPatchDto;
import com.codecool.solarwatch.dto.admin.CityUpsertDto;
import com.codecool.solarwatch.entity.City;
import com.codecool.solarwatch.exception.ResourceNotFoundException;
import com.codecool.solarwatch.mapper.CityMapper;
import com.codecool.solarwatch.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityAdminService {

    private final CityRepository cityRepository;
    private final CityMapper mapper;

    public List<CityAdminDto> findAll() {
        return mapper.toDtoList(cityRepository.findAll());
    }

    @Transactional
    public CityAdminDto create(CityUpsertDto dto) {
        City saved = cityRepository.save(mapper.toEntity(dto));
        return mapper.toDto(saved);
    }

    @Transactional
    public CityAdminDto patch(Long id, CityPatchDto dto) {
        City city = cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("City", id));
        mapper.patch(city, dto);
        return mapper.toDto(city);
    }

    @Transactional
    public void delete(Long id) {
        cityRepository.deleteById(id);
    }
}
