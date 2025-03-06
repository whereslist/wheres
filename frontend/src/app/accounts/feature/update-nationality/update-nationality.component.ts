import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatRadioModule} from '@angular/material/radio';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {NationalityFormComponent} from 'src/app/nationalities/feature/nationality-form/nationality-form.component';
import {MatSnackBar} from "@angular/material/snack-bar";
import {GoBackButtonComponent} from "../../../shared/ui/go-back-button/go-back-button.component";

@Component({
  selector: 'update-nationality',
  standalone: true,
  imports: [
    MatButtonModule,
    MatRadioModule,
    MatIconModule,
    NationalityFormComponent,
    GoBackButtonComponent
  ],
  templateUrl: './update-nationality.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateNationalityComponent {

  private _snackBar = inject(MatSnackBar);
  private navigationService = inject(NavigationService);
  private selectedNationalityId: number | null = null;

  constructor(private accountSecurityDetailService: AccountSecurityDetailService) {
  }

  onSave(): void {

    if (this.selectedNationalityId !== null) {

      this.accountSecurityDetailService.patchNationality(this.selectedNationalityId).subscribe(
        {
          next: () => {
            this._snackBar.open('Nacionalidade atualizada com sucesso.', 'Ok');
          },
          error: () => {
            this._snackBar.open('Erro ao atualizar nacionalidade.', 'Fechar');
          }
        });
    }
  }

  onNationalityChange(nationalityId: number): void {
    this.selectedNationalityId = nationalityId;
  }

  toGoBack(): void {
    return this.navigationService.back();
  }

}
