import {Routes} from '@angular/router';
import {AirlinesTable} from './components/airlines-table/airlines-table';
import {CitiesTable} from './components/cities-table/cities-table';
import {FlightsTable} from './components/flights-table/flights-table';
import {
  SmallestToLargestCityRoutes
} from './components/smallest-to-largest-city-routes/smallest-to-largest-city-routes';

export const routes: Routes = [
  { path: '', redirectTo: 'airlines', pathMatch: 'full' },
  { path: 'airlines', component: AirlinesTable },
  { path: 'airlines/:airlineId/flights', component: FlightsTable },
  { path: 'cities', component: CitiesTable },
  { path: 'flights', component: FlightsTable },
  { path: 'smallest-to-largest-city-routes', component: SmallestToLargestCityRoutes },
];
