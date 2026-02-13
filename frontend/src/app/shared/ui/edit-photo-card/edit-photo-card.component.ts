import { Component, ElementRef, EventEmitter, Input, Output, ViewChild } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-edit-photo-card',
  imports: [MatIconModule],
  templateUrl: './edit-photo-card.component.html',
  styleUrl: './edit-photo-card.component.css'
})
export class EditPhotoCardComponent {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  @Input() photoUrl?: string | null;
  @Input() name!: string;
  @Input() aliasName!: string;
  @Input() subtitle?: string | null;
  @Input() secondaryText?: string | null;
  @Input() isUploading = false;

  @Output() photoSelected = new EventEmitter<File>();

  openPhotoUpload(): void {
    this.fileInput.nativeElement.click();
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      this.photoSelected.emit(input.files[0]);
    }
  }
}
