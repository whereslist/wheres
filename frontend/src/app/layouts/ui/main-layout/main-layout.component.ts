import {Component, inject, OnInit} from '@angular/core';
import {HeaderComponent} from "../../../core/ui/header/header.component";
import {RouterOutlet} from "@angular/router";
import {LeftSidebarComponent} from "../../../core/ui/left-sidebar/left-sidebar.component";
import {RightSidebarComponent} from "../../../core/ui/right-sidebar/right-sidebar.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {AsyncPipe} from "@angular/common";
import {NavbarComponent} from "../../../core/ui/navbar/navbar.component";
import {BreakpointObserver, Breakpoints} from "@angular/cdk/layout";
import {LayoutService} from "../../data-access/layout.service";

@Component({
  selector: 'app-main-layout',
  imports: [
    HeaderComponent,
    RouterOutlet,
    LeftSidebarComponent,
    RightSidebarComponent,
    AsyncPipe,
    NavbarComponent,
  ],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.css'
})
export class MainLayoutComponent implements OnInit {

  private sharedAccountService = inject(SharedAccountService);
  private breakpointObserver = inject(BreakpointObserver);
  private layoutService = inject(LayoutService);
  user$ = this.sharedAccountService.user$;

  ngOnInit(): void {
    this.breakpointObserver.observe([Breakpoints.XSmall])
      .subscribe(result => {
        this.layoutService.setIsMobile(result.matches);
        if (result.matches) {
          this.layoutService.setIsSidebarCollapsed(false);
        }
      });

    this.breakpointObserver.observe(['(max-width: 959px)'])
      .subscribe(result => {
        if (!this.layoutService['_isMobile'].value) {
          this.layoutService.setIsSidebarCollapsed(result.matches);
        }
      });
  }

}
