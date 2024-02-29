
import { Component } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from 'src/app/core/data-access/auth.service';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import { AccountService } from '../account.service';
import { AccountSecurityDetail } from '../account-security-detail';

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
  styleUrl: './questions-validation.component.css'
})
export class QuestionsValidationComponent {
  form!: FormGroup;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService) {
    this.form = this.formBuilder.group({
      countryIDNumber: [''],
      dateOfBirth: [''],
      pinCode: ['']
    });
  }

  onClick(): void {
    this.accountService.questionsValidation(this.form.value as AccountSecurityDetail).subscribe(
      {
        next: () => {
          this.router.navigate(['/change-password']);
          console.log("Deu certo");
        },
        error: (error) => {
          console.log(error);
        }
      }
    );
  }
}
