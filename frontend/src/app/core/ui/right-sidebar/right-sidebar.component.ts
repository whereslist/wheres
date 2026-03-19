import { Component, inject } from '@angular/core';
import { LayoutService } from "../../../layout/data-access/layout.service";
import { Observable } from "rxjs";
import { AsyncPipe } from "@angular/common";
import { Router } from '@angular/router';
import { ButtonComponent } from "../../../shared/ui/button/ui/button/button.component";
import { ButtonConfigModel } from "../../../shared/ui/button/data-access/model/button-config.model";
import { SharedAccountService } from "../../../account/data-access/shared-account.service";
import { FeedService } from '../../data-access/feed.service';
import { TranslateModule } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { AlertNearbyWidgetComponent } from '../../../neighborhood-alert/ui/alert-nearby-widget/alert-nearby-widget.component';

@Component({
  selector: 'app-right-sidebar',
  imports: [
    AsyncPipe,
    TranslateModule,
    ButtonComponent,
    MatIconModule,
    AlertNearbyWidgetComponent,
  ],
  templateUrl: './right-sidebar.component.html',
  styleUrl: './right-sidebar.component.css'
})
export class RightSidebarComponent {

  private readonly layoutService = inject(LayoutService);
  private readonly sharedAccountService = inject(SharedAccountService);
  private readonly feedService = inject(FeedService);
  readonly router = inject(Router);

  isLoggedIn = this.sharedAccountService.isLoggedIn;
  isSidebarCollapsed$: Observable<boolean> = this.layoutService.isSidebarCollapsed$;

  get isOnFeed(): boolean {
    return this.router.url === '/feed' || this.router.url.startsWith('/feed?') || this.router.url.startsWith('/feed#');
  }

  get isOnNeighborhoodFeed(): boolean {
    return this.isOnFeed && this.feedService.activeTab() === 'neighborhood';
  }

  sidebarItems: ButtonConfigModel[] = [
    {
      type: 'link',
      appearance: 'pill',
      icon: 'bookmarks',
      text: 'nav.categories',
      style: "basic",
      link: '/categories',
      exactLink: true
    },
    {
      type: 'link',
      appearance: 'pill',
      icon: 'favorite_border',
      text: 'nav.favorites',
      style: "basic",
      link: '/favorites',
      mustBeAuthenticated: true
    },
  ];

  get filteredSidebarItems(): ButtonConfigModel[] {
    return this.sidebarItems.filter(item => !item.mustBeAuthenticated || this.isLoggedIn());
  }
}
