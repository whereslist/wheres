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
import { AccountService } from 'src/app/accounts/account.service';
import { Account } from 'src/app/accounts/account';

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
  formRegistration!: FormGroup;
  private accountService = inject(AccountService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.formRegistration = this.formBuilder.group({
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
    { value: 'BR', viewValue: 'Brasil' },
    { value: 'AR', viewValue: 'Argentina' },
    { value: 'US', viewValue: 'Estados Unidos' }
  ];

  onSubmit(): void {
    this.accountService.create(this.formRegistration.value as Account).subscribe(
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
    this.accountService.isUsernameExists(this.formRegistration.value.username)
      .subscribe(exists => {
        if (exists) {
          console.log('Nome de usuário indisponível');
        } else {
          console.log('Nome de usuário disponível');
        }
      });
  }


}
