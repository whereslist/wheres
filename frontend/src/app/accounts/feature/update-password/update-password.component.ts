import { Component } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/core/data-access/auth.service';
import { AccountService } from '../../data-access/account.service';

@Component({
  selector: 'app-update-password',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-password.component.html',
  styleUrls: ['../../ui/account-detail.component.css', '../../ui/account-form.component.css']
})
export class UpdatePasswordComponent {
  form!: FormGroup;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private authService: AuthService, private accountService: AccountService) {
    this.form = this.formBuilder.group({
      password: ['', Validators.required]
    });
  }

  onSave(): void {
    this.accountService.patchPassword(this.form.value).subscribe(
      {
        next: () => {
          window.location.href = '/login';
          localStorage.clear();
        },
        error: (error) => { console.log(error) }
      });
  }

  goBack(): void {
    this.router.navigate(['my-account']);
  }

}
