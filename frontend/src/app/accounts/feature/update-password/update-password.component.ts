import { Component, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/core/data-access/auth.service';
import { AccountService } from '../../data-access/account.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

@Component({
  selector: 'app-update-password',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-password.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdatePasswordComponent {
  form!: FormGroup;
  private navigationService = inject(NavigationService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private authService: AuthService, private accountService: AccountService) {
    this.form = this.formBuilder.group({
      password: ['', Validators.required]
    });
  }

  onSave(): void {
    this.accountService.patchPassword(this.form.value).subscribe(
      {
        next: () => {
          localStorage.clear();
          window.location.href = '/login';
        },
        error: (error) => { console.log(error) }
      });
  }

  goBack(): void {
    return this.navigationService.goBack();
  }

}
