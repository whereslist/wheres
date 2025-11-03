import {Component, inject, Input} from '@angular/core';
import {LayoutService} from "../../../layouts/data-access/layout.service";
import {Observable} from "rxjs";
import {AsyncPipe} from "@angular/common";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {ButtonConfigModel} from "../../../shared/ui/button/data-access/model/button-config.model";

@Component({
  selector: 'app-right-sidebar',
  imports: [
    AsyncPipe,
    ButtonComponent
  ],
  templateUrl: './right-sidebar.component.html',
  styleUrl: './right-sidebar.component.css'
})
export class RightSidebarComponent {

  @Input() isLoggedIn: boolean = false;
  private layoutService = inject(LayoutService);

  isSidebarCollapsed$: Observable<boolean> = this.layoutService.isSidebarCollapsed$;

  sidebarItems: ButtonConfigModel[] = [
    {
      type: 'link',
      appearance: 'pill',
      icon: 'bookmarks',
      text: 'Categorias',
      style: "basic",
      link: '/categories',
      exactLink: true
    },
    {
      type: 'link',
      appearance: 'pill',
      icon: 'favorite_border',
      text: 'Favoritos',
      style: "basic",
      link: '/favorities',
      requiresAuth: true
    }
  ];

  get filteredSidebarItems(): ButtonConfigModel[] {
    return this.sidebarItems.filter(item => !item.requiresAuth || this.isLoggedIn);
  }

}
