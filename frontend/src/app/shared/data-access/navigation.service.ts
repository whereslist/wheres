import {Location} from '@angular/common';
import {inject, Injectable} from '@angular/core';
import {NavigationEnd, Router, Event} from '@angular/router';
import {filter} from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class NavigationService {

  private previousUrl: string = '';
  private router = inject(Router);
  private location = inject(Location);

  constructor() {
    this.router.events.pipe(
      filter((event: Event): event is NavigationEnd => event instanceof NavigationEnd)
    ).subscribe((event: NavigationEnd) => {
      this.previousUrl = event.urlAfterRedirects;
    });
  }

  public back(): void {
    if (this.previousUrl === '') {
      void this.router.navigate(['/']);
    } else {
      this.location.back();
    }
  }

  public navigate(...path: (string | number)[]): void {
    void this.router.navigate(path);
  }

  public navigateWithParams(params: any, ...path: (string | number)[]): void {
    void this.router.navigate([path], {queryParams: params})
  }

  public url(): string {
    return this.router.url;
  }

}
