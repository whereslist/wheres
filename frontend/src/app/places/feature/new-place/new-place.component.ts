import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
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
import { Category } from 'src/app/core/data-access/model/category';
import { OpeningHourFormComponent } from 'src/app/opening-hour/ui/opening-hour-form/opening-hour-form.component';
import { WeeklyOpeningHourComponent } from 'src/app/opening-hour/feature/weekly-opening-hour/weekly-opening-hour.component';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';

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
    MatFormFieldModule,
    MatRadioModule,
    MatCheckboxModule,
    WheresLogoComponent,
    OpeningHourFormComponent,
    WeeklyOpeningHourComponent,
    RouterLink
  ],
  templateUrl: './new-place.component.html',
  styleUrl: './new-place.component.css'
})
export class NewPlaceComponent implements OnInit {
  showFirstPage = true; // name, category, isOwner
  showSecondPage = false; // place types, phone number
  showThirdPage = false; // address, opening hours, agrees
  categories: Category[] = [];
  form!: FormGroup;
  placeTypesForm!: FormGroup;
  private categoryService = inject(CategoryService);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      agress: [false, [Validators.requiredTrue]],
      name: ['', [Validators.required]],
      isOwner: [false],
      isMobile: [false],
      isNature: [false],
      isResidence: [false],
      isPublicSpace: [false]
    });
  }

  ngOnInit(): void {
    //this.categoryService.list().subscribe(data => {
    //this.categoryService = data;
    //})
  }

  goBack(): void {
    this.router.navigate(['create']);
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