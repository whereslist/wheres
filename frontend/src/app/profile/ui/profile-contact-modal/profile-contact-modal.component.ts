import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ModalLayoutComponent } from '../../../layout/ui/modal-layout/modal-layout.component';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

export interface ContactModalData {
  profileName: string;
  type: 'phone' | 'email' | 'combined';
  values?: string[];
  phones?: string[];
  emails?: string[];
}

@Component({
  selector: 'app-profile-contact-modal',
  imports: [
    MatIconModule,
    MatButtonModule,
    ModalLayoutComponent,
    TranslateModule,
  ],
  templateUrl: './profile-contact-modal.component.html',
  styleUrl: './profile-contact-modal.component.css',
})
export class ProfileContactModalComponent {
  private dialogRef = inject(MatDialogRef<ProfileContactModalComponent>);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  data: ContactModalData = inject(MAT_DIALOG_DATA);

  get isCombined(): boolean {
    return this.data.type === 'combined';
  }

  get icon(): string {
    return this.data.type === 'phone' ? 'phone' : 'mail';
  }

  get titleKey(): string {
    if (this.data.type === 'combined') return 'contact.title';
    return this.data.type === 'phone'
      ? 'profile.face.contactPhones'
      : 'profile.face.contactEmails';
  }

  get phones(): string[] {
    return this.data.phones ?? (this.data.type === 'phone' ? this.data.values ?? [] : []);
  }

  get emails(): string[] {
    return this.data.emails ?? (this.data.type === 'email' ? this.data.values ?? [] : []);
  }

  copyToClipboard(value: string): void {
    navigator.clipboard.writeText(value).then(() => {
      this.snackBar.open(this.translate.instant('common.linkCopied'), 'OK', { duration: 2000 });
    });
  }

  close(): void {
    this.dialogRef.close();
  }
}
