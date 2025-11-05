import {Component, EventEmitter, inject, Input, Output} from '@angular/core';
import {ProfileConfigModel} from '../../data-access/model/profile-config.model';
import {ButtonComponent} from '../../../shared/ui/button/ui/button/button.component';
import {MatIconModule} from "@angular/material/icon";
import {CommonModule} from '@angular/common';
import {ChipComponent} from "../../../shared/ui/chip/chip.component";
import {MatDialog} from "@angular/material/dialog";
import {OpeningHoursModalComponent} from "../../../opening-hour/ui/opening-hours-modal/opening-hours-modal.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";

@Component({
  selector: 'app-profile-header',
  imports: [CommonModule, ButtonComponent, MatIconModule, ChipComponent],
  templateUrl: './profile-header.component.html',
  styleUrl: './profile-header.component.css'
})
export class ProfileHeaderComponent {
  @Input() config!: ProfileConfigModel;
  @Input() data: any;
  @Input() followButtonText: string = '';

  @Output() onBack = new EventEmitter<void>();
  @Output() onFollow = new EventEmitter<void>();

  readonly dialog = inject(MatDialog);

  private sharedAccountService = inject(SharedAccountService);

  isLoggedIn = this.sharedAccountService.isLoggedIn;

  openOpeningHoursDialog() {
    this.dialog.open(OpeningHoursModalComponent, {
      data: {
        openingHoursByDay: this.data.openingHoursByDay
      },
      backdropClass: 'mat-dialog-container'
    });
  }

  getPriceColor(range: string): string {
    switch (range) {
      case 'CHEAP':
        return '#f77f00';
      case 'ECONOMICAL':
        return '#f9c74f';
      case 'FAIR':
        return '#6a994e';
      case 'REFINED':
        return '#4B0082';
      case 'HIGH_STANDARD':
        return '#7b2cbf';
      default:
        return '#777';
    }
  }

}
