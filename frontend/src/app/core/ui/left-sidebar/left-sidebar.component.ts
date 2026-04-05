import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Observable } from "rxjs";
import { LayoutService } from "../../../layout/data-access/layout.service";
import { AsyncPipe } from "@angular/common";
import { ButtonConfigModel } from "../../../shared/ui/button/data-access/model/button-config.model";
import { ButtonComponent } from "../../../shared/ui/button/ui/button/button.component";
import { SharedAccountService } from "../../../account/data-access/shared-account.service";
import { LocalStorageService } from "../../../shared/data-access/local-storage.service";
import { TranslateService, TranslateModule } from "@ngx-translate/core";

@Component({
  selector: 'app-left-sidebar',
  imports: [
    AsyncPipe,
    ButtonComponent,
    TranslateModule
  ],
  templateUrl: './left-sidebar.component.html',
  styleUrl: './left-sidebar.component.css'
})
export class LeftSidebarComponent implements OnInit {

  private layoutService = inject(LayoutService);
  private localStorageService = inject(LocalStorageService);
  private sharedAccountService = inject(SharedAccountService);
  private translate = inject(TranslateService);

  private readonly STORAGE_KEY = 'ws_lsme';

  isLoggedIn = this.sharedAccountService.isLoggedIn;
  isSidebarCollapsed$: Observable<boolean> = this.layoutService.isSidebarCollapsed$;
  isMoreSectionExpanded = signal<boolean>(
    this.localStorageService.getItem(this.STORAGE_KEY) === 'true'
  );

  private lang = signal<string>('');

  ngOnInit(): void {
    this.lang.set(this.translate.getCurrentLang() || 'pt');
    this.translate.onLangChange.subscribe(event => {
      this.lang.set(event.lang);
    });
  }

  sidebarItems = computed<ButtonConfigModel[]>(() => {
    const _ = this.lang();
    return [
      {
        type: 'link',
        appearance: 'pill',
        icon: 'home',
        text: this.translate.instant('nav.home'),
        style: "basic",
        link: this.isLoggedIn() ? '/feed' : '/home',
        exactLink: true
      },
      { type: 'link', appearance: 'pill', icon: 'map', text: this.translate.instant('nav.map'), style: "basic", link: '/map' },
      { type: 'link', appearance: 'pill', icon: 'people', text: this.translate.instant('nav.people'), style: "basic", link: '/persons' },
      { type: 'link', appearance: 'pill', icon: 'location_on', text: this.translate.instant('nav.places'), style: "basic", link: '/places' },
      { type: 'link', appearance: 'pill', icon: 'event', text: this.translate.instant('nav.events'), style: "basic", link: '/events' },
      { type: 'link', appearance: 'pill', icon: 'local_activity', text: this.translate.instant('nav.activities'), style: "basic", link: '/activities' },
      { type: 'link', appearance: 'pill', icon: 'room_service', text: this.translate.instant('nav.services'), style: "basic", link: '/services' },
      { type: 'link', appearance: 'pill', icon: 'handshake', text: this.translate.instant('nav.serviceProviders'), style: "basic", link: '/providers' },
      { type: 'link', appearance: 'pill', icon: 'storefront', text: this.translate.instant('nav.products'), style: "basic", link: '/market' },
      {
        type: 'link',
        appearance: 'pill',
        icon: 'campaign',
        text: this.translate.instant('nav.announcements'),
        style: "basic",
        link: '/announcements'
      },
      {
        type: 'link',
        appearance: 'pill',
        icon: 'person',
        text: this.translate.instant('nav.profile'),
        style: "basic",
        link: '/profile',
        mustBeAuthenticated: true
      }
    ];
  }
  );

  filteredSidebarItems = computed(() => {
    return this.sidebarItems().filter(item => !item.mustBeAuthenticated || this.isLoggedIn());
  });

  toggleMoreSection(): void {
    this.isMoreSectionExpanded.update(value => !value);
    this.localStorageService.setItem(
      this.STORAGE_KEY,
      this.isMoreSectionExpanded().toString()
    );
  }

  t(key: string): string {
    return this.translate.instant(key);
  }
}
