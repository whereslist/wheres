import {Component, computed, inject, Input, signal} from '@angular/core';
import {Observable} from "rxjs";
import {LayoutService} from "../../../layout/data-access/layout.service";
import {AsyncPipe} from "@angular/common";
import {ButtonConfigModel} from "../../../shared/ui/button/data-access/model/button-config.model";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";

@Component({
  selector: 'app-left-sidebar',
  imports: [
    AsyncPipe,
    ButtonComponent
  ],
  templateUrl: './left-sidebar.component.html',
  styleUrl: './left-sidebar.component.css'
})
export class LeftSidebarComponent {

  private layoutService = inject(LayoutService);
  private sharedAccountService = inject(SharedAccountService);

  isLoggedIn = this.sharedAccountService.isLoggedIn;
  isSidebarCollapsed$: Observable<boolean> = this.layoutService.isSidebarCollapsed$;
  isMoreSectionExpanded = signal(false);

  sidebarItems = computed<ButtonConfigModel[]>(() => {
      return [
        {type: 'link', appearance: 'pill', icon: 'home', text: 'Início', style: "basic", link: '/feed', exactLink: true},
        {type: 'link', appearance: 'pill', icon: 'people', text: 'Pessoas', style: "basic", link: '/persons'},
        {type: 'link', appearance: 'pill', icon: 'location_on', text: 'Lugares', style: "basic", link: '/places'},
        {type: 'link', appearance: 'pill', icon: 'event', text: 'Eventos', style: "basic", link: '/events'},
        {type: 'link', appearance: 'pill', icon: 'shopping_bag', text: 'Produtos', style: "basic", link: '/products'},
        {type: 'link', appearance: 'pill', icon: 'star_outline', text: 'Serviços', style: "basic", link: '/services'},
        {
          type: 'link',
          appearance: 'pill',
          icon: 'person',
          text: 'Perfil',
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
  }
}
