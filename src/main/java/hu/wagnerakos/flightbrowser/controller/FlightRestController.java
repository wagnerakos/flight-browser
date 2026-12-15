package hu.wagnerakos.flightbrowser.controller;

import hu.wagnerakos.flightbrowser.config.AppConstants;
import hu.wagnerakos.flightbrowser.dto.FlightDto;
import hu.wagnerakos.flightbrowser.dto.SmallestToLargestCityRoutesDto;
import hu.wagnerakos.flightbrowser.store.DataStore;
import jakarta.annotation.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_ROOT + "/flights")
public class FlightRestController {

    private final DataStore dataStore;

    @Autowired
    public FlightRestController(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    @GetMapping
    public PagedModel<FlightDto> getByFilters(Pageable pageable,
                                              @RequestParam(required = false) @Nullable String airlineId,
                                              @RequestParam(required = false) @Nullable String departureCityId,
                                              @RequestParam(required = false) @Nullable String destinationCityId) {
        Page<FlightDto> flightPage = dataStore.getFlightsByOptionalFilters(pageable, airlineId, departureCityId, destinationCityId);
        return new PagedModel<>(flightPage);
    }

    @GetMapping("/smallest-to-largest-city-routes")
    public SmallestToLargestCityRoutesDto getSmallestToLargestCityRoutes() {
        return dataStore.getSmallestToLargestCityRoutes();
    }
}
