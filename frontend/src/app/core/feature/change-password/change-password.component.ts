import {Component, inject} from '@angular/core';
import {
  AbstractControl,
  FormGroup,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators
} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {RouterLink} from '@angular/router';
import {WheresLogoComponent} from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import {PasswordRequest} from '../../data-access/model/password-request';
import {AccountService} from 'src/app/accounts/data-access/account.service';
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'change-password',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatCardModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    WheresLogoComponent,
    RouterLink
  ],
  templateUrl: './change-password.component.html',
  styleUrl: '../../../shared/ui/shared-card.css'
})
export class ChangePasswordComponent {

  private navigationService = inject(NavigationService);
  private accountService = inject(AccountService);

  form!: FormGroup;
  hidePassword = true;
  hideConfirmPassword = true;

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    }, {validators: this.passwordsMatchValidator});
  }

  passwordsMatchValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
    const password = control.get('password')?.value;
    const confirmPassword = control.get('confirmPassword')?.value;
    return password === confirmPassword ? null : {passwordsMismatch: true};
  };

  onClick(): void {
    this.accountService.changePassword(this.form.value as PasswordRequest).subscribe(
      {
        next: () => {
          this.navigationService.navigate('/login');
        },
        error: (error) => {
          console.log(error)
        }
      }
    );
  }
}
