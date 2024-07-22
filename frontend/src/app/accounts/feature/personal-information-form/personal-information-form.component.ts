import { Component, ElementRef, OnInit, ViewChild, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { RouterLink } from '@angular/router';
import { PersonResponse } from 'src/app/persons/data-access/person-response';
import { PersonService } from 'src/app/persons/data-access/person.service';
import { PersonRequestBasicInformation } from '../../../persons/data-access/person-request-basic-information';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'personal-information-form',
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
    DatePipe
  ],
  templateUrl: './personal-information-form.component.html',
  styleUrl: '../../ui/account-form.component.css'
})
export class PersonalInformationFormComponent implements OnInit {
  @ViewChild('fileInput', { static: false }) fileInput!: ElementRef;
  person!: PersonResponse;
  isEditModeName = false;
  formPerson!: FormGroup;
  private personService = inject(PersonService);
  selectedFile: File | null = null;

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.formPerson = this.formBuilder.group({
      name: ['', Validators.required],
      description: ['']
    });
    this.personService.getCurrentPerson().subscribe(data => {
      this.person = data;
      this.formPerson.patchValue({
        name: data.name,
        description: data.description
      });
    });
  }

  triggerFileInput() {
    this.fileInput.nativeElement.click();
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const file = input.files[0];
      console.log(file.name);
    }
  }

  onSave(): void {
    this.personService.patchBasicInformation(this.formPerson.value as PersonRequestBasicInformation).subscribe({
      next: () => {
        console.log("ok");
      },
      error: (error) => { console.log(error) }
    });
  }

}
