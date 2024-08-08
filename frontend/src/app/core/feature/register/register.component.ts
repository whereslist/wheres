import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { Router, RouterLink } from '@angular/router';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import { AccountService } from 'src/app/accounts/data-access/account.service';
import { NationalityService } from '../../../nationalities/data-access/nationality.service';
import { Nationality } from '../../data-access/model/nationality';
import { AccountRequest } from 'src/app/accounts/data-access/model/account-request';

@Component({
  selector: 'register',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatCardModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatRadioModule,
    MatCheckboxModule,
    WheresLogoComponent,
    RouterLink
  ],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent implements OnInit {
  showFirstPage = true; // firstName, lastName, date of birth, gender
  showSecondPage = false; // alias, nationality, country id number 
  showThirdPage = false; // username, password, pin code, agrees
  hidePassword = true;
  hidePinCode = true;
  nationalities: Nationality[] = [];
  form!: FormGroup;
  private accountService = inject(AccountService);
  private nationalityService = inject(NationalityService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      agrees: [false, [Validators.requiredTrue]],
      username: ['', [Validators.required]],
      password: ['', [Validators.required]],
      firstName: ['', [Validators.required]],
      lastName: [''],
      countryIDNumber: ['', [Validators.required]],
      dateOfBirth: ['', [Validators.required]],
      gender: ['', [Validators.required]],
      nationalityId: ['', [Validators.required]],
      pinCode: ['', [Validators.required]],
      personAlias: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.nationalityService.list().subscribe(data => {
      this.nationalities = data;
    });
  }

  goFirstPage() {
    this.showFirstPage = true;
    this.showSecondPage = false;
    this.showSecondPage = false;
  }

  goSecondPage() {
    this.showFirstPage = false;
    this.showSecondPage = true;
    this.showThirdPage = false;
  }

  goThirdPage() {
    this.showFirstPage = false;
    this.showSecondPage = false;
    this.showThirdPage = true;
  }

  toggleShowFirstPage(): void {
    this.showFirstPage = !this.showFirstPage;
  }

  toggleShowSecondPage(): void {
    this.showSecondPage = !this.showSecondPage;
  }

  toggleShowThirdPage(): void {
    this.showThirdPage = !this.showThirdPage;
  }

  onSubmit(): void {
    this.accountService.create(this.form.value as AccountRequest).subscribe(
      {
        next: () => {
          this.router.navigate(['/login']);
        },
        error: (error) => {
          console.log(error)
        }
      }
    );
  }

  checkUsernameAvailability() {
    this.accountService.isUsernameExists(this.form.value.username)
      .subscribe(exists => {
        if (exists) {
          console.log('Nome de usuário indisponível');
        } else {
          console.log('Nome de usuário disponível');
        }
      });
  }

}
