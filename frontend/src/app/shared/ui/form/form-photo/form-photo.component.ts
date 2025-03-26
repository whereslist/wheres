import {Component, EventEmitter, inject, Input, OnInit, Output} from '@angular/core';
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../../data-access/model/form-field";
import {PhotoPreviewDialogComponent} from "../../photo-preview-dialog/photo-preview-dialog.component";
import {MatDialog} from "@angular/material/dialog";
import {AvatarComponent} from "../../../../core/ui/avatar/avatar.component";

@Component({
  selector: 'form-photo',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    AvatarComponent
  ],
  templateUrl: './form-photo.component.html',
  styleUrl: './form-photo.component.css'
})
export class FormPhotoComponent implements OnInit {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;
  @Output() photoSelected = new EventEmitter<File | null>();

  public photoUrl: string | null = null;

  private dialog = inject(MatDialog);

  ngOnInit() {
    this.photoUrl = this.formGroup.get(this.field.name)?.value;
  }

  public onFileSelected(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (file) {
      const reader = new FileReader();

      reader.onload = () => {
        const photoUrl = reader.result as string;
        this.photoUrl = photoUrl;
        this.dialog.open(PhotoPreviewDialogComponent, {
          data: {photoUrl},
        });
      }
      reader.readAsDataURL(file);

      this.photoSelected.emit(file);
    }
  }

  public onFileRemoved(): void {
    this.photoUrl = null;
    this.photoSelected.emit(null);
  }

}
