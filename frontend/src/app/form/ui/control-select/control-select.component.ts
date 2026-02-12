import { ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnInit } from '@angular/core';
import { FormGroup, FormsModule, ReactiveFormsModule } from "@angular/forms";
import { FormFieldModel } from "../../data-access/model/form-field.model";
import { MatFormField, MatHint, MatLabel } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { debounceTime, distinctUntilChanged } from "rxjs";
import { SharedLanguageService } from "../../../language/data-access/shared-language.service";
import { IconComponent } from "../../../shared/ui/icon/icon.component";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { TranslateModule } from "@ngx-translate/core";

/**
 * Renders a native HTML `<select>` element within a Material Form Field.
 * This component is driven by the `FormFieldModel` configuration and supports
 * populating its options from either a static array or a remote data source.
 */
@Component({
  selector: 'app-control-select',
  imports: [
    FormsModule,
    MatFormField,
    MatInput,
    MatLabel,
    ReactiveFormsModule,
    MatHint,
    IconComponent,
    TranslateModule
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './control-select.component.html',
  styleUrl: './control-select.component.css'
})
export class ControlSelectComponent implements OnInit {

  /** The parent FormGroup instance. */
  @Input() formGroup!: FormGroup;
  /** The configuration object for this specific field. */
  @Input() field!: FormFieldModel;
  /** Holds the array of items to be displayed as options in the select dropdown. */
  public items: any[] = [];
  /** Key used to extract the option value (defaults to 'id'). */
  public trackByKey = 'id';
  /** Key used to extract the option display label (defaults to 'name'). */
  public displayByKey = 'name';

  private destroyRef = inject(DestroyRef);
  private sharedLanguageService = inject(SharedLanguageService);

  /**
   * On component initialization, fetches the initial set of items and
   * subscribes to language changes to allow for dynamic translations.
   */
  ngOnInit(): void {
    // Initialize mapping keys from field configuration (if present) so templates
    // can render arbitrary shapes like { value, label } or { id, name }.
    this.trackByKey = this.field?.trackBy ?? 'id';
    this.displayByKey = this.field?.displayBy ?? 'name';

    this.fetchItems();
    this.subscribeToLanguageChanges();
  }

  /**
   * Fetches items for the dropdown based on the `dataSource` configuration.
   * It handles both 'static' and 'remote' data source types.
   */
  private fetchItems(): void {
    const dataSource = this.field.dataSource;

    if (!dataSource) {
      this.items = [];
      return;
    }

    switch (dataSource.type) {
      case 'static':
        this.items = dataSource.data;
        break;
      case 'remote':
        dataSource.load().pipe(
          takeUntilDestroyed(this.destroyRef)
        ).subscribe(data => {
          this.items = data;
        });
        break;
    }
  }

  /**
   * Subscribes to the application's language service. When the language changes,
   * it re-fetches the items to display the correctly translated options.
   * Uses takeUntilDestroyed to automatically unsubscribe when the component is destroyed.
   */
  private subscribeToLanguageChanges(): void {
    this.sharedLanguageService.getLanguageChange().pipe(
      takeUntilDestroyed(this.destroyRef),
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(() => {
      this.fetchItems();
    });
  }

}
