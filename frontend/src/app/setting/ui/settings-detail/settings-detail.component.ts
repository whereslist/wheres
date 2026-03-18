import { Component, OnInit, ViewChild } from '@angular/core';
import { MatDrawer, MatSidenavModule } from '@angular/material/sidenav';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatListModule } from '@angular/material/list';


import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { BreakpointObserver, Breakpoints } from "@angular/cdk/layout";
import { TranslateModule } from "@ngx-translate/core";

@Component({
  selector: 'app-setting-detail',
  imports: [
    MatSidenavModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatIconModule,
    MatListModule,
    RouterModule,
    MatDividerModule,
    TranslateModule
  ],
  templateUrl: './settings-detail.component.html',
  styleUrls: ['./settings-detail.component.css']
})
export class SettingsDetailComponent implements OnInit {
  @ViewChild('drawer') drawer!: MatDrawer;

  public drawerMode: 'side' | 'over' = 'side';
  public isMobile = false;

  constructor(private breakpointObserver: BreakpointObserver) {
  }

  ngOnInit(): void {
    this.breakpointObserver
      .observe([Breakpoints.XSmall, Breakpoints.Small])
      .subscribe((result) => {
        this.isMobile = result.matches;
        if (this.isMobile) {
          this.drawerMode = 'over';
          this.drawer?.close();
        } else {
          this.drawerMode = 'side';
          this.drawer?.open();
        }
      });
  }
}

