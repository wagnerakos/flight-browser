package hu.wagnerakos.flightbrowser.store.catalog;

import hu.wagnerakos.flightbrowser.dto.FlightDto;
import jakarta.annotation.Nullable;
import org.apache.logging.log4j.util.Strings;

import java.util.*;
import java.util.function.Function;

/**
 * Járatkatalógus alegysége, ami járatok egy csopotját tartalmazza.
 *
 * @param flightsByDepartureAndDestinationCity Járatok csoportosítva kiinduló és célváros szerint.
 *                                             Minden csoportosítási szinten tartalmaz egy vegyes bucket-et {@link #WILDCARD_BUCKET_KEY} kulccsal,
 *                                             ami az adott szint összes elemét tartalmazza, ezáltal bármilyen szűrő kombináció találatai azonnal elérhetőek.
 *                                             Pl.  * -> *      : bármely városból bármely városba,
 *                                                  * -> xxx    : bármely városból xxx városba,
 *                                                  xxx -> *    : xxx városból bármely városba,
 *                                                  xxx -> yyy  : xxx városból yyy városba.
 */
public record FlightCatalogBucket(
        Map<String, Map<String, List<FlightDto>>> flightsByDepartureAndDestinationCity
) {

    private static final String WILDCARD_BUCKET_KEY = "*";

    private static final Function<String, Map<String, List<FlightDto>>> DEPARTURE_CITY_BUCKET_FACTORY = key -> new HashMap<>();
    private static final Function<String, List<FlightDto>> DESTINATION_CITY_BUCKET_FACTORY = key -> new ArrayList<>();

    public FlightCatalogBucket() {
        this(new HashMap<>());
    }

    public void appendFlight(FlightDto flight) {
        flightsByDepartureAndDestinationCity.computeIfAbsent(flight.departureCity().id(), DEPARTURE_CITY_BUCKET_FACTORY)
                .computeIfAbsent(flight.destinationCity().id(), DESTINATION_CITY_BUCKET_FACTORY)
                .add(flight);

        flightsByDepartureAndDestinationCity.get(flight.departureCity().id())
                .computeIfAbsent(WILDCARD_BUCKET_KEY, DESTINATION_CITY_BUCKET_FACTORY)
                .add(flight);

        flightsByDepartureAndDestinationCity.computeIfAbsent(WILDCARD_BUCKET_KEY, DEPARTURE_CITY_BUCKET_FACTORY)
                .computeIfAbsent(flight.destinationCity().id(), DESTINATION_CITY_BUCKET_FACTORY)
                .add(flight);

        flightsByDepartureAndDestinationCity.get(WILDCARD_BUCKET_KEY)
                .computeIfAbsent(WILDCARD_BUCKET_KEY, DESTINATION_CITY_BUCKET_FACTORY)
                .add(flight);
    }

    public List<FlightDto> getFlightsByOptionalFilters(@Nullable String departureCityId, @Nullable String destinationCityId) {
        String departureCityFilterKey = Strings.isEmpty(departureCityId) ? WILDCARD_BUCKET_KEY : departureCityId;
        String destinationCityFilterKey = Strings.isEmpty(destinationCityId) ? WILDCARD_BUCKET_KEY : destinationCityId;

        return flightsByDepartureAndDestinationCity.getOrDefault(departureCityFilterKey, Collections.emptyMap())
                .getOrDefault(destinationCityFilterKey, Collections.emptyList());
    }

    public List<FlightDto> getAllFlightsByDepartureCityId(String departureCityId) {
        return flightsByDepartureAndDestinationCity.getOrDefault(departureCityId, Collections.emptyMap())
                .getOrDefault(WILDCARD_BUCKET_KEY, Collections.emptyList());
    }
}
