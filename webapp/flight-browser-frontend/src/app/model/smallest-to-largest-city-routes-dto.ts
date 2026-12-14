import {CityDto} from './city-dto';
import {FlightRouteDto} from './flight-route-dto';

export interface SmallestToLargestCityRoutesDto {
  smallestCity: CityDto;
  largestCity: CityDto;
  specificAirlineRoutes: FlightRouteDto[];
  mixedAirlineRoute: FlightRouteDto;
}
