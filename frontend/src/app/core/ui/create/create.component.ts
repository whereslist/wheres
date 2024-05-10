import { Component, OnInit } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatRadioModule } from '@angular/material/radio';
import { Router } from '@angular/router';

@Component({
  selector: 'create',
  standalone: true,
  imports: [ReactiveFormsModule, MatIcon, MatRadioModule, MatButtonModule],
  templateUrl: './create.component.html',
  styleUrl: './create.component.css'
})
export class CreateComponent implements OnInit {
  formBusiness!: FormGroup

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.formBusiness = this.formBuilder.group({
      business: ['']
    });
  }

  ngOnInit(): void {
    this.formBusiness.patchValue({
      business: '1'
    });
  }

  onClick(): void {
    if (this.formBusiness.value.business == '1') {
      this.router.navigate(['create/new-place']);
    } else if (this.formBusiness.value.business == '2') {
      this.router.navigate(['create/new-event']);
    }
  }

}
