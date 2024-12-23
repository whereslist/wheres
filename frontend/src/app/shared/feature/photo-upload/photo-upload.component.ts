import {PersonService} from "../../../persons/data-access/person.service";
import {Component, Inject, inject} from "@angular/core";
import {PlaceService} from "../../../places/data-access/place.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {MatIconModule} from "@angular/material/icon";
import {MAT_BOTTOM_SHEET_DATA, MatBottomSheetModule, MatBottomSheetRef} from "@angular/material/bottom-sheet";
import {MatListModule} from "@angular/material/list";
import {MatButtonModule} from "@angular/material/button";
import {PhotoPreviewDialogComponent} from "../../ui/photo-preview-dialog/photo-preview-dialog.component";
import {MatDialog} from "@angular/material/dialog";

@Component({
  selector: 'photo-upload',
  standalone: true,
  imports: [
    MatBottomSheetModule,
    MatButtonModule,
    MatListModule,
    MatIconModule
  ],
  templateUrl: './photo-upload.component.html',
  styleUrls: ['./photo-upload.component.css']
})
export class PhotoUploadComponent {

  private personService: PersonService = inject(PersonService);
  private placeService: PlaceService = inject(PlaceService);
  private _snackBar = inject(MatSnackBar);
  private dialog = inject(MatDialog);

  entityType: string;
  entityId: number;

  constructor(
    private bottomSheetRef: MatBottomSheetRef<PhotoUploadComponent>,
    @Inject(MAT_BOTTOM_SHEET_DATA) public data: { entityType: string; entityId: number }) {
    this.entityType = data.entityType;
    this.entityId = data.entityId;
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const selectedFile = input.files[0];
      const reader = new FileReader();

      reader.onload = () => {
        const photoUrl = reader.result as string;

        const dialogRef = this.dialog.open(PhotoPreviewDialogComponent, {
          data: {photoUrl},
        });

        dialogRef.afterClosed().subscribe((confirmedPhotoUrl) => {
          if (confirmedPhotoUrl) {
            this.uploadPhoto(selectedFile);
          }
        });
      };

      reader.readAsDataURL(selectedFile);
    }
  }

  uploadPhoto(file: File | null): void {
    const service = this.entityType === 'person' ? this.personService : this.placeService;

    service.uploadPhoto(this.entityId, file).subscribe({
      next: (newPhotoUrl) => {
        this._snackBar.open('Foto atualizada com sucesso.', 'Ok');
        this.bottomSheetRef.dismiss(newPhotoUrl);
      },
      error: () => {
        this._snackBar.open('Erro ao atualizar a foto. Tente novamente.', 'Fechar');
      },
    });
  }

  removePhoto(): void {
    this.uploadPhoto(null);
  }

}
