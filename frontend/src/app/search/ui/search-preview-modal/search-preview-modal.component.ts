import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { GeneralResponseDto, PlaceSearchResultDto, EventSearchResultDto, PersonSearchResultDto } from '../../data-access/model/general-response.dto';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { TranslateModule } from '@ngx-translate/core';

export interface SearchPreviewDialogData {
  result: GeneralResponseDto;
}

/**
 * Preview modal that shows a detailed preview of a search result
 * before navigating to the full profile page.
 */
@Component({
  selector: 'app-search-preview-modal',
  imports: [
    CommonModule,
    TranslateModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    AvatarComponent
  ],
  templateUrl: './search-preview-modal.component.html',
  styleUrl: './search-preview-modal.component.css'
})
export class SearchPreviewModalComponent {

  constructor(
    public dialogRef: MatDialogRef<SearchPreviewModalComponent>,
    @Inject(MAT_DIALOG_DATA) public data: SearchPreviewDialogData
  ) { }

  get result(): GeneralResponseDto {
    return this.data.result;
  }

  get placeResult(): PlaceSearchResultDto | null {
    return this.result.type === 'place' ? this.result as PlaceSearchResultDto : null;
  }

  get eventResult(): EventSearchResultDto | null {
    return this.result.type === 'event' ? this.result as EventSearchResultDto : null;
  }

  get personResult(): PersonSearchResultDto | null {
    return this.result.type === 'person' ? this.result as PersonSearchResultDto : null;
  }

  close(): void {
    this.dialogRef.close();
  }

  viewProfile(): void {
    this.dialogRef.close({ action: 'navigate', aliasName: this.result.aliasName });
  }

  getEntityIcon(): string {
    switch (this.result?.type) {
      case 'place': return 'location_on';
      case 'event': return 'event';
      case 'person': return 'person';
      default: return 'search';
    }
  }

  getEntityLabel(): string {
    switch (this.result?.type) {
      case 'place': return 'Lugar';
      case 'event': return 'Evento';
      case 'person': return 'Pessoa';
      default: return '';
    }
  }

  formatEventDate(dateStr: string | undefined): string {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleDateString('pt-BR', {
      day: 'numeric',
      month: 'long',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}
