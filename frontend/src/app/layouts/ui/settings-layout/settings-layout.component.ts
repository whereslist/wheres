import {Component, inject} from '@angular/core';
import {HeaderComponent} from "../../../core/ui/header/header.component";
import {RouterOutlet} from "@angular/router";
import {LeftSidebarComponent} from "../../../core/ui/left-sidebar/left-sidebar.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {AsyncPipe} from "@angular/common";
import {NavbarComponent} from "../../../core/ui/navbar/navbar.component";
import {Observable} from "rxjs";
import {LayoutService} from "../../data-access/layout.service";
import {BottomNavComponent} from "../../../shared/ui/button/bottom-nav/bottom-nav.component";

@Component({
  selector: 'app-settings-layout',
  imports: [
    HeaderComponent,
    RouterOutlet,
    LeftSidebarComponent,
    AsyncPipe,
    NavbarComponent,
    BottomNavComponent,
  ],
  templateUrl: './settings-layout.component.html',
  styleUrl: './settings-layout.component.css'
})
export class SettingsLayoutComponent {
  private sharedAccountService = inject(SharedAccountService);
  private layoutService = inject(LayoutService);
  user$ = this.sharedAccountService.user$;
  isMobile$: Observable<boolean> = this.layoutService.isMobile$;

}
