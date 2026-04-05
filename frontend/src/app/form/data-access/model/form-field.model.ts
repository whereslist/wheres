import { ValidatorConfigModel } from "./validator-config.model";
import { Observable } from "rxjs";
import { AsyncValidatorConfigModel } from "./async-validator-config.model";

/**
 * @interface StaticDataSource
 * Defines a data source where the options are provided as a static array.
 * Ideal for short, unchanging lists (e.g., genders, statuses).
 */
export interface StaticDataSource {
  type: 'static';
  data: any[];
}

/**
 * @interface RemoteDataSource
 * Defines a data source that fetches a complete list of options from a remote endpoint.
 * The `load` function should return an Observable that emits the array of items.
 * Best for moderately sized lists that need to be fetched once.
 */
export interface RemoteDataSource {
  type: 'remote';
  load: (dependencies?: { [key: string]: any }) => Observable<any[]>;
}

/**
 * @interface SearchDataSource
 * Defines a data source for autocomplete fields that fetches options based on a user's search query.
 * The `search` function takes the query string and returns an Observable of matching items.
 * This is the most efficient method for very large datasets.
 */
export interface SearchDataSource {
  type: 'remote-search';
  search: (query: string, dependencies?: { [key: string]: any }) => Observable<any[]>;
}

/**
 * @interface ReverseGeocodeDataSource
 * Defines a data source for reverse geocoding (coordinates -> address).
 * The `search` function receives longitude and latitude and returns an Observable of results.
 */
export interface ReverseGeocodeDataSource {
  type: 'reverse-geocode';
  search: (longitude: number, latitude: number) => Observable<any[]>;
}

/**
 * A union type representing all possible data source configurations for a form field.
 */
export type FieldDataSource = StaticDataSource | RemoteDataSource | SearchDataSource | ReverseGeocodeDataSource;

/**
 * @interface Option
 * Represents a single option for fields like 'radio' or 'select'.
 */
export interface Option {
  value: any;
  label: string;
  icon?: string;
}

/**
 * @interface FormFieldModel
 * The central configuration object that defines the structure and behavior of a single form field.
 * This interface is used by the dynamic form components to render the appropriate input control.
 */
export interface FormFieldModel {
  /** The unique identifier for the form control. This will be used as the key in the FormGroup. */
  name: string;

  /** The type of input control to render. */
  type:
  'text' |
  'number' |
  'date' |
  'datetime-local' |
  'password' |
  'select' |
  'autocomplete' |
  'checkbox' |
  'textarea' |
  'radio' |
  'photo' |
  'map' |
  'rating' |
  'slider' |
  'toggle-group' |
  'chip-list' |
  'money';
  /** The text that appears as the label for the form field. */
  label: string;

  /** The maximum number of characters allowed in the input field. */
  maxlength?: number;

  /** For list-like controls (e.g. chip-list), limits how many items can be added. */
  maxItems?: number;

  /** The Material Form Field appearance style. Defaults to 'outline' if not specified. */
  appearance?: 'outline' | 'fill';

  /** A custom CSS class to apply to the field's container element for specific styling. */
  containerClass?: string;

  /** An identifier used to group multiple fields into a single visual row in the form layout. */
  row?: string;

  /** For 'textarea' fields, specifies the number of visible text lines. */
  rows?: number;

  /** If true, the form will be hidden. */
  hide?: boolean;

  /** If true, the <mat-label> outside the mat-form-field will be hidden. */
  hideLabel?: boolean;

  /** If true, the space for validation messages (mat-error) will not be rendered. */
  hideMessageValidation?: boolean;

  /** An array of synchronous validator configurations for the form control. */
  validators?: ValidatorConfigModel[];

  /** An array of asynchronous validator configurations for the form control. */
  asyncValidators?: AsyncValidatorConfigModel[];

  /** The data source configuration for fields that require a list of options, like 'select' and 'autocomplete'. */
  dataSource?: FieldDataSource;

