package hu.wagnerakos.flightbrowser.dto;

public record AirlineDto(
        String id,
        String name
) implements EntityDto { }
