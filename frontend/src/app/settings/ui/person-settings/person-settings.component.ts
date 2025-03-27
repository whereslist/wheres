import {Component, inject, OnInit} from '@angular/core';
import {FormGroup, NonNullableFormBuilder} from '@angular/forms';
import {MatIconModule} from '@angular/material/icon';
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
    MatIconModule,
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
      photoUrl: [''],
    });

    this.personService.getCurrentPerson().subscribe(data => {
      this.person = data;
      this.formPerson.patchValue({
        photoUrl: data.photoUrl,
      });
    });
  }

  updatePhotoUrl(newPhotoUrl: string): void {
    this.person.photoUrl = newPhotoUrl;
    this.formPerson.get('photoUrl')?.patchValue(newPhotoUrl);
  }

  openActionsSheet(): void {
    const bottomSheetRef = this.bottomSheet.open(PhotoUploadComponent, {
      data: {entityType: 'person', aliasName: this.person.aliasName},
    });

    bottomSheetRef.afterDismissed().subscribe((newPhotoUrl) => {
      if (newPhotoUrl) {
        this.updatePhotoUrl(newPhotoUrl);
      }
    });
  }

}
