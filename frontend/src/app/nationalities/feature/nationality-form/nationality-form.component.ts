import { Component, EventEmitter, Input, OnInit, Output, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NationalityResponse } from '../../../core/data-access/model/nationality-response';
import { NationalityService } from '../../data-access/nationality.service';
import { AccountService } from 'src/app/accounts/data-access/account.service';
import { AccountSecurityDetailService } from 'src/app/accounts/data-access/account-secury-detail.service';
import { MatFormFieldAppearance, MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

@Component({
  selector: 'nationality-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule
  ],
  templateUrl: './nationality-form.component.html',
  styleUrl: './nationality-form.component.css'
})
export class NationalityFormComponent implements OnInit {
  @Input() appearance: MatFormFieldAppearance = 'outline';
  @Output() nationalityIdSubmit = new EventEmitter<number>();
  nationalities: NationalityResponse[] = [];
  form!: FormGroup;
  private nationalityService = inject(NationalityService);

  constructor(private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      nationalityId: ['', Validators.required]
    });

    this.form.get('nationalityId')?.valueChanges.subscribe(value => {
      this.nationalityIdSubmit.emit(value);
    });
  }

  ngOnInit(): void {
    this.nationalityService.list().subscribe(data => {
      this.nationalities = data;
    });
  }

}
