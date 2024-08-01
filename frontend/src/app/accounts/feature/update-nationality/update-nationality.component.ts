import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AccountSecurityDetailService } from '../../data-access/account-secury-detail.service';
import { AccountService } from '../../data-access/account.service';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Nationality } from 'src/app/core/data-access/model/nationality';
import { NationalityService } from 'src/app/shared/data-access/nationality.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

@Component({
  selector: 'update-nationality',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-nationality.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateNationalityComponent implements OnInit {
  nationalities: Nationality[] = [];
  form!: FormGroup;
  private nationalityService = inject(NationalityService);
  private navigationService = inject(NavigationService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      nationalityId: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.nationalityService.list().subscribe(data => {
      this.nationalities = data;
    });
  }

  onSave(): void {
    this.accountSecurityDetailService.patchNationality(this.form.value as string).subscribe(
      {
        next: () => {
          console.log("OK");
        },
        error: (error) => { console.log(error) }
      });
  }

  goBack(): void {
    return this.navigationService.goBack();
  }
}
