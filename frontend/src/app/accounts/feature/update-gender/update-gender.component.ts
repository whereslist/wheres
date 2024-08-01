import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router } from '@angular/router';
import { AccountService } from '../../data-access/account.service';
import { AccountSecurityDetailService } from '../../data-access/account-secury-detail.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

@Component({
  selector: 'update-gender',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatRadioModule,
    MatIconModule
  ],
  templateUrl: './update-gender.component.html',
  styleUrl: './update-gender.component.css'
})
export class UpdateGenderComponent implements OnInit {
  gender!: string;
  form!: FormGroup;
  private navigationService = inject(NavigationService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      gender: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.gender = data.gender;
      this.form.patchValue({
        gender: data.gender
      });
    });
  }

  onSave(): void {
    this.accountSecurityDetailService.patchGender(this.form.value).subscribe(
      {
        next: () => {
          console.log("OK");
        },
        error: (error) => { console.log(error) }
      });
  }

  goBack(): void {
    return this.navigationService.goBack();
  }

}

