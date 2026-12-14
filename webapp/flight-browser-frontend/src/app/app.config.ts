import {ApplicationConfig, provideBrowserGlobalErrorListeners} from '@angular/core';
import {provideRouter, withComponentInputBinding} from '@angular/router';
import {MatPaginatorIntl} from '@angular/material/paginator';
import {routes} from './app.routes';
import {HunPaginatorIntl} from './services/hun-paginator-intl';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    { provide: MatPaginatorIntl, useClass: HunPaginatorIntl }
  ]
};
