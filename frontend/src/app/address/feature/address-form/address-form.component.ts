import {Component, EventEmitter, OnInit, Output} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {CityFormComponent} from '../../../city/feature/city-form/city-form.component';
import {CountryFormComponent} from '../../../country/feature/country-form/country-form.component';
import {DistrictFormComponent} from '../../../district/feature/district-form/district-form.component';
import {StateFormComponent} from '../../../state/feature/state-form/state-form.component';
import {AddressRequest} from '../../data-access/model/address-request';
import {MatIconModule} from "@angular/material/icon";

@Component({
    selector: 'address-form',
    imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        CountryFormComponent,
        StateFormComponent,
        CityFormComponent,
        DistrictFormComponent,
        MatIconModule
    ],
    templateUrl: './address-form.component.html',
    styleUrl: './address-form.component.css'
})
export class AddressFormComponent implements OnInit {

  @Output() addressSubmit = new EventEmitter<AddressRequest>();

  address!: AddressRequest;
  cityId!: number;
  stateId!: number;
  countryId!: number;

  addressForm!: FormGroup;

  constructor(private formBuilder: FormBuilder) {
  }

  ngOnInit(): void {
    this.addressForm = this.formBuilder.group({
      number: [''],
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

    this.addressForm.valueChanges.subscribe(() => {
      this.onAddressSubmit();
    });

    this.addressForm.get('addressLineRequestDTO.postalCodeRequestDTO.countryId')?.valueChanges.subscribe(value => {
      this.countryId = value;
      console.log('Country ID changed:', value);
    });

    this.addressForm.get('addressLineRequestDTO.districtId')?.valueChanges.subscribe(value => {
      console.log('District ID changed:', value);
    });
  }

  onCountryChange(countryId: number): void {
    this.countryId = countryId;
    this.addressForm.get('addressLineRequestDTO.postalCodeRequestDTO.countryId')?.setValue(countryId);
  }

  onDistrictChange(districtId: number): void {
    this.addressForm.get('addressLineRequestDTO.districtId')?.setValue(districtId);
  }

  onCityChange(cityId: number): void {
    this.cityId = cityId;
    console.log(cityId);
  }

  onStateChange(stateId: number): void {
    this.stateId = stateId;
    console.log(stateId);
  }

  onAddressSubmit(): void {
    if (this.addressForm.valid) {
      this.address = this.addressForm.value;
      this.addressSubmit.emit(this.address);
    } else {
      console.log('Form is invalid');
    }
  }

}
