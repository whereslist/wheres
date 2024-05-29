import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CityFormComponent } from 'src/app/cities/feature/city-form/city-form.component';
import { CountryFormComponent } from 'src/app/countries/feature/country-form/country-form.component';
import { DistrictFormComponent } from 'src/app/districts/feature/district-form/district-form.component';
import { StateFormComponent } from 'src/app/states/feature/state-form/state-form.component';

@Component({
  selector: 'address-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    CountryFormComponent,
    StateFormComponent,
    CityFormComponent,
    DistrictFormComponent
  ],
  templateUrl: './address-form.component.html',
  styleUrl: './address-form.component.css'
})
export class AddressFormComponent implements OnInit {
  selectedCountryId: number | null = null;
  addressForm!: FormGroup;

  constructor(private formBuilder: FormBuilder) { }

  ngOnInit(): void {
    this.addressForm = this.formBuilder.group({
      number: ['', Validators.required],
      unitNumber: [''],
      addressLineRequestDTO: this.formBuilder.group({
        name: ['', Validators.required],
        districtId: ['', Validators.required],
        postalCodeRequestDTO: this.formBuilder.group({
          code: ['', Validators.required],
          countryId: [null, Validators.required]
        })
      })
    });
  }

  onCountryIdSelected(countryId: number): void {
    this.selectedCountryId = countryId;
    console.log('Selected Country ID:', countryId);
  }

}
