import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { ProfileConfigModel } from '../../data-access/model/profile-config.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { MatIconModule } from "@angular/material/icon";
import { CommonModule } from '@angular/common';
import { ChipComponent } from "../../../shared/ui/chip/chip.component";
import { MatDialog } from "@angular/material/dialog";
import { OpeningHoursModalComponent } from "../../../opening-hour/ui/opening-hours-modal/opening-hours-modal.component";
import { SharedAccountService } from "../../../account/data-access/shared-account.service";
import { MatMenuModule } from "@angular/material/menu";
import { CreateReportModalComponent } from "../../../report/feature/create-report-modal/create-report-modal.component";
import { MatSnackBar } from "@angular/material/snack-bar";
import { ProfileShareModalComponent } from "../profile-share-modal/profile-share-modal.component";
import { TranslateModule, TranslateService } from "@ngx-translate/core";

@Component({
  selector: 'app-profile-header',
  imports: [CommonModule, ButtonComponent, MatIconModule, ChipComponent, MatMenuModule, TranslateModule],
  templateUrl: './profile-header.component.html',
  styleUrl: './profile-header.component.css'
})
export class ProfileHeaderComponent {
  @Input() config!: ProfileConfigModel;
  @Input() data: any;
  @Input() followButtonText: string = '';
  @Input() isCurrentUser: boolean = false;
  @Input() isFavorite: boolean = false;

  @Output() onBack = new EventEmitter<void>();
  @Output() onFollow = new EventEmitter<void>();
  @Output() onFavorite = new EventEmitter<boolean>();
  @Output() onShare = new EventEmitter<void>();
  @Output() onReport = new EventEmitter<void>();

  readonly dialog = inject(MatDialog);
  readonly snackBar = inject(MatSnackBar);
  private sharedAccountService = inject(SharedAccountService);
  private translate = inject(TranslateService);

  isLoggedIn = this.sharedAccountService.isLoggedIn;

  openOpeningHoursDialog() {
    this.dialog.open(OpeningHoursModalComponent, {
      data: {
        openingHoursByDay: this.data.openingHours || this.data.openingHoursByDay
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
      case 'MODERATE':
        return '#6a994e';
      case 'ELEVATED':
        return '#4B0082';
      case 'EXPENSIVE':
        return '#7b2cbf';
      default:
        return '#777';
    }
  }

  openReportModal(): void {
    this.dialog.open(CreateReportModalComponent, {
      width: '480px',
      data: { entityAliasName: this.data.aliasName },
      backdropClass: 'mat-dialog-container'
    }).afterClosed().subscribe((result) => {
      if (result) {
        // feedback, reload, toast etc.
      }
    });
  }

  toggleFavorite(): void {
    this.isFavorite = !this.isFavorite;
    this.onFavorite.emit(this.isFavorite);
  }

  openShareModal(): void {
    this.dialog.open(ProfileShareModalComponent, {
      width: '100%',
      maxWidth: '480px',
      panelClass: 'bottom-sheet-dialog-mobile',
      data: {
        aliasName: this.data.aliasName,
        profileName: this.data.profile.name
      },
      backdropClass: 'mat-dialog-container'
    });
  }

  getPlaceTypeHint(): string | null {
    const filter = this.data?.filter;
    if (!filter) return null;
    const hints: string[] = [];
    if (filter.isNature) hints.push(this.translate.instant('profile.header.nature'));
    if (filter.isPublicSpace) hints.push(this.translate.instant('profile.header.publicSpace'));
    if (filter.isMobile) hints.push(this.translate.instant('profile.header.mobile'));
    return hints.length > 0 ? hints.join(' · ') : null;
  }

  getStatusLabel(status: string): string {
    if (!status) return '';
    const labels: Record<string, string> = {
      'DRAFT': this.translate.instant('profile.header.draft'),
      'PUBLISHED': this.translate.instant('profile.header.confirmed'),
      'ONGOING': this.translate.instant('profile.header.happening'),
      'FINISHED': this.translate.instant('profile.header.finished'),
      'CANCELED': this.translate.instant('profile.header.canceled')
    };
    return labels[status] || status;
  }

  getStatusColor(status: string) {
    switch (status) {
      case 'PUBLISHED':
      case 'ONGOING':
        return { bg: '#E8F5E9', text: '#2E7D32' }; // Verde suave
      case 'FINISHED':
        return { bg: '#F5F5F5', text: '#616161' }; // Cinza
      case 'CANCELED':
        return { bg: '#FFEBEE', text: '#C62828' }; // Vermelho suave
      case 'DRAFT':
        return { bg: '#E3F2FD', text: '#1565C0' }; // Azul suave
      default:
        return { bg: '#F2F2F2', text: '#555555' };
    }
  }
}
