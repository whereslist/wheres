import { Component, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { WheresLogoComponent } from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import { AccountSecurityDetail } from '../../../accounts/data-access/model/account-security-detail';
import { AccountSecurityDetailService } from 'src/app/accounts/data-access/account-secury-detail.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'questions-validation',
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
  templateUrl: './questions-validation.component.html',
  styleUrl: '../../../shared/ui/shared-card.css'
})
export class QuestionsValidationComponent {
  form!: FormGroup;
  private accountSecurityDetailService = inject(AccountSecurityDetailService);
  private _snackBar = inject(MatSnackBar);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      countryIDNumber: ['', Validators.required],
      dateOfBirth: ['', Validators.required],
      pinCode: ['', Validators.required]
    });
  }

  onClick(): void {
    this.accountSecurityDetailService.questionsValidation(this.form.value as AccountSecurityDetail).subscribe(
      {
        next: () => {
          this.router.navigate(['/change-password']);
        },
        error: (error) => {
          this._snackBar.open('Informações inválidas. Tente novamente desde o início.', 'Fechar');
          this.router.navigate(['/find-account']);
        }
      }
    );
  }
}
