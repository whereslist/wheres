import {Component, inject, OnInit} from '@angular/core';
import {ActivatedRoute, NavigationEnd, Router, RouterOutlet} from '@angular/router';
import {CommonModule} from "@angular/common";
import {SharedAccountService} from "./account/data-access/shared-account.service";
import {LocalStorageService} from "./shared/data-access/local-storage.service";
import {map, mergeMap} from "rxjs";
import {filter} from "rxjs/operators";
import {MainLayoutComponent} from "./layouts/ui/main-layout/main-layout.component";
import {PublicLayoutComponent} from "./layouts/ui/public-layout/public-layout.component";
import {SettingsLayoutComponent} from "./layouts/ui/settings-layout/settings-layout.component";

@Component({
  selector: 'app-root',
  imports: [
    CommonModule,
    MainLayoutComponent,
    PublicLayoutComponent,
    RouterOutlet,
    SettingsLayoutComponent
  ],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  private sharedAccountService = inject(SharedAccountService);
  private localStorageService = inject(LocalStorageService);
  private router = inject(Router);
  private activatedRoute = inject(ActivatedRoute);

  layout: 'main' | 'public' | 'settings' | null = null;

  ngOnInit() {
    this.sharedAccountService.user$.subscribe(user => {
      if (user?.user.accountPreference?.language.languageCode != null) {
        this.localStorageService.setItem('ws_lang', user!.user.accountPreference.language.languageCode);
      }
    });

    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map(() => {
        let route = this.activatedRoute;
        while (route.firstChild) {
          route = route.firstChild;
        }
        return route;
      }),
      mergeMap(route => route.data)
    ).subscribe(data => {
      this.layout = data?.['layout'] ?? null;
    });
  }
}
