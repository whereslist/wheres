import { Component, OnInit, inject } from '@angular/core';
import { FormControl, FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { MatSelectModule } from '@angular/material/select';
import { Router, RouterLink } from '@angular/router';
import { CategoryService } from 'src/app/categories/data-access/category.service';
import { AsyncPipe } from '@angular/common';
import { CategoryResponse } from 'src/app/core/data-access/model/category-response';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { OpeningHourFormComponent } from 'src/app/opening-hour/ui/opening-hour-form/opening-hour-form.component';
import { WeeklyOpeningHourComponent } from 'src/app/opening-hour/feature/weekly-opening-hour/weekly-opening-hour.component';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import { OpeningHourRequest } from 'src/app/opening-hour/data-access/model/opening-hour-request';
import { ClosedDayRequest } from 'src/app/opening-hour/data-access/model/closed-day-request';
import { PlaceRequest } from '../../data-access/place-request';
import { PlaceService } from '../../data-access/place.service';
import { Observable, map, startWith } from 'rxjs';
import { AddressFormComponent } from 'src/app/addresses/feature/address-form/address-form.component';
import { AddressRequest } from 'src/app/addresses/data-access/model/address-request';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

@Component({
  selector: 'new-place',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatSelectModule,
    MatCardModule,
    ReactiveFormsModule,
    MatAutocompleteModule,
    MatFormFieldModule,
    MatRadioModule,
    MatCheckboxModule,
    WheresLogoComponent,
    OpeningHourFormComponent,
    WeeklyOpeningHourComponent,
    AddressFormComponent,
    RouterLink,
    AsyncPipe
  ],
  templateUrl: './new-place.component.html',
  styleUrl: './new-place.component.css'
})
export class NewPlaceComponent implements OnInit {
  showFirstPage = true;
  showSecondPage = false;
  showThirdPage = false;
  address!: AddressRequest;
  openingHours: OpeningHourRequest[] = [];
  closedDays: ClosedDayRequest[] = [];
  categories: CategoryResponse[] = [];
  filteredCategories: Observable<CategoryResponse[]> = new Observable<CategoryResponse[]>();
  newPlaceForm!: FormGroup;
  private categoryService = inject(CategoryService);
  private placeService = inject(PlaceService);
  private navigationService = inject(NavigationService);


  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.categoryService.list().subscribe(categories => {
      this.categories = categories;
    });

    this.newPlaceForm = this.formBuilder.group({
      agrees: [false, [Validators.requiredTrue]],
      placeAlias: ['', [Validators.required]],
      name: ['', [Validators.required]],
      address: [],
      countryCode: [],
      phoneNumber: [],
      category: ['', [Validators.required]],
      categoryId: [, [Validators.required]],
      openingHours: [[]],
      closedDays: [[]],
      isCommercial: [false],
      isMobile: [false],
      isNature: [false],
      isResidence: [false],
      isPublicSpace: [false]
    });

    this.filteredCategories = this.newPlaceForm.controls['category'].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );

  }

  private _filter(value: string): CategoryResponse[] {

    const filterValue = value.toLowerCase();

    return this.categories.filter(category => category['name'].toLowerCase().includes(filterValue));
  }

  displayCategory(category: CategoryResponse): string {
    return category && category.name ? category.name : '';
  }

  onCategorySelected(event: any): void {
    const category = event.option.value;
    console.log(category);
    this.newPlaceForm.get('categoryId')!.setValue(category.id);
  }

  onAddressChange(address: AddressRequest): void {
    this.newPlaceForm.get('address')?.setValue(address);
    this.address = address;
    console.log(address)
  }

  onWeeklyOpeningHoursSubmit(openingHours: OpeningHourRequest[]) {
    this.newPlaceForm.patchValue({
      openingHours: openingHours
    });
  }

  onClosedDaysSubmit(closedDays: ClosedDayRequest[]) {
    this.newPlaceForm.patchValue({
      closedDays: closedDays
    });
  }

  onSubmit(): void {
    this.newPlaceForm.removeControl('category');
    this.placeService.create(this.newPlaceForm.value as PlaceRequest).subscribe(
      {
        next: () => {
          console.log('OK');
        },
        error: (error) => {
          console.log(error)
        }
      }
    );
    this.newPlaceForm.addControl('category', new FormControl(''));
  }

  goBack(): void {
    return this.navigationService.goBack();
  }

  goFirstPage() {
    this.showFirstPage = true;
    this.showSecondPage = false;
    this.showSecondPage = false;
  }

  goSecondPage() {
    this.showFirstPage = false;
    this.showSecondPage = true;
    this.showThirdPage = false;
  }

  goThirdPage() {
    this.showFirstPage = false;
    this.showSecondPage = false;
    this.showThirdPage = true;
  }

  toggleShowFirstPage(): void {
    this.showFirstPage = !this.showFirstPage;
  }

  toggleShowSecondPage(): void {
    this.showSecondPage = !this.showSecondPage;
  }

  toggleShowThirdPage(): void {
    this.showThirdPage = !this.showThirdPage;
  }

}