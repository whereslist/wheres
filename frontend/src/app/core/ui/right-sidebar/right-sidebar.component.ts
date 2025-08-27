import {Component, inject, Input} from '@angular/core';
import {ButtonLinkComponent} from "../../../shared/ui/button/button-link/button-link.component";
import {LayoutService} from "../../../layouts/data-access/layout.service";
import {Observable} from "rxjs";
import {AsyncPipe} from "@angular/common";

@Component({
    selector: 'app-right-sidebar',
  imports: [
    ButtonLinkComponent,
    AsyncPipe
  ],
    templateUrl: './right-sidebar.component.html',
    styleUrl: './right-sidebar.component.css'
})
export class RightSidebarComponent {
  @Input() isLoggedIn: boolean = false;
  private layoutService = inject(LayoutService);
  isSidebarCollapsed$: Observable<boolean> = this.layoutService.isSidebarCollapsed$;
  isMobile$: Observable<boolean> = this.layoutService.isMobile$;
}
