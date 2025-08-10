import { Component, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router, RouterLink } from '@angular/router';
import { AccountService } from '../../../account/data-access/account.service';
import { WheresLogoComponent } from '../../../shared/ui/text/wheres-logo/wheres-logo.component';

@Component({
    selector: 'app-find-account',
    imports: [
        MatButtonModule,
        MatIconModule,
        MatInputModule,
        MatCardModule,
        ReactiveFormsModule,
        MatFormFieldModule,
        WheresLogoComponent,
        //RouterLink
    ],
    templateUrl: './find-account.component.html',
    styleUrl: '../../../shared/ui/shared-card.css'
})
export class FindAccountComponent {
  formFindAccount!: FormGroup;
  private _snackBar = inject(MatSnackBar);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService) {
    this.formFindAccount = this.formBuilder.group({
      username: ['', Validators.required]
    });
  }

  onClick(): void {
    //const username = this.formFindAccount.get('username')?.value;
    //this.accountService.findAccountSecurityDetailsByUsername(username).subscribe(
    //  {
    //    next: () => {
    //      this.router.navigate(['/questions-validation']);
    //    },
     //   error: (error) => {
     //     console.log(error);
      //    this._snackBar.open('Nome de usuário inválido. Tente novamente.', 'Fechar');
      //  }
     // }
    //);
  }
}
