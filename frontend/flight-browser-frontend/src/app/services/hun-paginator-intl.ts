import {Service} from '@angular/core';
import {MatPaginatorIntl} from '@angular/material/paginator';
import {Subject} from 'rxjs';

@Service({autoProvided: false})
export class HunPaginatorIntl implements MatPaginatorIntl {
  changes = new Subject<void>();

  itemsPerPageLabel = 'Elemek oldalanként:';
  nextPageLabel = 'Következő oldal';
  previousPageLabel = 'Előző oldal';
  firstPageLabel = 'Első oldal';
  lastPageLabel = 'Utolsó oldal';

  getRangeLabel(page: number, pageSize: number, length: number): string {
    if (length === 0) {
      return `0 / 0`;
    }
    const startIndex = page * pageSize;
    return `${startIndex + 1} – ${Math.min(startIndex + pageSize, length)} / ${length}`;
  }
}
