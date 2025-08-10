import {Component, inject} from '@angular/core';
import {FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {Router} from '@angular/router';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {AccountService} from '../../data-access/account.service';
import {NewAccountDto} from '../../data-access/model/new-account.dto';
import {NationalityFormComponent} from '../../../nationality/feature/nationality-form/nationality-form.component';
import {MatSnackBar} from '@angular/material/snack-bar';
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {AliasService} from "../../../alias/data-access/alias.service";

@Component({
    selector: 'create-account',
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
        NationalityFormComponent
    ],
    templateUrl: './create-account.component.html',
    styleUrl: './create-account.component.css'
})
export class CreateAccountComponent {

  private accountService = inject(AccountService);
  private aliasService = inject(AliasService);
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
      dateOfBirth: ['', [Validators.required]],
      gender: ['', [Validators.required]],
      nationalityId: ['', [Validators.required]],
      pinCode: ['', [Validators.required]],
      personAliasName: ['', Validators.required]
    });
  }

  onSubmit(): void {
    this.accountService.create(this.form.value as NewAccountDto).subscribe(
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
    this.aliasService.checkAvailability(this.form.value.username)
      .subscribe(exists => {
        if (this.form.value.username.length > 6) {
          if (!exists.available) {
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
