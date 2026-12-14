import {Component, signal} from '@angular/core';
import {httpResource} from '@angular/common/http';
import {RouterLink} from '@angular/router';
import {MatTableModule} from '@angular/material/table';
import {MatProgressSpinner} from '@angular/material/progress-spinner';
import {MatPaginator, PageEvent} from '@angular/material/paginator';
import {MatButton} from '@angular/material/button';
import {environment} from '../../../environments/environment';
import {PageDto} from '../../model/page-dto';
import {AirlineDto} from '../../model/airline-dto';

@Component({
  imports: [
    MatProgressSpinner,
    MatTableModule,
    MatPaginator,
    MatButton,
    RouterLink
  ],
  selector: 'app-airlines-table',
  styleUrl: './airlines-table.scss',
  templateUrl: './airlines-table.html',
})
export class AirlinesTable {
  airlinesPageResource = httpResource<PageDto<AirlineDto>>(() => `${environment.apiUrl}/airlines?page=${this.pageIndex()}&size=${this.pageSize()}`);
  pageIndex = signal(0);
  pageSize = signal(10);
  columns = ['name', 'actions'];

  handlePageEvent(pageEvent: PageEvent): void {
    this.pageIndex.set(pageEvent.pageIndex);
    this.pageSize.set(pageEvent.pageSize);
  }
}
