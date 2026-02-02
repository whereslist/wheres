import {Component, EventEmitter, inject, Input, Output} from '@angular/core';
import {ProfileConfigModel} from '../../data-access/model/profile-config.model';
import {ButtonComponent} from '../../../shared/ui/button/ui/button/button.component';
import {MatIconModule} from "@angular/material/icon";
import {CommonModule} from '@angular/common';
import {ChipComponent, ChipVariant} from "../../../shared/ui/chip/chip.component";
import {MatDialog} from "@angular/material/dialog";
import {OpeningHoursModalComponent} from "../../../opening-hour/ui/opening-hours-modal/opening-hours-modal.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {MatMenuModule} from "@angular/material/menu";
import {CreateReportModalComponent} from "../../../report/feature/create-report-modal/create-report-modal.component";
import {MatSnackBar} from "@angular/material/snack-bar";
import {ProfileShareModalComponent} from "../profile-share-modal/profile-share-modal.component";

@Component({
  selector: 'app-profile-header',
  imports: [CommonModule, ButtonComponent, MatIconModule, ChipComponent, MatMenuModule],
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

  /**
   * Retorna a variante de chip para status de abertura (Places)
   * Cores semânticas pastéis elegantes
   */
  getOpenStatusVariant(): ChipVariant {
    return this.data.isOpen ? 'status-open' : 'status-closed';
  }

  /**
   * Normaliza o status para uppercase para comparação
   */
  private getNormalizedStatus(): string {
    return this.data.status?.toUpperCase() ?? '';
  }

  /**
   * Retorna a variante de chip para status de eventos
   * Cores semânticas pastéis elegantes
   */
  getEventStatusVariant(): ChipVariant {
    const status = this.getNormalizedStatus();
    switch (status) {
      case 'PUBLISHED':
        return 'status-open';
      case 'ONGOING':
        return 'status-ongoing';
      case 'FINISHED':
      case 'CANCELED':
        return 'status-finished';
      case 'DRAFT':
        return 'status-draft';
      default:
        return 'default';
    }
  }

  /**
   * Retorna o label traduzido para o status do evento
   */
  getEventStatusLabel(): string {
    const status = this.getNormalizedStatus();
    switch (status) {
      case 'PUBLISHED':
        return 'Publicado';
      case 'ONGOING':
        return 'Em andamento';
      case 'FINISHED':
        return 'Finalizado';
      case 'CANCELED':
        return 'Cancelado';
      case 'DRAFT':
        return 'Rascunho';
      default:
        return this.data.status || '';
    }
  }

  openReportModal(): void {
    this.dialog.open(CreateReportModalComponent, {
      width: '480px',
      data: {entityAliasName: this.data.aliasName},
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

}
