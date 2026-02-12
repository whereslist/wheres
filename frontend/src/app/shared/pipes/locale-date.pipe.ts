import { Pipe, PipeTransform } from '@angular/core';
import { LocalStorageService } from '../../shared/data-access/local-storage.service';

@Pipe({
    standalone: true,
    name: 'localeDate',
    pure: false
})
export class LocaleDatePipe implements PipeTransform {
    constructor(private localStorage: LocalStorageService) { }

    transform(value: Date | string | number | null | undefined, format: string = 'datetime'): string {
        if (value == null) return '';
        const date = typeof value === 'string' || typeof value === 'number' ? new Date(value) : value;
        const wsLang = this.localStorage.getItem('ws_lang') || (navigator.languages ? navigator.languages[0] : navigator.language);
        const locale = wsLang || 'en-US';

        const opts = this.optionsFor(format);
        try {
            return new Intl.DateTimeFormat(locale, opts).format(date as Date);
        } catch (e) {
            // fallback to ISO string
            return date.toString();
        }
    }

    private optionsFor(format: string): Intl.DateTimeFormatOptions {
        switch (format) {
            case 'weekdayDayMonth':
                return { weekday: 'long', day: '2-digit', month: '2-digit' } as Intl.DateTimeFormatOptions;
            case 'time':
                return { hour: '2-digit', minute: '2-digit', hour12: false } as Intl.DateTimeFormatOptions;
            case 'monthShort':
                return { month: 'short' } as Intl.DateTimeFormatOptions;
            case 'day':
                return { day: '2-digit' } as Intl.DateTimeFormatOptions;
            case 'weekdayDayMonthTime':
                return { weekday: 'long', day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit', hour12: false } as Intl.DateTimeFormatOptions;
            default:
                return { year: 'numeric', month: 'short', day: '2-digit' } as Intl.DateTimeFormatOptions;
        }
    }
}
