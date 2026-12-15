package hu.wagnerakos.flightbrowser.controller;

import hu.wagnerakos.flightbrowser.config.AppConstants;
import hu.wagnerakos.flightbrowser.dto.CityDto;
import hu.wagnerakos.flightbrowser.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(AppConstants.API_ROOT + "/cities")
public class CityRestController {

    private final DataStore dataStore;

    @Autowired
    public CityRestController(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    @GetMapping
    public PagedModel<CityDto> getCities(Pageable pageable) {
        Page<CityDto> cityPage = dataStore.getCities(pageable);
        return new PagedModel<>(cityPage);
    }

    @GetMapping("/all")
    public List<CityDto> getAllCities() {
        return dataStore.getAllCities();
    }
}
