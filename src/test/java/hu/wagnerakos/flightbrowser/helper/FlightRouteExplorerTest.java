package hu.wagnerakos.flightbrowser.helper;

import hu.wagnerakos.flightbrowser.dto.AirlineDto;
import hu.wagnerakos.flightbrowser.dto.CityDto;
import hu.wagnerakos.flightbrowser.dto.FlightDto;
import hu.wagnerakos.flightbrowser.store.catalog.FlightCatalogBucket;
import hu.wagnerakos.flightbrowser.testdata.TestDataBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightRouteExplorerTest {

    private static final AirlineDto sampleAirline = TestDataBuilder.randomAirlineDto();
    private static final CityDto smallestCity = TestDataBuilder.randomCityDto();
    private static final CityDto largestCity = TestDataBuilder.randomCityDto();
    private static final CityDto middleCityA = TestDataBuilder.randomCityDto();
    private static final CityDto middleCityB = TestDataBuilder.randomCityDto();
    private static final CityDto middleCityC = TestDataBuilder.randomCityDto();

    @Test
    void findShortestRoute_whenTwoPossibleRoutes_shouldFindTheShorterOne() {
        FlightDto flightFromSmallestToMiddleA = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, smallestCity, middleCityA, 100);
        FlightDto flightFromMiddleAToLargest = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, middleCityA, largestCity, 100);
        FlightDto flightFromSmallestToMiddleB = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, smallestCity, middleCityB, 50);
        FlightDto flightFromMiddleBToLargest = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, middleCityB, largestCity, 100);

        FlightCatalogBucket flightCatalogBucket = TestDataBuilder.flightCatalogBucketWithFlights(
                flightFromSmallestToMiddleA,
                flightFromMiddleAToLargest,
                flightFromSmallestToMiddleB,
                flightFromMiddleBToLargest
        );

        Optional<List<FlightDto>> result = FlightRouteExplorer.findShortestRoute(flightCatalogBucket, smallestCity.id(), largestCity.id());

        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        assertEquals(flightFromSmallestToMiddleB, result.get().getFirst());
        assertEquals(flightFromMiddleBToLargest, result.get().getLast());
    }

    @Test
    void findShortestRoute_whenTheMoreConnectionFlightHasShorterDistance_shouldFindTheShorterOne() {
        FlightDto flightFromSmallestToMiddleA = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, smallestCity, middleCityA, 100);
        FlightDto flightFromMiddleAToLargest = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, middleCityA, largestCity, 100);
        FlightDto flightFromSmallestToMiddleB = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, smallestCity, middleCityB, 50);
        FlightDto flightFromMiddleBToMiddleC = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, middleCityB, middleCityC, 50);
        FlightDto flightFromMiddleCToLargest = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, middleCityC, largestCity, 50);

        FlightCatalogBucket flightCatalogBucket = TestDataBuilder.flightCatalogBucketWithFlights(
                flightFromSmallestToMiddleA,
                flightFromMiddleAToLargest,
                flightFromSmallestToMiddleB,
                flightFromMiddleBToMiddleC,
                flightFromMiddleCToLargest
        );

        Optional<List<FlightDto>> result = FlightRouteExplorer.findShortestRoute(flightCatalogBucket, smallestCity.id(), largestCity.id());

        assertTrue(result.isPresent());
        assertEquals(3, result.get().size());
        assertEquals(flightFromSmallestToMiddleB, result.get().getFirst());
        assertEquals(flightFromMiddleBToMiddleC, result.get().get(1));
        assertEquals(flightFromMiddleCToLargest, result.get().getLast());
    }

    @Test
    void findShortestRoute_whenNoRouteAvailable_shouldReturnEmptyOptional() {
        FlightDto flightFromSmallestToMiddleA = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, smallestCity, middleCityA, 100);
        FlightDto flightFromMiddleAToMiddleB = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, middleCityA, middleCityB, 100);
        FlightDto flightFromMiddleCToLargest = TestDataBuilder.flightDtoWithAirlineAndCitiesAndDistance(sampleAirline, middleCityC, largestCity, 100);

        FlightCatalogBucket flightCatalogBucket = TestDataBuilder.flightCatalogBucketWithFlights(
                flightFromSmallestToMiddleA,
                flightFromMiddleAToMiddleB,
                flightFromMiddleCToLargest
        );

        Optional<List<FlightDto>> result = FlightRouteExplorer.findShortestRoute(flightCatalogBucket, smallestCity.id(), largestCity.id());

        assertTrue(result.isEmpty());
    }
}
