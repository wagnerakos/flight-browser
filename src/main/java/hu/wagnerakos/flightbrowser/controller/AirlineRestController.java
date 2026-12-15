package hu.wagnerakos.flightbrowser.controller;

import hu.wagnerakos.flightbrowser.config.AppConstants;
import hu.wagnerakos.flightbrowser.dto.AirlineDto;
import hu.wagnerakos.flightbrowser.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_ROOT + "/airlines")
public class AirlineRestController {

    private final DataStore dataStore;

    @Autowired
    public AirlineRestController(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    @GetMapping
    public PagedModel<AirlineDto> getAirlines(Pageable pageable) {
        Page<AirlineDto> airlinePage = dataStore.getAirlines(pageable);
        return new PagedModel<>(airlinePage);
    }

    @GetMapping("/{id}")
    public AirlineDto getById(@PathVariable String id) {
        return dataStore.getAirlineById(id);
    }
}