  /** Configuration for mapping address fields when using a 'map' type field. */
  mapUpdateFields?: {
    fullAddress?: string;
    street?: string;
    postcode?: string;
    place?: string;
    regionCode?: string;
    countryCode?: string;
  };

  /** The property name on the option object to use for tracking in *ngFor loops (defaults to 'id'). */
  trackBy?: string;

  /** The property name on the option object to display in the UI (defaults to 'name'). */
  displayBy?: string;

  /** An array of options for 'radio' button groups. */
  options?: Option[];

  /** A static string to display as a prefix inside the mat-form-field. */
  textPrefix?: string;

  /** A hint message displayed above the form field. */
  hintTop?: string;

  /** A hint message displayed below the form field at the end (right). */
  hintText?: string;

  /** For fields with character limits, this displays a character count (e.g., "12 / 250"). */
  hintNumber?: number;

  /** The name of an icon to display as a prefix. */
  iconPrefix?: string;

  /** The name of an icon to display as a suffix. */
  iconSuffix?: string;

  /** The placeholder text to display inside the input field. */
  placeholder?: string;

  /** Preferred inputmode for the underlying input (helps mobile keyboards). */
  inputMode?: string;

  /** If provided, render a select control as a prefix inside the input. Name of the control in the same FormGroup. */
  prefixSelectName?: string;

  /** Options to render inside the prefix select (array of { value, label }). */
  prefixOptions?: any[];

  /** (Money) name of form control to store the numeric value. If omitted, defaults to `name + 'Price'`. */
  priceControlName?: string;

  /** (Money) name of form control to store the currency. If omitted, defaults to `name + 'Currency'`. */
  currencyControlName?: string;

  /** (Money) list of currency options to show in the currency select. Each item: { value, label }. */
  currencies?: any[];

  /** The initial value for the form control. */
  defaultValue?: any;

  /** If true, the form control will be disabled on initialization. */
  disabled?: boolean;

  /**
   * Names of other controls in the same FormGroup that this field depends on.
   * The values of those controls (keyed by their names) will be passed to the dataSource.
   */
  dependsOn?: string | string[];

  /** For checkbox groups, this contains an array of subfield configurations. */
  fields?: FormFieldModel[];

  /** (Slider) O valor mínimo do slider. Padrão: 0 */
  sliderMin?: number;

  /** (Slider) O valor máximo do slider. Padrão: 100 */
  sliderMax?: number;

  /** (Slider) O incremento (passo) do slider. Padrão: 1.
   * Também define o intervalo dos 'ticks' se sliderShowTickMarks for true. */
  sliderStep?: number;

  /** (Slider) Se 'true', exibe o "thumb label" (balão com valor) ao interagir.
   * (Substitui a antiga 'thumbLabel'). Padrão: false */
  sliderDiscrete?: boolean;

  /** (Slider) Se 'true', exibe os 'ticks' (marcas) no slider, baseados no 'sliderStep'.
   * (Substitui a antiga 'tickInterval'). Padrão: false */
  sliderShowTickMarks?: boolean;

  /** * (Slider) Uma função para formatar o valor antes de exibi-lo no "thumb label".
   * Recebe o valor numérico e deve retornar a string ou número a ser exibido.
   * Requer 'sliderDiscrete: true' para ter efeito.
   */
  sliderDisplayWith?: (value: number) => string;

  /**
   * The step number this field belongs to when using a stepper form layout.
   * Fields with the same step number will be grouped together in the same step.
   * If not specified, the field will be placed in step 0 (first step).
   */
  step?: number;

  /**
   * When set, this field is enabled only when the specified sibling field has the specified value.
   * Otherwise the field is disabled. The field resets to `defaultValue` when disabled.
   * Currently supported by: toggle-group.
   */
  enableWhen?: { field: string; value: any };

  /**
   * When set, this field is hidden from the form when the specified sibling field has the specified value.
   */
  hideWhen?: { field: string; value: any };

  /**
   * When set, this field is only visible when the specified sibling field has the specified value.
   */
  showWhen?: { field: string; value: any };

}
