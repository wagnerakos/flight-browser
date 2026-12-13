package hu.wagnerakos.flightbrowser.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.List;

public record FlightRouteDto(
        @Nullable AirlineDto specificAirline,
        @Nullable List<FlightDto> flightChain,
        int sumDistanceKm,
        int sumDurationMinute
) {

    public static FlightRouteDto noRoute(@Nullable AirlineDto specificAirline) {
        return new FlightRouteDto(
                specificAirline,
                null,
                0,
                0
        );
    }

    public static FlightRouteDto withFlightChain(@Nullable AirlineDto specificAirline, @Nonnull List<FlightDto> flightChain) {
        return new FlightRouteDto(
                specificAirline,
                flightChain,
                calculateSumDistanceKm(flightChain),
                calculateSumDurationMinute(flightChain)
        );
    }

    private static int calculateSumDistanceKm(List<FlightDto> flightChain) {
        return flightChain.stream().mapToInt(FlightDto::distanceKm).sum();
    }

    private static int calculateSumDurationMinute(List<FlightDto> flightChain) {
        int sumDurationMinute = 0;
        if (!flightChain.isEmpty()) {
            for (int i = 0; i < flightChain.size() - 1; i++) {
                sumDurationMinute += (flightChain.get(i).durationMinute() / 60 + 1) * 60;
            }
            sumDurationMinute += flightChain.getLast().durationMinute();
        }
        return sumDurationMinute;
    }
}
