import {Component, OnInit, inject} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';
import {Router} from '@angular/router';
import {AccountService} from '../../data-access/account.service';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-update-country-id-number',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-country-id-number.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateCountryIdNumberComponent implements OnInit {

  private _snackBar = inject(MatSnackBar);
  private navigationService = inject(NavigationService);

  countryIDNumber!: string;
  form!: FormGroup;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      countryIDNumber: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccountDetails().subscribe(data => {
      this.countryIDNumber = data.countryIDNumber;
      this.form.patchValue({
        countryIDNumber: data.countryIDNumber
      });
    });
  }

  onSave(): void {

    if (this.countryIDNumber == this.form.value.countryIDNumber) {
      this._snackBar.open('Número de identificação igual.', 'Fechar');
      return;
    }

    this.accountSecurityDetailService.patchCountryIDNumber(this.form.value).subscribe(
      {
        next: () => {
          this._snackBar.open('Número de identificação atualizado com sucesso.', 'Ok');
        },
        error: () => {
          this._snackBar.open('Erro ao atualizar número de identificação.', 'Fechar');
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
