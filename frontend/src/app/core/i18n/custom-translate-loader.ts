import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { TranslateLoader } from '@ngx-translate/core';

export class CustomTranslateLoader implements TranslateLoader {
    constructor(private http: HttpClient, private prefix = './assets/i18n/', private suffix = '.json') { }

    getTranslation(lang: string): Observable<any> {
        const regionalPath = `${this.prefix}${lang}${this.suffix}`;
        return this.http.get(regionalPath).pipe(
            catchError(() => {
                const base = lang.split('-')[0];
                if (!base || base === lang) return of({});
                const basePath = `${this.prefix}${base}${this.suffix}`;
                return this.http.get(basePath).pipe(catchError(() => of({})));
            })
        );
    }
}
