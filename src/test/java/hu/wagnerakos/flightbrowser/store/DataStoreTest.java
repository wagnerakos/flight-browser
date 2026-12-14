package hu.wagnerakos.flightbrowser.store;

import hu.wagnerakos.flightbrowser.dto.AirlineDto;
import hu.wagnerakos.flightbrowser.dto.CityDto;
import hu.wagnerakos.flightbrowser.dto.FlightDto;
import hu.wagnerakos.flightbrowser.dto.SmallestToLargestCityRoutesDto;
import hu.wagnerakos.flightbrowser.entity.Airline;
import hu.wagnerakos.flightbrowser.entity.City;
import hu.wagnerakos.flightbrowser.entity.Flight;
import hu.wagnerakos.flightbrowser.helper.FlightRouteExplorer;
import hu.wagnerakos.flightbrowser.repository.AirlineRepository;
import hu.wagnerakos.flightbrowser.repository.CityRepository;
import hu.wagnerakos.flightbrowser.repository.FlightRepository;
import hu.wagnerakos.flightbrowser.store.catalog.FlightCatalogBucket;
import hu.wagnerakos.flightbrowser.testdata.TestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataStoreTest {

    private final Pageable samplePageable = Pageable.ofSize(1);

    private final City smallestCity = TestDataBuilder.randomCityWithPopulation(10);
    private final City middleCity = TestDataBuilder.randomCityWithPopulation(50);
    private final City largestCity = TestDataBuilder.randomCityWithPopulation(100);

    private final List<Airline> airlineRepositoryMockItems = List.of(
            TestDataBuilder.randomAirline(),
            TestDataBuilder.randomAirline(),
            TestDataBuilder.randomAirline()
    );

    private final List<City> cityRepositoryMockItems = List.of(
            smallestCity,
            middleCity,
            largestCity
    );

    private final List<Flight> flightRepositoryMockItems = List.of(
            TestDataBuilder.flightWithAirlineAndCities(airlineRepositoryMockItems.getFirst(), smallestCity, largestCity),
            TestDataBuilder.flightWithAirlineAndCities(airlineRepositoryMockItems.getFirst(), smallestCity, middleCity),
            TestDataBuilder.flightWithAirlineAndCities(airlineRepositoryMockItems.getFirst(), middleCity, largestCity),
            TestDataBuilder.flightWithAirlineAndCities(airlineRepositoryMockItems.get(1), largestCity, smallestCity),
            TestDataBuilder.flightWithAirlineAndCities(airlineRepositoryMockItems.getLast(), smallestCity, largestCity),
            TestDataBuilder.flightWithAirlineAndCities(airlineRepositoryMockItems.getLast(), middleCity, smallestCity)
    );

    private DataStore dataStore;

    @BeforeEach
    void setUp() {
        AirlineRepository airlineRepository = mock(AirlineRepository.class);
        when(airlineRepository.findAll()).thenReturn(airlineRepositoryMockItems);

        CityRepository cityRepository = mock(CityRepository.class);
        when(cityRepository.findAll()).thenReturn(cityRepositoryMockItems);

        FlightRepository flightRepository = mock(FlightRepository.class);
        when(flightRepository.findAll()).thenReturn(flightRepositoryMockItems);

        // Ebben a kontextusban nem cél a FlightRouteExplorer működését tesztelni (neki van saját tesztje),
        // csak azt cél tesztelni, hogy a DataStore megfelelő paraméterekkel hívja-e a FlightRouteExplorer-t.
        // Emiatt a FlightRouteExplorer mockolt, és mindig a paraméterül kapott összes járatot visszaadja,
        // hogy a paraméterezést lehessen validálni.
        try (MockedStatic<FlightRouteExplorer> mockedFlightRouteExplorer = mockStatic(FlightRouteExplorer.class)) {
            when(FlightRouteExplorer.findShortestRoute(any(), any(), any()))
                    .thenAnswer(
                            invocation -> Optional.ofNullable(
                                    ((FlightCatalogBucket) invocation.getArgument(0))
                                            .getFlightsByOptionalFilters(null, null)
                            )
                    );

            dataStore = new DataStore(airlineRepository, cityRepository, flightRepository);
        }
    }

    @Test
    void getAirlines_shouldReturnPageCorrespondingToGivenPageable() {
        Page<AirlineDto> resultPage = dataStore.getAirlines(samplePageable);

        assertEquals(airlineRepositoryMockItems.size(), resultPage.getTotalElements());
        assertEquals(samplePageable.getPageSize(), resultPage.getContent().size());
    }

    @Test
    void getAirlineById_shouldReturnAirlineCorrespondingToGivenId() {
        Airline sampleAirline = airlineRepositoryMockItems.getFirst();

        AirlineDto resultAirline = dataStore.getAirlineById(sampleAirline.getId());

        assertEquals(sampleAirline.getId(), resultAirline.id());
    }

    @Test
    void getCities_shouldReturnPageCorrespondingToGivenPageable() {
        Page<CityDto> resultPage = dataStore.getCities(samplePageable);

        assertEquals(cityRepositoryMockItems.size(), resultPage.getTotalElements());
        assertEquals(samplePageable.getPageSize(), resultPage.getContent().size());
    }

    @Test
    void getAllCities_shouldReturnAllItemsOfRepository() {
        List<CityDto> result = dataStore.getAllCities();

        assertEquals(cityRepositoryMockItems.size(), result.size());
        Set<String> resultCityIds = result.stream().map(CityDto::id).collect(Collectors.toSet());
        cityRepositoryMockItems.forEach(city -> assertTrue(resultCityIds.contains(city.getId())));
    }

    @Test
    void getFlightsByOptionalFilters_shouldReturnPageCorrespondingToGivenPageable() {
        Page<FlightDto> resultPage = dataStore.getFlightsByOptionalFilters(
                samplePageable,
                null,
                null,
                null
        );

        assertEquals(flightRepositoryMockItems.size(), resultPage.getTotalElements());
        assertEquals(samplePageable.getPageSize(), resultPage.getContent().size());
    }

    @Test
    void getFlightsByOptionalFilters_whenNoFilter_shouldReturnAllFlights() {
        Page<FlightDto> resultPage = dataStore.getFlightsByOptionalFilters(
                Pageable.ofSize(flightRepositoryMockItems.size()),
                null,
                null,
                null
        );

        assertEquals(flightRepositoryMockItems.size(), resultPage.getTotalElements());
    }

    @Test
    void getFlightsByOptionalFilters_whenAirlineFilter_shouldReturnOnlyMatchingFlights() {
        String airlineIdFilter = airlineRepositoryMockItems.getFirst().getId();
        long matchingFlightCount = flightRepositoryMockItems.stream()
                .filter(flight -> flight.getAirline().getId().equals(airlineIdFilter))
                .count();

        Page<FlightDto> resultPage = dataStore.getFlightsByOptionalFilters(
                Pageable.ofSize((int) matchingFlightCount),
                airlineIdFilter,
                null,
                null
        );

        assertEquals(matchingFlightCount, resultPage.getTotalElements());
        resultPage.getContent().forEach(flight -> assertEquals(airlineIdFilter, flight.airline().id()));
    }

    @Test
    void getFlightsByOptionalFilters_whenDepartureCityFilter_shouldReturnOnlyMatchingFlights() {
        String departureCityIdFilter = cityRepositoryMockItems.getFirst().getId();
        long matchingFlightCount = flightRepositoryMockItems.stream()
                .filter(flight -> flight.getDepartureCity().getId().equals(departureCityIdFilter))
                .count();

        Page<FlightDto> resultPage = dataStore.getFlightsByOptionalFilters(
                Pageable.ofSize((int) matchingFlightCount),
                null,
                departureCityIdFilter,
                null
        );

        assertEquals(matchingFlightCount, resultPage.getTotalElements());
        resultPage.getContent().forEach(flight -> assertEquals(departureCityIdFilter, flight.departureCity().id()));
    }

    @Test
    void getFlightsByOptionalFilters_whenDestinationCityFilter_shouldReturnOnlyMatchingFlights() {
        String destinationCityIdFilter = cityRepositoryMockItems.getFirst().getId();
        long matchingFlightCount = flightRepositoryMockItems.stream()
                .filter(flight -> flight.getDestinationCity().getId().equals(destinationCityIdFilter))
                .count();

        Page<FlightDto> resultPage = dataStore.getFlightsByOptionalFilters(
                Pageable.ofSize((int) matchingFlightCount),
                null,
                null,
                destinationCityIdFilter
        );

        assertEquals(matchingFlightCount, resultPage.getTotalElements());
        resultPage.getContent().forEach(flight -> assertEquals(destinationCityIdFilter, flight.destinationCity().id()));
    }

    @Test
    void getFlightsByOptionalFilters_whenDepartureAndDestinationCityFilter_shouldReturnOnlyMatchingFlights() {
        String departureCityIdFilter = cityRepositoryMockItems.getFirst().getId();
        String destinationCityIdFilter = cityRepositoryMockItems.getLast().getId();
        long matchingFlightCount = flightRepositoryMockItems.stream()
                .filter(
                        flight -> flight.getDepartureCity().getId().equals(departureCityIdFilter)
                                && flight.getDestinationCity().getId().equals(destinationCityIdFilter)
                )
                .count();

        Page<FlightDto> resultPage = dataStore.getFlightsByOptionalFilters(
                Pageable.ofSize((int) matchingFlightCount),
                null,
                departureCityIdFilter,
                destinationCityIdFilter
        );

        assertEquals(matchingFlightCount, resultPage.getTotalElements());
        resultPage.getContent().forEach(flight -> {
            assertEquals(departureCityIdFilter, flight.departureCity().id());
            assertEquals(destinationCityIdFilter, flight.destinationCity().id());
        });
    }

    @Test
    void getFlightsByOptionalFilters_whenAirlineAndDepartureAndDestinationCityFilter_shouldReturnOnlyMatchingFlights() {
        String airlineIdFilter = airlineRepositoryMockItems.getFirst().getId();
        String departureCityIdFilter = cityRepositoryMockItems.getFirst().getId();
        String destinationCityIdFilter = cityRepositoryMockItems.getLast().getId();
        long matchingFlightCount = flightRepositoryMockItems.stream()
                .filter(
                        flight -> flight.getAirline().getId().equals(airlineIdFilter)
                                && flight.getDepartureCity().getId().equals(departureCityIdFilter)
                                && flight.getDestinationCity().getId().equals(destinationCityIdFilter)
                )
                .count();

        Page<FlightDto> resultPage = dataStore.getFlightsByOptionalFilters(
                Pageable.ofSize((int) matchingFlightCount),
                airlineIdFilter,
                departureCityIdFilter,
                destinationCityIdFilter
        );

        assertEquals(matchingFlightCount, resultPage.getTotalElements());
        resultPage.getContent().forEach(flight -> {
            assertEquals(airlineIdFilter, flight.airline().id());
            assertEquals(departureCityIdFilter, flight.departureCity().id());
            assertEquals(destinationCityIdFilter, flight.destinationCity().id());
        });
    }

    @Test
    void getSmallestToLargestCityRoutes_shouldReturnProperDataBasedOnRepositoryItems() {
        SmallestToLargestCityRoutesDto result = dataStore.getSmallestToLargestCityRoutes();

        assertEquals(smallestCity.getId(), result.smallestCity().id());
        assertEquals(largestCity.getId(), result.largestCity().id());
        assertEquals(airlineRepositoryMockItems.size(), result.specificAirlineRoutes().size());
        result.specificAirlineRoutes().forEach(route -> {
            assertNotNull(route.specificAirline());
            if (route.flightChain() != null) {
                assertTrue(route.flightChain().stream().allMatch(flight -> flight.airline().id().equals(route.specificAirline().id())));
            }
        });
        assertNull(result.mixedAirlineRoute().specificAirline());
        assertNotNull(result.mixedAirlineRoute().flightChain());
        assertEquals(flightRepositoryMockItems.size(), result.mixedAirlineRoute().flightChain().size());
    }
}
