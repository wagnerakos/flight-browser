import {AirlineDto} from './airline-dto';
import {CityDto} from './city-dto';

export interface FlightDto {
  id: string;
  airline: AirlineDto;
  departureCity: CityDto;
  destinationCity: CityDto;
  durationMinute: number;
  distanceKm: number;
}
