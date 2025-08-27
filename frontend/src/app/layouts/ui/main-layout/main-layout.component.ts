import {Component, inject} from '@angular/core';
import {HeaderComponent} from "../../../core/ui/header/header.component";
import {RouterOutlet} from "@angular/router";
import {LeftSidebarComponent} from "../../../core/ui/left-sidebar/left-sidebar.component";
import {RightSidebarComponent} from "../../../core/ui/right-sidebar/right-sidebar.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {AsyncPipe} from "@angular/common";
import {NavbarComponent} from "../../../core/ui/navbar/navbar.component";
import {LayoutService} from "../../data-access/layout.service";
import {Observable} from "rxjs";
import {BottomNavComponent} from "../../../shared/ui/button/bottom-nav/bottom-nav.component";

@Component({
  selector: 'app-main-layout',
  imports: [
    HeaderComponent,
    RouterOutlet,
    LeftSidebarComponent,
    RightSidebarComponent,
    AsyncPipe,
    NavbarComponent,
    BottomNavComponent,
  ],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.css'
})
export class MainLayoutComponent {

  private sharedAccountService = inject(SharedAccountService);
  private layoutService = inject(LayoutService);
  user$ = this.sharedAccountService.user$;
  isMobile$: Observable<boolean> = this.layoutService.isMobile$;

}
