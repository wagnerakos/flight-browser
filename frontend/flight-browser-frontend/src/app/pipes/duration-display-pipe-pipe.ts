import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'durationDisplayPipe',
})
export class DurationDisplayPipePipe implements PipeTransform {

  transform(durationMinute: number): unknown {
    let displayValue = '';
    if (durationMinute >= 60) {
      displayValue += Math.trunc(durationMinute / 60) + ' óra ';
    }
    const minuteRemainder = durationMinute % 60;
    if (minuteRemainder > 0) {
      displayValue += minuteRemainder;
      displayValue += ' perc';
    }
    return displayValue.trim();
  }
}
