import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router } from '@angular/router';
import { AccountSecurityDetailService } from '../../data-access/account-secury-detail.service';
import { AccountService } from '../../data-access/account.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

@Component({
  selector: 'app-update-date-of-birth',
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
  templateUrl: './update-date-of-birth.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateDateOfBirthComponent implements OnInit {
  dateOfBirth!: string;
  form!: FormGroup;
  private navigationService = inject(NavigationService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      dateOfBirth: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.dateOfBirth = data.dateOfBirth;
      this.form.patchValue({
        dateOfBirth: data.dateOfBirth
      });
    });
  }

  onSave(): void {
    this.accountSecurityDetailService.patchDateOfBirth(this.form.value).subscribe(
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
