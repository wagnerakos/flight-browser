package hu.wagnerakos.flightbrowser.dto;

public record FlightDto(
        String id,
        AirlineDto airline,
        CityDto departureCity,
        CityDto destinationCity,
        int durationMinute,
        int distanceKm
) implements EntityDto { }
