import {Component, Inject, inject} from '@angular/core';

import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatSnackBar} from '@angular/material/snack-bar';
import {ModalLayoutComponent} from "../../../layout/ui/modal-layout/modal-layout.component";
import {QRCodeComponent} from "angularx-qrcode";
import {Router} from "@angular/router";
import {TranslateModule, TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-profile-share-modal',
  imports: [
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    QRCodeComponent,
    ModalLayoutComponent,
    TranslateModule
],
  templateUrl: './profile-share-modal.component.html',
  styleUrl: './profile-share-modal.component.css'
})
export class ProfileShareModalComponent {
  private dialogRef = inject(MatDialogRef<ProfileShareModalComponent>);
  private snackBar = inject(MatSnackBar);
  private router = inject(Router);
  private translate = inject(TranslateService);
  copied: boolean = false;

  @Inject(MAT_DIALOG_DATA) public data: { aliasName: string; profileName: string } = inject(MAT_DIALOG_DATA);

  shareUrl: string = `${window.location.origin}/${this.data.aliasName}`;

  copyLink(): void {
    navigator.clipboard.writeText(this.shareUrl).then(() => {
      this.copied = true;
      this.snackBar.open(this.translate.instant('common.linkCopied'), 'OK', {duration: 2000});
      setTimeout(() => { this.copied = false; }, 2000);
    }).catch(() => {
      this.snackBar.open(this.translate.instant('common.linkCopyError'), 'Ok', {duration: 2000});
    });
  }

  shareTo(platform: 'whatsapp' | 'twitter' | 'linkedin' | 'facebook'): void {
    const text = `Confira o perfil de ${this.data.profileName} no Wheres!`;
    const url = encodeURIComponent(this.shareUrl);
    const encodedText = encodeURIComponent(text);

    let shareLink = '';

    switch (platform) {
      case 'whatsapp':
        shareLink = `https://api.whatsapp.com/send?text=${encodedText}%20${url}`;
        break;
      case 'twitter':
        shareLink = `https://twitter.com/intent/tweet?text=${encodedText}&url=${url}`;
        break;
      case 'linkedin':
        shareLink = `https://www.linkedin.com/sharing/share-offsite/?url=${url}`;
        break;
      case 'facebook':
        shareLink = `https://www.facebook.com/sharer/sharer.php?u=${url}`;
        break;
    }

    window.open(shareLink, '_blank');
  }

  goToPrintPage(): void {
    this.dialogRef.close();
    this.router.navigate([`/${this.data.aliasName}/qr`]);
  }

  close(): void {
    this.dialogRef.close();
  }
}
