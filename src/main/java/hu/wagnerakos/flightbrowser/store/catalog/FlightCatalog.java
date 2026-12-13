package hu.wagnerakos.flightbrowser.store.catalog;

import hu.wagnerakos.flightbrowser.dto.FlightDto;
import jakarta.annotation.Nullable;
import org.apache.logging.log4j.util.Strings;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Járatok katalógusa.
 *
 * @param catalogBucketsByAirline Légitársaságonként egy-egy {@link FlightCatalogBucket}-et tartalmaz,
 *                                továbbá egy vegyes bucket-et {@link #WILDCARD_BUCKET_KEY} kulccsal,
 *                                ami az összes légitársaság járatait vegyesen tartalmazza.
 *
 * @see FlightCatalogBucket
 */
public record FlightCatalog(
        Map<String, FlightCatalogBucket> catalogBucketsByAirline
) {

    private static final String WILDCARD_BUCKET_KEY = "*";

    private static final Function<String, FlightCatalogBucket> AIRLINE_BUCKET_FACTORY = key -> new FlightCatalogBucket();

    public FlightCatalog() {
        this(new HashMap<>());
    }

    public void appendFlight(FlightDto flight) {
        catalogBucketsByAirline.computeIfAbsent(flight.airline().id(), AIRLINE_BUCKET_FACTORY)
                .appendFlight(flight);
        catalogBucketsByAirline.computeIfAbsent(WILDCARD_BUCKET_KEY, AIRLINE_BUCKET_FACTORY)
                .appendFlight(flight);
    }

    public List<FlightDto> getFlightsByOptionalFilters(@Nullable String airlineId,
                                                       @Nullable String departureCityId,
                                                       @Nullable String destinationCityId) {

        String airlineFilterKey = Strings.isEmpty(airlineId) ? WILDCARD_BUCKET_KEY : airlineId;

        return catalogBucketsByAirline.containsKey(airlineFilterKey)
                ? catalogBucketsByAirline.get(airlineFilterKey).getFlightsByOptionalFilters(departureCityId, destinationCityId)
                : Collections.emptyList();
    }

    public FlightCatalogBucket getAirlineBucket(String airlineId) {
        return catalogBucketsByAirline.get(airlineId);
    }

    public FlightCatalogBucket getMixedAirlineBucket() {
        return catalogBucketsByAirline.get(WILDCARD_BUCKET_KEY);
    }
}
