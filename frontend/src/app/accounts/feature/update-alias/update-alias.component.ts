import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { MatIconModule } from '@angular/material/icon';
import { PersonService } from 'src/app/persons/data-access/person.service';

@Component({
  selector: 'update-alias',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-alias.component.html',
  styleUrls: ['../../ui/account-detail.component.css', '../../ui/account-form.component.css']
})
export class UpdateAliasComponent implements OnInit {
  personAlias!: string;
  form!: FormGroup;
  private personService = inject(PersonService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      aliasName: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.personService.getCurrentPerson().subscribe(data => {
      this.personAlias = data.aliasName;
      this.form.patchValue({
        personAlias: data.aliasName
      });
    });
  }

  onSave(): void {
    this.personService.patchAliasName(this.form.value).subscribe(
      {
        next: () => {
          window.location.href = '/login';
          localStorage.clear();
        },
        error: (error) => { console.log(error) }
      });
  }

  goBack(): void {
    this.router.navigate(['my-account']);
  }

}
