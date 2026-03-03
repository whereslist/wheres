import { Component, inject, OnInit } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { MatTooltipModule } from '@angular/material/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { LocationService } from '../../../shared/data-access/location.service';
import { LocationPickerDialogComponent } from '../../../shared/ui/location-picker-dialog/location-picker-dialog.component';

@Component({
  selector: 'app-navbar',
  imports: [
    MatButtonModule,
    MatMenuModule,
    MatDividerModule,
    MatIconModule,
    MatTooltipModule,
    TranslateModule
  ],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent implements OnInit {

  readonly locationService = inject(LocationService);
  private readonly dialog = inject(MatDialog);

  ngOnInit(): void {
    this.locationService.autoInit();
  }

  openLocationPicker(): void {
    this.dialog.open(LocationPickerDialogComponent, {
      width: 'auto',
      maxWidth: '95vw',
      panelClass: 'location-picker-panel',
      autoFocus: false
    });
  }
}
