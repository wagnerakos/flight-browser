package hu.wagnerakos.flightbrowser.dto;

import java.util.List;

public record SmallestToLargestCityRoutesDto(
        CityDto smallestCity,
        CityDto largestCity,
        List<FlightRouteDto> specificAirlineRoutes,
        FlightRouteDto mixedAirlineRoute
) { }
