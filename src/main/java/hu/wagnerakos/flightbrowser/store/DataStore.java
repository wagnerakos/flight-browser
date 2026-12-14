package hu.wagnerakos.flightbrowser.store;

import hu.wagnerakos.flightbrowser.dto.*;
import hu.wagnerakos.flightbrowser.entity.Airline;
import hu.wagnerakos.flightbrowser.entity.City;
import hu.wagnerakos.flightbrowser.entity.Flight;
import hu.wagnerakos.flightbrowser.helper.FlightRouteExplorer;
import hu.wagnerakos.flightbrowser.repository.AirlineRepository;
import hu.wagnerakos.flightbrowser.repository.CityRepository;
import hu.wagnerakos.flightbrowser.repository.FlightRepository;
import hu.wagnerakos.flightbrowser.store.catalog.FlightCatalog;
import hu.wagnerakos.flightbrowser.store.catalog.FlightCatalogBucket;
import hu.wagnerakos.flightbrowser.store.catalog.SimpleEntityCatalog;
import jakarta.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Comparator;
import java.util.List;

@Component
public class DataStore {

    private static final Logger log = LoggerFactory.getLogger(DataStore.class);

    private final SimpleEntityCatalog<AirlineDto> airlineCatalog = new SimpleEntityCatalog<>();
    private final SimpleEntityCatalog<CityDto> cityCatalog = new SimpleEntityCatalog<>();
    private final FlightCatalog flightCatalog = new FlightCatalog();
    private final SmallestToLargestCityRoutesDto smallestToLargestCityRoutes;

    @Autowired
    public DataStore(AirlineRepository airlineRepository,
                     CityRepository cityRepository,
                     FlightRepository flightRepository) {
        log.info("DataStore initialization started...");
        StopWatch stopWatch = new StopWatch("DataStore initialization");
        stopWatch.start();

        airlineRepository.findAll()
                .stream()
                .map(this::mapAirlineToDto)
                .forEach(airlineCatalog::appendItem);

        cityRepository.findAll()
                .stream()
                .map(this::mapCityToDto)
                .forEach(cityCatalog::appendItem);

        flightRepository.findAll()
                .stream()
                .map(this::mapFlightToDto)
                .forEach(flightCatalog::appendFlight);

        this.smallestToLargestCityRoutes = initSmallestToLargestCityRoutes();

        stopWatch.stop();
        log.info("DataStore initialization finished in {} sec", stopWatch.getTotalTimeSeconds());
    }

    public Page<AirlineDto> getAirlines(Pageable pageable) {
        return airlineCatalog.getPage(pageable);
    }

    public AirlineDto getAirlineById(String id) {
        return airlineCatalog.itemsById().get(id);
    }

    public Page<CityDto> getCities(Pageable pageable) {
        return cityCatalog.getPage(pageable);
    }

    public List<CityDto> getAllCities() {
        return cityCatalog.getAll();
    }

    public Page<FlightDto> getFlightsByOptionalFilters(Pageable pageable,
                                                       @Nullable String airlineId,
                                                       @Nullable String departureCityId,
                                                       @Nullable String destinationCityId) {

        List<FlightDto> filteredFlights = flightCatalog.getFlightsByOptionalFilters(airlineId, departureCityId, destinationCityId);

        List<FlightDto> filteredFlightsSlice = filteredFlights.stream()
                .skip(pageable.getOffset())
                .limit(pageable.getPageSize())
                .toList();

        return new PageImpl<>(filteredFlightsSlice, pageable, filteredFlights.size());
    }

    public SmallestToLargestCityRoutesDto getSmallestToLargestCityRoutes() {
        return this.smallestToLargestCityRoutes;
    }


    // ----- Inicializáló metódusok -----

    private AirlineDto mapAirlineToDto(Airline airline) {
        return new AirlineDto(airline.getId(), airline.getName());
    }

    private CityDto mapCityToDto(City city) {
        return new CityDto(city.getId(), city.getName(), city.getPopulation());
    }

    private FlightDto mapFlightToDto(Flight flight) {
        return new FlightDto(
                flight.getId(),
                airlineCatalog.itemsById().get(flight.getAirline().getId()),
                cityCatalog.itemsById().get(flight.getDepartureCity().getId()),
                cityCatalog.itemsById().get(flight.getDestinationCity().getId()),
                flight.getDurationMinute(),
                flight.getDistanceKm()
        );
    }

    private SmallestToLargestCityRoutesDto initSmallestToLargestCityRoutes() {
        List<CityDto> citiesSortedByPopulation = cityCatalog.getAll()
                .stream()
                .sorted(Comparator.comparingInt(CityDto::population))
                .toList();
        CityDto smallestCity = citiesSortedByPopulation.getFirst();
        CityDto largestCity = citiesSortedByPopulation.getLast();
        List<FlightRouteDto> specificAirlineRoutes = airlineCatalog.itemsById()
                .values()
                .stream()
                .map(airline -> findShortestRoute(airline, smallestCity, largestCity))
                .toList();
        FlightRouteDto mixedAirlineRoute = findShortestRoute(null, smallestCity, largestCity);
        return new SmallestToLargestCityRoutesDto(smallestCity, largestCity, specificAirlineRoutes, mixedAirlineRoute);
    }

    private FlightRouteDto findShortestRoute(@Nullable AirlineDto specificAirline, CityDto startingCity, CityDto targetCity) {
        FlightCatalogBucket flightCatalogBucket =
                specificAirline != null
                        ? flightCatalog.getAirlineBucket(specificAirline.id())
                        : flightCatalog.getMixedAirlineBucket();

        return FlightRouteExplorer.findShortestRoute(flightCatalogBucket, startingCity.id(), targetCity.id())
                .map(flightChain -> FlightRouteDto.withFlightChain(specificAirline, flightChain))
                .orElseGet(() -> FlightRouteDto.noRoute(specificAirline));
    }
}
