import {Component, computed, inject, Input, signal} from '@angular/core';
import {Observable} from "rxjs";
import {LayoutService} from "../../../layouts/data-access/layout.service";
import {AsyncPipe} from "@angular/common";
import {ButtonConfig} from "../../../button/data-access/model/button-config";
import {ButtonComponent} from "../../../button/ui/button/button.component";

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

  @Input() isLoggedIn!: boolean;
  private layoutService = inject(LayoutService);

  isSidebarCollapsed$: Observable<boolean> = this.layoutService.isSidebarCollapsed$;
  isMoreSectionExpanded = signal(false);

  sidebarItems = computed<ButtonConfig[]>(() => {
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
          requiresAuth: true
        },
        {
          type: 'action',
          icon: this.isMoreSectionExpanded() ? 'expand_less' : 'more_horiz',
          appearance: 'pill',
          text: this.isMoreSectionExpanded() ? 'Menos' : 'Mais',
          style: "basic",
          requiresAuth: true,
          action: () => this.toggleMoreSection()
        }
      ];
    }
  );

  filteredSidebarItems = computed(() => {
    return this.sidebarItems().filter(item => !item.requiresAuth || this.isLoggedIn);
  });

  toggleMoreSection(): void {
    this.isMoreSectionExpanded.update(value => !value);
  }
}
