package hu.wagnerakos.flightbrowser.testdata;

import hu.wagnerakos.flightbrowser.dto.AirlineDto;
import hu.wagnerakos.flightbrowser.dto.CityDto;
import hu.wagnerakos.flightbrowser.dto.FlightDto;
import hu.wagnerakos.flightbrowser.entity.Airline;
import hu.wagnerakos.flightbrowser.entity.City;
import hu.wagnerakos.flightbrowser.entity.Flight;
import hu.wagnerakos.flightbrowser.store.catalog.FlightCatalogBucket;

import java.util.UUID;

public class TestDataBuilder {

    private TestDataBuilder() {}

    public static Airline randomAirline() {
        Airline airline = new Airline();
        airline.setId(UUID.randomUUID().toString());
        airline.setName("mock_airline");
        return airline;
    }

    public static AirlineDto randomAirlineDto() {
        return new AirlineDto(
                UUID.randomUUID().toString(),
                "mock_airline"
        );
    }

    public static City randomCityWithPopulation(int population) {
        City city = new City();
        city.setId(UUID.randomUUID().toString());
        city.setName("mock_city");
        city.setPopulation(population);
        return city;
    }

    public static CityDto randomCityDto() {
        return new CityDto(
                UUID.randomUUID().toString(),
                "mock_city",
                0
        );
    }

    public static Flight flightWithAirlineAndCities(Airline airline, City departureCity, City destinationCity) {
        Flight flight = new Flight();
        flight.setId(UUID.randomUUID().toString());
        flight.setAirline(airline);
        flight.setDepartureCity(departureCity);
        flight.setDestinationCity(destinationCity);
        return flight;
    }

    public static FlightDto flightDtoWithAirlineAndCitiesAndDistance(AirlineDto airline, CityDto departureCity, CityDto destinationCity, int distance) {
        return new FlightDto(
                UUID.randomUUID().toString(),
                airline,
                departureCity,
                destinationCity,
                0,
                distance
        );
    }

    public static FlightCatalogBucket flightCatalogBucketWithFlights(FlightDto... flights) {
        FlightCatalogBucket flightCatalogBucket = new FlightCatalogBucket();
        for (FlightDto flightDto : flights) {
            flightCatalogBucket.appendFlight(flightDto);
        }
        return flightCatalogBucket;
    }
}
