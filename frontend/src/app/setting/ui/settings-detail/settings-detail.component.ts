import {Component, OnInit, ViewChild} from '@angular/core';
import {MatDrawer, MatSidenavModule} from '@angular/material/sidenav';
import {MatButtonModule} from '@angular/material/button';
import {MatButtonToggleModule} from '@angular/material/button-toggle';
import {MatListModule} from '@angular/material/list';

import {CommonModule} from '@angular/common';
import {RouterModule} from '@angular/router';
import {MatIconModule} from '@angular/material/icon';
import {MatDividerModule} from '@angular/material/divider';
import {BreakpointObserver, Breakpoints} from "@angular/cdk/layout";

@Component({
  selector: 'setting-detail',
  imports: [
    MatSidenavModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatIconModule,
    MatListModule,
    CommonModule,
    RouterModule,
    MatDividerModule
  ],
  templateUrl: './settings-detail.component.html',
  styleUrl: './settings-detail.component.css'
})
export class SettingsDetailComponent implements OnInit {
  // Referência para o drawer no template
  @ViewChild('drawer') drawer!: MatDrawer;

  // Propriedades para controlar o modo e a visibilidade
  public drawerMode: 'side' | 'over' = 'side';
  public isMobile = false;

  constructor(private breakpointObserver: BreakpointObserver) {
  }

  ngOnInit(): void {
    this.breakpointObserver
      .observe([Breakpoints.XSmall, Breakpoints.Small]) // Breakpoints para mobile e tablets
      .subscribe((result) => {
        this.isMobile = result.matches;
        if (this.isMobile) {
          this.drawerMode = 'over'; // Em telas pequenas, o menu flutua
          this.drawer?.close();
        } else {
          this.drawerMode = 'side'; // Em telas grandes, o menu fica fixo
          this.drawer?.open();
        }
      });
  }
}

