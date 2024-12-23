import {Component, Inject} from '@angular/core';
import {
  MAT_DIALOG_DATA,
  MatDialogActions, MatDialogClose,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle
} from "@angular/material/dialog";
import {NgOptimizedImage} from "@angular/common";
import {MatButtonModule} from "@angular/material/button";

@Component({
  selector: 'photo-preview-dialog',
  standalone: true,
  imports: [
    MatButtonModule,
    MatDialogTitle,
    MatDialogContent,
    MatDialogActions,
    NgOptimizedImage,
    MatDialogClose
  ],
  templateUrl: './photo-preview-dialog.component.html',
  styleUrl: './photo-preview-dialog.component.css'
})
export class PhotoPreviewDialogComponent {

  constructor(
    public dialogRef: MatDialogRef<PhotoPreviewDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { photoUrl: string }
  ) {
  }

  onCancel(): void {
    this.dialogRef.close(null);
  }

  onConfirm(): void {
    this.dialogRef.close(this.data.photoUrl);
  }
}
