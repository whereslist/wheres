import { Component, EventEmitter, OnInit, Output, inject } from '@angular/core';
import { CountryResponseDto } from '../../data-access/country-response.dto';
import { CountryService } from '../../data-access/country.service';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable, map, startWith } from 'rxjs';
import { AsyncPipe } from '@angular/common';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatInputModule } from '@angular/material/input';

@Component({
    selector: 'country-form',
    imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatAutocompleteModule,
        AsyncPipe
    ],
    templateUrl: './country-form.component.html',
    styleUrl: './country-form.component.css'
})
export class CountryFormComponent implements OnInit {
  @Output() countryIdSubmit = new EventEmitter<number>();
  countryForm!: FormGroup;
  filteredCountries: Observable<CountryResponseDto[]> = new Observable<CountryResponseDto[]>();
  countries: CountryResponseDto[] = [];
  private countryService = inject(CountryService);

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.countryService.list().subscribe(data => {
      this.countries = data;
    });

    this.countryForm = this.formBuilder.group({
      country: ['', [Validators.required]],
      countryId: []
    })

    this.filteredCountries = this.countryForm.controls['country'].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );
  }

  private _filter(value: string): CountryResponseDto[] {

    const filterValue = value.toLowerCase();

    return this.countries.filter(country => country['name'].toLowerCase().includes(filterValue));
  }

  displayCountry(data: CountryResponseDto): string {
    return data && data.name ? data.name : '';
  }

  onCountrySubmit(event: any): void {
    const country = event.option.value;
    this.countryForm.get('countryId')!.setValue(country.id);
    this.countryIdSubmit.emit(country.id);
  }

}
