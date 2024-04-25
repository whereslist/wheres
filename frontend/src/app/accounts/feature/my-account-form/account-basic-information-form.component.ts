import { Component, OnInit } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AccountService } from '../../data-access/account.service';
import { AccountResponse } from '../../data-access/model/account-response';
import { MatRadioModule } from '@angular/material/radio';
import { MatIconModule } from '@angular/material/icon';
import { DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { AccountBasicInformation } from '../../data-access/model/account-basic-information';
import { AccountSecurityDetailService } from '../../data-access/account-secury-detail.service';

@Component({
  selector: 'account-basic-information-form',
  standalone: true,
  imports: [RouterLink, MatButtonModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule, FormsModule, MatRadioModule, MatIconModule, DatePipe],
  templateUrl: './account-basic-information-form.component.html',
  styleUrl: '../../ui/account-form.component.css'
})
export class AccountBasicInformationFormComponent implements OnInit {
  account!: AccountResponse;
  isEditModeName = false;
  formName!: FormGroup;
  formGender!: FormGroup

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.formName = this.formBuilder.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required]
    });
    this.formGender = this.formBuilder.group({
      gender: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.account = data;
      this.formName.patchValue({
        firstName: data.firstName,
        lastName: data.lastName,
      });
      this.formGender.patchValue({
        gender: data.gender
      });
    });
  }

  onSave(): void {
    this.accountService.patchBasicInformation(this.formName.value as AccountBasicInformation).subscribe({
      next: () => {
        this.accountSecurityDetailService.patchGender(this.formGender.value).subscribe({
          next: () => {
            window.location.reload();
          },
          error: (error) => { console.log(error) }
        });
      },
      error: (error) => { console.log(error) }
    });
  }
}
