package hu.wagnerakos.flightbrowser.dto;

public record CityDto(
        String id,
        String name,
        int population
) implements EntityDto { }
