import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { PersonProfileDto } from '../../data-access/model/person-profile.dto';
import { PersonService } from '../../data-access/person.service';
import { DatePipe } from '@angular/common';
import { ControlPhotoComponent } from "../../../form/ui/control-photo/control-photo.component";
import { MatSnackBar } from "@angular/material/snack-bar";
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'person-setting',
  imports: [
    RouterLink,
    MatIconModule,
    DatePipe,
    ControlPhotoComponent,
    TranslateModule
  ],
  templateUrl: './person-settings.component.html',
  styleUrl: './person-settings.component.css'
})
export class PersonSettingsComponent implements OnInit {

  private personService = inject(PersonService);
  private snackBar = inject(MatSnackBar);
  private cdr = inject(ChangeDetectorRef);
  private translate = inject(TranslateService);

  person!: PersonProfileDto;

  ngOnInit(): void {
    this.personService.getCurrentPerson().subscribe(data => {
      this.person = data;
    });
  }

  /**
   * Chamado quando o control-photo emite um arquivo selecionado ou nulo.
   * @param file O arquivo de imagem a ser enviado ou nulo para remoção.
   */
  onPhotoSelected(file: File | null): void {
    if (file) {
      this.personService.uploadPhoto(file).subscribe({
        next: (newPhotoUrl) => {
          this.updatePersonPhoto(newPhotoUrl);
          this.snackBar.open(this.translate.instant('photo.updateSuccess'), 'Ok', { duration: 3000 });
        },
        error: () => {
          this.snackBar.open(this.translate.instant('photo.updateError'), 'Ok', { duration: 3000 });
        }
      });
    } else {
      this.personService.removePhoto().subscribe({
        next: () => {
          this.updatePersonPhoto(null);
          this.snackBar.open(this.translate.instant('photo.removeSuccess'), 'Ok', { duration: 3000 });
        },
        error: () => {
          this.snackBar.open(this.translate.instant('photo.removeError'), 'Ok', { duration: 3000 });
        }
      });
    }
  }

  /**
   * Atualiza o objeto 'person' de forma imutável para garantir
   * que a detecção de mudanças do Angular atualize a UI.
   * @param newPhotoUrl A nova URL da foto ou nulo.
   */
  private updatePersonPhoto(newPhotoUrl: string | null): void {
    this.person = {
      ...this.person,
      profile: {
        ...this.person.profile,
        photoUrl: newPhotoUrl
      }
    };
    this.cdr.detectChanges();
  }
}
