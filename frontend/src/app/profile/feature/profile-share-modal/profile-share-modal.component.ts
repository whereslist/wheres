import {Component, Inject, inject} from '@angular/core';
import {CommonModule} from '@angular/common';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatSnackBar} from '@angular/material/snack-bar';
import {ModalLayoutComponent} from "../../../layout/ui/modal-layout/modal-layout.component";
import {QRCodeComponent} from "angularx-qrcode";

@Component({
  selector: 'app-profile-share-modal',
  imports: [
    CommonModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    QRCodeComponent,
    ModalLayoutComponent
  ],
  templateUrl: './profile-share-modal.component.html',
  styleUrl: './profile-share-modal.component.css'
})
export class ProfileShareModalComponent {
  private dialogRef = inject(MatDialogRef<ProfileShareModalComponent>);
  private snackBar = inject(MatSnackBar);

  // Recebemos o alias ou a URL completa
  @Inject(MAT_DIALOG_DATA) public data: { aliasName: string; profileName: string } = inject(MAT_DIALOG_DATA);

  // Constrói a URL completa
  shareUrl: string = `${window.location.origin}/${this.data.aliasName}`;

  copyLink(): void {
    navigator.clipboard.writeText(this.shareUrl).then(() => {
      this.snackBar.open('Link copiado para a área de transferência!', 'OK', {duration: 2000});
    }).catch(() => {
      this.snackBar.open('Erro ao copiar link.', 'Fechar', {duration: 2000});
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

  close(): void {
    this.dialogRef.close();
  }
}
