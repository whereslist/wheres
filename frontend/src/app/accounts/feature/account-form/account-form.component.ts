import { Component, OnInit } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AccountService } from '../../data-access/account.service';
import { Account } from '../../data-access/account';
import { MatRadioModule } from '@angular/material/radio';
import { MatIconModule } from '@angular/material/icon';
import { DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { AccountBasicInfo } from '../../data-access/account-basic-info';

@Component({
  selector: 'account-form',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule, FormsModule, MatRadioModule, MatIconModule, DatePipe],
  templateUrl: './account-form.component.html',
  styleUrl: '../../ui/account-form.component.css'
})
export class AccountFormComponent implements OnInit {
  account!: Account;
  isEditModeName = false;
  form!: FormGroup;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService) {
    this.form = this.formBuilder.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      gender: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.account = data;
      this.form.patchValue({
        firstName: data.firstName,
        lastName: data.lastName,
        gender: data.gender
      });
    });
  }

  onSave(): void {
    this.accountService.patchBasicInformation(this.form.value as AccountBasicInfo).subscribe(
      {
        next: () => {
          window.location.reload();
        },
        error: (error) => { console.log(error) }
      });
  }
}
