import {Component, ElementRef, inject, OnInit, ViewChild} from '@angular/core';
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
    AvatarComponent
  ],
  templateUrl: './person-settings.component.html',
  styleUrl: './person-settings.component.css'
})
export class PersonSettingsComponent implements OnInit {

  @ViewChild('fileInput', {static: false}) fileInput!: ElementRef;

  private personService = inject(PersonService);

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

  // TODO tornar componente separado de upload de foto
  triggerFileInput() {
    this.fileInput.nativeElement.click();
  }

  // TODO configurar envio de foto do frontend para o backend
  // TODO tornar componente separado de upload de foto
  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      input.files[0];
    }
  }

}
