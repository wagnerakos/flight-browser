import {Component, computed, ElementRef, input, signal, viewChild} from '@angular/core';
import {httpResource} from '@angular/common/http';
import {RouterLink} from '@angular/router';
import {MatProgressSpinner} from '@angular/material/progress-spinner';
import {MatTableModule} from '@angular/material/table';
import {MatPaginator, PageEvent} from '@angular/material/paginator';
import {MatFormField, MatInput, MatLabel} from '@angular/material/input';
import {MatOption} from '@angular/material/select';
import {MatButton} from '@angular/material/button';
import {MatAutocompleteModule, MatAutocompleteSelectedEvent} from '@angular/material/autocomplete';
import {environment} from '../../../environments/environment';
import {PageDto} from '../../model/page-dto';
import {FlightDto} from '../../model/flight-dto';
import {CityDto} from '../../model/city-dto';
import {AirlineDto} from '../../model/airline-dto';
import {DurationDisplayPipePipe} from '../../pipes/duration-display-pipe-pipe';

@Component({
  imports: [
    RouterLink,
    MatProgressSpinner,
    MatTableModule,
    MatPaginator,
    MatFormField,
    MatLabel,
    MatOption,
    MatButton,
    DurationDisplayPipePipe,
    MatAutocompleteModule,
    MatInput
  ],
  selector: 'app-flights-table',
  styleUrl: './flights-table.scss',
  templateUrl: './flights-table.html',
})
export class FlightsTable {
  airlineId = input<string>();

  airlineResource = httpResource<AirlineDto>(() => this.airlineId() ? `${environment.apiUrl}/airlines/${this.airlineId()}` : undefined);
  citiesResource = httpResource<CityDto[]>(() => `${environment.apiUrl}/cities/all`);
  flightsPageResource = httpResource<PageDto<FlightDto>>(
    () => `${environment.apiUrl}/flights?` +
      `page=${this.pageIndex()}` +
      `&size=${this.pageSize()}` +
      `&airlineId=${this.airlineId() ?? ''}` +
      `&departureCityId=${this.selectedDepartureCity()?.id ?? ''}` +
      `&destinationCityId=${this.selectedDestinationCity()?.id ?? ''}`
  );

  selectedDepartureCity = signal<CityDto | undefined>(undefined);
  selectedDestinationCity = signal<CityDto | undefined>(undefined);
  pageIndex = signal(0);
  pageSize = signal(10);

  departureCityInput = viewChild.required<ElementRef<HTMLInputElement>>('departureCityInput');
  departureCityInputText = signal('');
  filteredDepartureCities = computed<CityDto[]>(() => this.filterCities(this.departureCityInputText().toLowerCase()));

  destinationCityInput = viewChild.required<ElementRef<HTMLInputElement>>('destinationCityInput');
  destinationCityInputText = signal('');
  filteredDestinationCities = computed<CityDto[]>(() => this.filterCities(this.destinationCityInputText().toLowerCase()));

  columns = ['departureCity', 'destinationCity', 'airline', 'durationMinute', 'distanceKm'];

  handlePageEvent(pageEvent: PageEvent): void {
    this.pageIndex.set(pageEvent.pageIndex);
    this.pageSize.set(pageEvent.pageSize);
  }

  departureCitySelected(event: MatAutocompleteSelectedEvent): void {
    const selectedCity = event.option.value as CityDto;
    this.selectedDepartureCity.set(selectedCity);
    this.departureCityInput().nativeElement.value = selectedCity?.name ?? '';
    // a szűrést megszüntetjük, a listát lenyitva újra minden elem látszódjon.
    this.departureCityInputText.set('')
    this.pageIndex.set(0);
  }

  destinationCitySelected(event: MatAutocompleteSelectedEvent): void {
    const selectedCity = event.option.value as CityDto;
    this.selectedDestinationCity.set(selectedCity);
    this.destinationCityInput().nativeElement.value = selectedCity?.name ?? '';
    // a szűrést megszüntetjük, a listát lenyitva újra minden elem látszódjon.
    this.destinationCityInputText.set('')
    this.pageIndex.set(0);
  }

  private filterCities(filterValue: string): CityDto[] {
    if (this.citiesResource.hasValue()) {
      return filterValue
        ? this.citiesResource.value().filter(city => city.name.toLowerCase().startsWith(filterValue))
        : this.citiesResource.value();
    } else {
      return [];
    }
  }
}
