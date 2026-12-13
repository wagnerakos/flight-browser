package hu.wagnerakos.flightbrowser.helper;

import hu.wagnerakos.flightbrowser.dto.FlightDto;
import hu.wagnerakos.flightbrowser.store.catalog.FlightCatalogBucket;

import java.util.*;
import java.util.stream.Stream;

public class FlightRouteExplorer {

    private FlightRouteExplorer() {}

    /**
     * Két város közötti legrövidebb utat felfedező metódus.
     *
     * <p>A kiinduló városból indulva megvizsgál minden szomszédot,
     * hogy az adott városba az adott járattal rövidebb úton lehet-e eljutni,
     * mint az eddig ismert legrövidebb út, és nyilvántartja minden városról az oda vezető legrövidebb utat.
     * Minden iterációban összegyűjti azokat a városokat, ahova új legrövidebb utat talált,
     * ezek lesznek a következő iterációban a kiinduló városok, ahonnan elvégzi ugyanezt a szomszéd-vizsgálatot.
     * A ciklus addig folytatódik, amíg az adott iterációban talált valamelyik szomszédhoz új legrövidebb utat
     * (akár új város, akár egy korábban ismert városhoz új legrövidebb út).
     * A ciklus végén a legrövidebb utak nyilvántartásában megtalálható a célvároshoz vezető legrövidebb út, ha létezik.
     *
     * @param flightCatalogBucket A rendelkezésre álló járatok adathalmaza.
     * @param startingCityId A kiinduló város azonosítója.
     * @param targetCityId A célváros azonosítója.
     * @return {@link Optional}, ami a kiinduló városból a célvárosba vezető legrövidebb út járatlistáját tartalmazza, vagy üres ha nincs út.
     */
    public static Optional<List<FlightDto>> findShortestRoute(FlightCatalogBucket flightCatalogBucket,
                                                              String startingCityId,
                                                              String targetCityId) {

        Map<String, ShortestRouteInfo> shortestKnownRoutesToCities = new HashMap<>();
        shortestKnownRoutesToCities.put(startingCityId, new ShortestRouteInfo(Collections.emptyList(), 0));

        Set<String> currentRoundCityIds = Set.of(startingCityId);
        while (!currentRoundCityIds.isEmpty()) {
            Set<String> nextRoundCityIds = new HashSet<>();
            for (String currentCityId : currentRoundCityIds) {
                List<FlightDto> flightsFromCurrentCity = flightCatalogBucket.getAllFlightsByDepartureCityId(currentCityId);
                ShortestRouteInfo routeToCurrentCity = shortestKnownRoutesToCities.get(currentCityId);
                for (FlightDto flight : flightsFromCurrentCity) {
                    ShortestRouteInfo shortestKnownRouteToDestination = shortestKnownRoutesToCities.get(flight.destinationCity().id());
                    int newDistanceToDestination = routeToCurrentCity.sumDistanceKm() + flight.distanceKm();
                    if (shortestKnownRouteToDestination == null || newDistanceToDestination < shortestKnownRouteToDestination.sumDistanceKm()) {
                        List<FlightDto> newShortestRouteFlights = Stream.concat(routeToCurrentCity.flightChain().stream(), Stream.of(flight)).toList();
                        shortestKnownRoutesToCities.put(flight.destinationCity().id(), new ShortestRouteInfo(newShortestRouteFlights, newDistanceToDestination));
                        nextRoundCityIds.add(flight.destinationCity().id());
                    }
                }
            }
            currentRoundCityIds = nextRoundCityIds;
        }

        return Optional.ofNullable(
                shortestKnownRoutesToCities.containsKey(targetCityId)
                        ? shortestKnownRoutesToCities.get(targetCityId).flightChain()
                        : null
        );
    }

    private record ShortestRouteInfo(List<FlightDto> flightChain, int sumDistanceKm) {}
}
