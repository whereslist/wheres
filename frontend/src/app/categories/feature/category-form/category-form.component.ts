import { AsyncPipe } from '@angular/common';
import { Component, EventEmitter, Input, OnInit, Output, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Observable, map, startWith } from 'rxjs';
import { CategoryResponse } from 'src/app/core/data-access/model/category-response';
import { CategoryService } from '../../data-access/category.service';

@Component({
  selector: 'category-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    AsyncPipe
  ],
  templateUrl: './category-form.component.html',
  styleUrl: './category-form.component.css'
})
export class CategoryFormComponent implements OnInit {

  @Input() categoryId?: number;
  @Output() categoryIdSubmit = new EventEmitter<number>();

  categoryForm!: FormGroup;
  filteredCategories: Observable<CategoryResponse[]> = new Observable<CategoryResponse[]>();
  categories: CategoryResponse[] = [];

  private categoryService = inject(CategoryService);

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {

    this.categoryForm = this.formBuilder.group({
      category: ['', [Validators.required]],
      categoryId: []
    })

    this.categoryService.list().subscribe(data => {
      this.categories = data;
      if (this.categoryId) {
        const initialCategory = this.categories.find(category => category.id === this.categoryId);
        if (initialCategory) {
          this.categoryForm.get('category')!.setValue(initialCategory);
        }
      }

      this.filteredCategories = this.categoryForm.controls['category'].valueChanges.pipe(
        startWith(''),
        map(value => this._filter(value.name || ''))
      );
    });

  }

  private _filter(value: string): CategoryResponse[] {
    const filterValue = value.toLowerCase();
    return this.categories.filter(category => category['name'].toLowerCase().includes(filterValue));
  }

  displayCategory(data: CategoryResponse): string {
    return data && data.name ? data.name : '';
  }

  onCategorySubmit(event: any): void {
    const category = event.option.value;
    this.categoryForm.get('categoryId')!.setValue(category.id);
    this.categoryIdSubmit.emit(category.id);
  }

}
