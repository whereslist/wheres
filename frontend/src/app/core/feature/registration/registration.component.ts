import { Component, inject } from '@angular/core';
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
import { Account } from 'src/app/accounts/data-access/account';

interface Nationality {
  value: string;
  viewValue: string;
}

@Component({
  selector: 'registration',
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
  templateUrl: './registration.component.html',
  styleUrl: './registration.component.css'
})
export class RegistrationComponent {
  hide = true;
  form!: FormGroup;
  private accountService = inject(AccountService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      id: [''],
      agrees: [false, [Validators.requiredTrue]],
      username: ['', [Validators.required]],
      password: ['', [Validators.required]],
      name: ['', [Validators.required]],
      surname: ['', [Validators.required]],
      gender: ['', [Validators.required]],
      countryIDNumber: ['', [Validators.required]],
      dateOfBirth: ['', [Validators.required]],
      nationality: ['', [Validators.required]],
      pinCode: ['', [Validators.required]]
    });
  }

  nationalities: Nationality[] = [
    { value: 'AR', viewValue: 'Argentina' },
    { value: 'BR', viewValue: 'Brasil' },
    { value: 'US', viewValue: 'Estados Unidos' },
    { value: 'IS', viewValue: 'Israel' }
  ];

  onSubmit(): void {
    this.accountService.create(this.form.value as Account).subscribe(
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
