import { Component, inject, OnInit } from '@angular/core';
import { NavigationEnd, NavigationStart, Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { MatTooltipModule } from '@angular/material/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { LocationService } from '../../../shared/data-access/location.service';
import { LocationPickerDialogComponent } from '../../../shared/ui/location-picker-dialog/location-picker-dialog.component';
import { LocationBadgeComponent } from '../location-badge/location-badge.component';

@Component({
  selector: 'app-navbar',
  imports: [
    MatButtonModule,
    MatMenuModule,
    MatDividerModule,
    MatIconModule,
    MatTooltipModule,
    TranslateModule,
    LocationBadgeComponent
  ],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent implements OnInit {

  readonly locationService = inject(LocationService);
  private readonly dialog = inject(MatDialog);
  currentRoute: string = '';

  constructor(private router: Router) {
  }
  ngOnInit(): void {
    this.locationService.autoInit();
    this.currentRoute = this.router.url;
    this.router.events.subscribe(event => {
      // Atualiza a rota imediatamente ao iniciar a navegação
      if (event instanceof NavigationStart) {
        this.currentRoute = event.url;
      }
      // Garante a rota final correta ao terminar
      if (event instanceof NavigationEnd) {
        this.currentRoute = this.router.url;
      }
    });
  }

  openLocationPicker(): void {
    this.dialog.open(LocationPickerDialogComponent, {
      width: 'auto',
      maxWidth: '95vw',
      panelClass: 'location-picker-panel',
      autoFocus: false
    });
  }

  mustShowLocationPicker(): boolean {
    const currentRoute = this.currentRoute;
    const permittedRoutes = ['/search', '/feed', '/places', '/persons', '/events', '/activities', '/services', '/market', '/announcements', '/providers'];

    return permittedRoutes.some(route => currentRoute.startsWith(route));
  }

}
