import {Component, inject, OnInit} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {RouterLink} from '@angular/router';
import {PersonResponse} from '../../../persons/data-access/person-response';
import {PersonService} from '../../../persons/data-access/person.service';
import {DatePipe} from '@angular/common';
import {AvatarComponent} from "../../../core/ui/avatar/avatar.component";
import {PhotoUploadComponent} from "../../../shared/feature/photo-upload/photo-upload.component";
import {MatBottomSheet} from "@angular/material/bottom-sheet";

@Component({
  selector: 'person-settings',
  standalone: true,
  imports: [
    RouterLink,
    MatCardModule,
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    DatePipe,
    AvatarComponent,
    PhotoUploadComponent
  ],
  templateUrl: './person-settings.component.html',
  styleUrl: './person-settings.component.css'
})
export class PersonSettingsComponent implements OnInit {

  private personService = inject(PersonService);
  private bottomSheet: MatBottomSheet = inject(MatBottomSheet);

  person!: PersonResponse;
  formPerson!: FormGroup;

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {

    this.formPerson = this.formBuilder.group({
      name: ['', Validators.required],
      photoUrl: [''],
      description: ['']
    });

    this.personService.getCurrentPerson().subscribe(data => {
      this.person = data;
      this.formPerson.patchValue({
        name: data.name,
        photoUrl: data.photoUrl,
        description: data.description
      });
    });
  }

  updatePhotoUrl(newPhotoUrl: string): void {
    this.person.photoUrl = newPhotoUrl;
    this.formPerson.get('photoUrl')?.patchValue(newPhotoUrl);
  }

  openActionsSheet(): void {
    const bottomSheetRef = this.bottomSheet.open(PhotoUploadComponent, {
      data: {entityType: 'person', entityId: this.person.id},
    });

    bottomSheetRef.afterDismissed().subscribe((newPhotoUrl) => {
      if (newPhotoUrl) {
        this.updatePhotoUrl(newPhotoUrl);
      }
    });
  }

}
