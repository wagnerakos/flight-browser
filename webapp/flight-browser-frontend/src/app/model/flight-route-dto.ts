import {AirlineDto} from './airline-dto';
import {FlightDto} from './flight-dto';

export interface FlightRouteDto {
  specificAirline: AirlineDto;
  flightChain: FlightDto[];
  sumDistanceKm: number;
  sumDurationMinute: number;
}
