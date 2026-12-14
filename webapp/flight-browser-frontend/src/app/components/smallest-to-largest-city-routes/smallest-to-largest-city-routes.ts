import {Component} from '@angular/core';
import {httpResource} from '@angular/common/http';
import {NgTemplateOutlet} from '@angular/common';
import {environment} from '../../../environments/environment';
import {SmallestToLargestCityRoutesDto} from '../../model/smallest-to-largest-city-routes-dto';
import {MatProgressSpinner} from '@angular/material/progress-spinner';
import {DurationDisplayPipePipe} from '../../pipes/duration-display-pipe-pipe';
import {
  MatAccordion,
  MatExpansionPanel, MatExpansionPanelDescription,
  MatExpansionPanelHeader,
  MatExpansionPanelTitle
} from '@angular/material/expansion';

@Component({
  imports: [
    NgTemplateOutlet,
    MatProgressSpinner,
    DurationDisplayPipePipe,
    MatAccordion,
    MatExpansionPanel,
    MatExpansionPanelHeader,
    MatExpansionPanelTitle,
    MatExpansionPanelDescription
  ],
  selector: 'app-smallest-to-largest-city-routes',
  styleUrl: './smallest-to-largest-city-routes.scss',
  templateUrl: './smallest-to-largest-city-routes.html',
})
export class SmallestToLargestCityRoutes {
  smallestToLargestCityRoutesResource = httpResource<SmallestToLargestCityRoutesDto>(() => `${environment.apiUrl}/flights/smallest-to-largest-city-routes`);
}
