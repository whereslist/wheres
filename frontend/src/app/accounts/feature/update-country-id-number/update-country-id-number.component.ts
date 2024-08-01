import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router } from '@angular/router';
import { AccountService } from '../../data-access/account.service';
import { AccountSecurityDetailService } from '../../data-access/account-secury-detail.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

@Component({
  selector: 'app-update-country-id-number',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-country-id-number.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateCountryIdNumberComponent implements OnInit {
  countryIDNumber!: string;
  form!: FormGroup;
  private navigationService = inject(NavigationService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      countryIDNumber: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.countryIDNumber = data.countryIDNumber;
      this.form.patchValue({
        countryIDNumber: data.countryIDNumber
      });
    });
  }

  onSave(): void {
    this.accountSecurityDetailService.patchCountryIDNumber(this.form.value).subscribe(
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
