import { Component } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import { Password } from '../../data-access/password';
import { AccountSecurityDetailService } from '../../data-access/account-security-detail.service';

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
  form!: FormGroup;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      password: ['', Validators.required]
    });
  }

  onClick(): void {
    this.accountSecurityDetailService.changePassword(this.form.value as Password).subscribe(
      {
        next: () => {
          this.router.navigate(['/login']);
        },
        error: (error) => { console.log(error) }
      }
    );
  }
}
