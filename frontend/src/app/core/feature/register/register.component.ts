import {Component, inject} from '@angular/core';
import {FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {Router, RouterLink} from '@angular/router';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {AccountService} from 'src/app/accounts/data-access/account.service';
import {AccountRequest} from 'src/app/accounts/data-access/model/account-request';
import {NationalityFormComponent} from 'src/app/nationalities/feature/nationality-form/nationality-form.component';
import {MatSnackBar} from '@angular/material/snack-bar';
import {NavigationService} from "../../../shared/data-access/navigation.service";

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
    RouterLink,
    NationalityFormComponent
  ],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {

  private accountService = inject(AccountService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  form!: FormGroup;
  hidePassword = true;
  hidePinCode = true;

  currentPageIndex: number = 0;
  pages: string[] = ['Cadastrar uma conta pessoal', 'Informações pessoais', 'Informações de login e recuperação'];

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      agrees: [false, [Validators.requiredTrue]],
      username: ['', [Validators.required, Validators.minLength(6)]],
      password: ['', [Validators.required, Validators.minLength(6)]],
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

  onSubmit(): void {
    this.accountService.create(this.form.value as AccountRequest).subscribe(
      {
        next: () => {
          this._snackBar.open('Conta criada com sucesso.', 'Ok');
          this.navigationService.navigate('/login');
        },
        error: () => {
          this._snackBar.open('Falha ao criar uma conta.', 'Fechar');
        }
      }
    );
  }

  onNationalityChange(nationalityId: number): void {
    this.form.get('nationalityId')?.setValue(nationalityId);
  }

  checkUsernameAvailability() {
    this.accountService.isUsernameExists(this.form.value.username)
      .subscribe(exists => {
        if (this.form.value.username.length > 6) {
          if (exists) {
            this._snackBar.open('Nome de usuário indisponível.', 'Fechar');
          }
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }

  goToPage(index: number) {
    if (index >= 0 && index < this.pages.length) {
      this.currentPageIndex = index;
    } else {
      this.toGoBack();
    }
  }

  goToNextPage() {
    this.goToPage(this.currentPageIndex + 1);
  }

  goToPreviousPage() {
    this.goToPage(this.currentPageIndex - 1);
  }

}
