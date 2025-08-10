import {Component, inject} from '@angular/core';
import {FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {RouterLink} from '@angular/router';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {NewPasswordDto} from '../../../account/data-access/model/new-password.dto';
import {AccountService} from '../../../account/data-access/account.service';
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {FormValidationService} from "../../../form/data-access/form-validation.service";

@Component({
    selector: 'change-password',
    imports: [
        MatButtonModule,
        MatIconModule,
        MatInputModule,
        MatCardModule,
        ReactiveFormsModule,
        MatFormFieldModule,
        WheresLogoComponent,
        // RouterLink
    ],
    templateUrl: './change-password.component.html',
    styleUrl: '../../../shared/ui/shared-card.css'
})
export class ChangePasswordComponent {

  readonly formValidationService = inject(FormValidationService);

  private navigationService = inject(NavigationService);
  private accountService = inject(AccountService);

  form!: FormGroup;
  hidePassword = true;
  hideConfirmPassword = true;

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', [Validators.required, Validators.minLength(6)]]
    }, {validators: this.formValidationService.matchFieldsValidator('password', 'confirmPassword')});
  }

  onClick(): void {

    if (this.form.invalid) {
      this.formValidationService.validateAllFormFields(this.form);
      return;
    }

   // this.accountService.changePassword(this.form.value as NewPasswordDto).subscribe(
    //  {
    //    next: () => {
    //      this.navigationService.navigate('/login');
    //    },
    //    error: (error) => {
    //      console.log(error)
    //    }
    //  }
    //);
  }
}
