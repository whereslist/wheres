import { Component, inject } from '@angular/core';
import { LayoutService } from "../../../layout/data-access/layout.service";
import { Observable } from "rxjs";
import { AsyncPipe } from "@angular/common";
import { ButtonComponent } from "../../../shared/ui/button/ui/button/button.component";
import { ButtonConfigModel } from "../../../shared/ui/button/data-access/model/button-config.model";
import { SharedAccountService } from "../../../account/data-access/shared-account.service";
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-right-sidebar',
  imports: [
    AsyncPipe,
    TranslateModule,
    ButtonComponent
  ],
  templateUrl: './right-sidebar.component.html',
  styleUrl: './right-sidebar.component.css'
})
export class RightSidebarComponent {

  private layoutService = inject(LayoutService);
  private sharedAccountService = inject(SharedAccountService);

  isLoggedIn = this.sharedAccountService.isLoggedIn;
  isSidebarCollapsed$: Observable<boolean> = this.layoutService.isSidebarCollapsed$;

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
    { type: 'link', appearance: 'pill', icon: 'campaign', text: 'nav.announcements', style: "basic", link: '/announcements' },
  ];

  get filteredSidebarItems(): ButtonConfigModel[] {
    return this.sidebarItems.filter(item => !item.mustBeAuthenticated || this.isLoggedIn());
  }

}
