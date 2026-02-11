import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
    selector: 'app-profile-image-modal',
    standalone: true,
    imports: [CommonModule, MatDialogModule, MatIconModule, MatButtonModule],
    templateUrl: './profile-image-modal.component.html',
    styleUrl: './profile-image-modal.component.css'
})
export class ProfileImageModalComponent {
    constructor(
        public dialogRef: MatDialogRef<ProfileImageModalComponent>,
        @Inject(MAT_DIALOG_DATA) public data: { photoUrl?: string }
    ) { }

    close(): void {
        this.dialogRef.close();
    }
}
