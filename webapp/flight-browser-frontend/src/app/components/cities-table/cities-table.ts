import {Component, signal} from '@angular/core';
import {httpResource} from '@angular/common/http';
import {MatTableModule} from '@angular/material/table';
import {MatPaginator, PageEvent} from '@angular/material/paginator';
import {MatProgressSpinner} from '@angular/material/progress-spinner';
import {environment} from '../../../environments/environment';
import {PageDto} from '../../model/page-dto';
import {CityDto} from '../../model/city-dto';

@Component({
  imports: [
    MatProgressSpinner,
    MatTableModule,
    MatPaginator
  ],
  selector: 'app-cities-table',
  styleUrl: './cities-table.scss',
  templateUrl: './cities-table.html',
})
export class CitiesTable {
  citiesPageResource = httpResource<PageDto<CityDto>>(() => `${environment.apiUrl}/cities?page=${this.pageIndex()}&size=${this.pageSize()}`);
  pageIndex = signal(0);
  pageSize = signal(10);
  columns = ['name', 'population'];

  handlePageEvent(pageEvent: PageEvent): void {
    this.pageIndex.set(pageEvent.pageIndex);
    this.pageSize.set(pageEvent.pageSize);
  }
}
