import {Component, input, signal} from '@angular/core';
import {httpResource} from '@angular/common/http';
import {RouterLink} from '@angular/router';
import {MatProgressSpinner} from '@angular/material/progress-spinner';
import {MatTableModule} from '@angular/material/table';
import {MatPaginator, PageEvent} from '@angular/material/paginator';
import {MatFormField, MatLabel} from '@angular/material/input';
import {MatOption, MatSelect} from '@angular/material/select';
import {MatButton} from '@angular/material/button';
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
    MatSelect,
    MatOption,
    MatButton,
    DurationDisplayPipePipe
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
      `&departureCityId=${this.selectedDepartureCityId() ?? ''}` +
      `&destinationCityId=${this.selectedDestinationCityId() ?? ''}`
  );
  selectedDepartureCityId = signal<string | undefined>(undefined);
  selectedDestinationCityId = signal<string | undefined>(undefined);
  pageIndex = signal(0);
  pageSize = signal(10);
  columns = ['departureCity', 'destinationCity', 'airline', 'durationMinute', 'distanceKm'];

  handlePageEvent(pageEvent: PageEvent): void {
    this.pageIndex.set(pageEvent.pageIndex);
    this.pageSize.set(pageEvent.pageSize);
  }

  resetPageIndex(): void {
    this.pageIndex.set(0);
  }
}
