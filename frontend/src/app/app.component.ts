import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, NavigationEnd, Router, RouterOutlet } from '@angular/router';

import { SharedAccountService } from "./account/data-access/shared-account.service";
import { LocalStorageService } from "./shared/data-access/local-storage.service";
import { LanguageService } from "./language/data-access/language.service";
import { SharedLanguageService } from "./language/data-access/shared-language.service";
import { map, mergeMap } from "rxjs";
import { filter } from "rxjs/operators";
import { MainLayoutComponent } from "./layout/ui/main-layout/main-layout.component";
import { PublicLayoutComponent } from "./layout/ui/public-layout/public-layout.component";
import { SettingsLayoutComponent } from "./layout/ui/settings-layout/settings-layout.component";
import { LayoutService } from "./layout/data-access/layout.service";
import { BreakpointObserver, Breakpoints } from "@angular/cdk/layout";
import { TranslateService } from "@ngx-translate/core";

@Component({
  selector: 'app-root',
  imports: [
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
  private languageService = inject(LanguageService);
  private sharedLanguageService = inject(SharedLanguageService);
  private router = inject(Router);
  private activatedRoute = inject(ActivatedRoute);
  private breakpointObserver = inject(BreakpointObserver);
  private layoutService = inject(LayoutService);
  private translate = inject(TranslateService);

  layout: 'main' | 'public' | 'settings' | null = null;

  ngOnInit() {
    console.log(this.poem);
    const savedLangRaw = this.localStorageService.getItem('ws_lang') || 'pt';
    // keep full code in storage (e.g. pt-BR) so UI selectors match backend values
    const savedLangForTranslate = savedLangRaw.split('-')[0];
    this.localStorageService.setItem('ws_lang', savedLangRaw);
    this.translate.use(savedLangForTranslate);

    this.sharedAccountService.user$.subscribe(user => {
      const backendLang = user?.user.accountPreference?.language.languageCode;
      if (!backendLang) return;

      const local = this.localStorageService.getItem('ws_lang');
      const explicit = this.localStorageService.getItem('ws_lang_explicit') === 'true';

      if (!local || !explicit) {
        // no explicit local choice: apply server preference
        this.localStorageService.setItem('ws_lang', backendLang);
        // clear explicit flag
        this.localStorageService.setItem('ws_lang_explicit', 'false');
        const langForTranslate = backendLang.split('-')[0];
        this.translate.use(langForTranslate);
        this.sharedLanguageService.changeLanguage(backendLang);
      } else {
        // user explicitly chose a language locally: preserve it and sync server
        const localForTranslate = local.split('-')[0];
        this.languageService.selectLanguage(local).subscribe(() => {
          this.sharedLanguageService.changeLanguage(local);
          this.translate.use(localForTranslate);
        }, () => {
          // if syncing fails, fall back to backend preference
          this.localStorageService.setItem('ws_lang', backendLang);
          this.localStorageService.setItem('ws_lang_explicit', 'false');
          this.translate.use(backendLang.split('-')[0]);
          this.sharedLanguageService.changeLanguage(backendLang);
        });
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
