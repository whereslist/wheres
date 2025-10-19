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
import {LayoutService} from "./layouts/data-access/layout.service";
import {BreakpointObserver, Breakpoints} from "@angular/cdk/layout";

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

  private readonly poem = `
  Est-elle almée ?... aux premières heures bleues
  Se détruira-t-elle comme les fleurs feues ?...
  Devant la splendide étendue où l’on sente
  Souffler la ville énormément florissante !

  C’est trop beau ! c’est trop beau ! mais c’est nécessaire
  — Pour la Pêcheuse et la chanson du Corsaire,
  Et aussi puisque les derniers masques crurent
  Encore aux fêtes de nuit sur la mer pure !
  `;

  private sharedAccountService = inject(SharedAccountService);
  private localStorageService = inject(LocalStorageService);
  private router = inject(Router);
  private activatedRoute = inject(ActivatedRoute);
  private breakpointObserver = inject(BreakpointObserver);
  private layoutService = inject(LayoutService);

  layout: 'main' | 'public' | 'settings' | null = null;

  ngOnInit() {
    console.log(this.poem);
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

    this.breakpointObserver.observe([Breakpoints.XSmall])
      .subscribe(result => {
        this.layoutService.setIsMobile(result.matches);
        if (result.matches) {
          this.layoutService.setIsSidebarCollapsed(false);
        }
      });

    this.breakpointObserver.observe(['(max-width: 959px)'])
      .subscribe(result => {
        const isMobile = (this.layoutService.isMobile$ as any).value;
        if (!isMobile) {
          this.layoutService.setIsSidebarCollapsed(result.matches);
        }
      });
  }
}
