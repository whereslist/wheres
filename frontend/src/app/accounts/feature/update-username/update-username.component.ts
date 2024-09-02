import {Component, OnInit, inject} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router} from '@angular/router';

import {AccountService} from '../../data-access/account.service';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';
import {MatIconModule} from '@angular/material/icon';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'update-username',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-username.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateUsernameComponent implements OnInit {
  private _snackBar = inject(MatSnackBar);
  private accountService = inject(AccountService);
  accountUsername!: string;
  form!: FormGroup;
  private navigationService = inject(NavigationService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      username: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.accountUsername = data.username;
      this.form.patchValue({
        username: data.username
      });
    });
  }

  onSave(): void {
    this.accountService.patchUsername(this.form.value).subscribe(
      {
        next: () => {
          this._snackBar.open('Nome de usuário atualizado com sucesso.', 'Ok');
        },
        error: (error) => {
          this._snackBar.open('Erro ao atualizar nome de usuário.', 'Fechar');
        }
      });
  }

  goBack(): void {
    return this.navigationService.goBack();
  }

}
