import { Location } from '@angular/common';
import { Injectable } from '@angular/core';
import { NavigationEnd, Router, Event, NavigationStart } from '@angular/router';
import { filter } from 'rxjs/operators';

@Injectable({
    providedIn: 'root'
})
export class NavigationService {
    private previousUrl: string = '';

    constructor(private router: Router, private location: Location) {
        this.router.events.pipe(
            filter((event: Event): event is NavigationEnd => event instanceof NavigationEnd)
        ).subscribe((event: NavigationEnd) => {
            this.previousUrl = event.urlAfterRedirects;
        });
    }

    public goBack(): void {
        if (this.previousUrl === '') {
            console.log(this.previousUrl);
            this.router.navigate(['/']);
        } else {
            this.location.back();
        }
    }

}