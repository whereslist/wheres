import {ChangeDetectionStrategy, Component, EventEmitter, inject, Input, Output} from '@angular/core';
import {ReactiveFormsModule} from "@angular/forms";
import {MatDialog} from "@angular/material/dialog";
import {AvatarComponent} from "../../../core/ui/avatar/avatar.component";
import {MatIconModule} from "@angular/material/icon";
import {PhotoPreviewDialogComponent} from "../../../shared/ui/photo-preview-dialog/photo-preview-dialog.component";
import {MatButton} from "@angular/material/button";
import {TranslateModule, TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-control-photo',
  imports: [
    ReactiveFormsModule,
    AvatarComponent,
    MatIconModule,
    MatButton,
    TranslateModule
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './control-photo.component.html',
  styleUrl: './control-photo.component.css'
})
export class ControlPhotoComponent {
  @Input() photoUrl: string | null = null;
  @Input() mode: 'avatar' | 'image' = 'avatar';
  @Input() name: string | null = null;
  @Output() photoSelected = new EventEmitter<File | null>();

  public selectedFileName: string | undefined = undefined;
  public selectedFileSize: number | undefined = undefined;

  private dialog = inject(MatDialog);
  private translate = inject(TranslateService);

  public onFileSelected(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = () => {
      const previewUrl = reader.result as string;
      const dialogRef = this.dialog.open(PhotoPreviewDialogComponent, { data: { photoUrl: previewUrl } });

      dialogRef.afterClosed().subscribe((confirmed) => {
        if (confirmed) {
          this.selectedFileName = file?.name;
          this.selectedFileSize = file?.size;
          this.photoSelected.emit(file);
        }
      });
    };
    reader.readAsDataURL(file);
    (event.target as HTMLInputElement).value = '';
  }

  public onRemoveClick(): void {
    this.photoSelected.emit(null);
  }

  public formatFileName(): string {
    return this.selectedFileName ?
      this.selectedFileName + " (" + this.getPhotoSize() + " MB)" : this.translate.instant('photo.chooseImage');
  }

  private getPhotoSize(): string {
    return this.selectedFileSize ? this.toMB(this.selectedFileSize) : '';
  }

  private toMB(bytes: number): string {
    return (bytes / 1024 / 1024).toFixed(2);
  }

}
