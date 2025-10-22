import {ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {AsyncPipe, CommonModule} from "@angular/common";
import {AbstractControl, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatAutocompleteModule, MatAutocompleteTrigger} from "@angular/material/autocomplete";
import {MatInputModule} from "@angular/material/input";
import {FormFieldModel, RemoteDataSource, SearchDataSource} from "../../data-access/model/form-field.model";
import {
  BehaviorSubject,
  catchError,
  combineLatest,
  distinctUntilChanged,
  map, // <--- IMPORTADO
  Observable,
  of,
  startWith,
  switchMap,
  tap
} from "rxjs";
import {SharedLanguageService} from "../../../language/data-access/shared-language.service";
import {IconComponent} from "../../../shared/ui/icon/icon.component";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {filter} from "rxjs/operators";

/**
 * Renders a reactive Material Autocomplete input field.
 * It filters and displays options based on user input and supports multiple
 * data source strategies: static, remote (client-side filtering), and remote-search (server-side filtering).
 */
@Component({
  selector: 'app-control-autocomplete',
  imports: [
    CommonModule,
    AsyncPipe,
    MatAutocompleteModule,
    MatAutocompleteTrigger,
    MatInputModule,
    ReactiveFormsModule,
    IconComponent
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './control-autocomplete.component.html',
  styleUrl: './control-autocomplete.component.css'
})
export class ControlAutocompleteComponent implements OnInit {
  /** The parent FormGroup instance. */
  @Input() formGroup!: FormGroup;
  /** The configuration object for this specific field. */
  @Input() field!: FormFieldModel;

  private dependentDataList$ = new BehaviorSubject<any[]>([]);
  private nonDependentDataList$ = new BehaviorSubject<any[]>([]);
  private destroyRef = inject(DestroyRef);
  private sharedLanguageService = inject(SharedLanguageService);
  private myControl!: AbstractControl;

  /** An Observable stream of filtered items to be displayed in the autocomplete panel. */
  public filteredItems$!: Observable<any[]>;

  // Armazena os nomes das dependências para uso posterior
  private dependencyNames: string[] = [];

  /**
   * Initializes the component by setting up the reactive stream for filtering
   * and subscribing to language changes.
   */
  ngOnInit() {
    this.subscribeToLanguageChanges();
    const dataSource = this.field.dataSource;
    this.myControl = this.formGroup.controls[this.field.name];

    // Normaliza 'dependsOn' para sempre ser um array
    this.dependencyNames = this.field.dependsOn
      ? (Array.isArray(this.field.dependsOn) ? this.field.dependsOn : [this.field.dependsOn])
      : [];

    // --- Stream Setup ---
    const query$ = this.myControl.valueChanges.pipe(
      startWith(this.myControl.value || ''),
      tap(query => console.log(`Query changed for ${this.field.name}:`, query))
    );

    // Este Observable emitirá um objeto com os valores das dependências (ex: {country: ..., region: ...}) ou null.
    let dependency$: Observable<{ [key: string]: any } | null>;

    // --- Dependency Handling ---
    if (this.dependencyNames.length > 0) {
      const dependencyStreams$ = this.dependencyNames.map(depName => {
        const control = this.formGroup.get(depName);
        if (!control) {
          console.warn(`Dependency control "${depName}" not found for "${this.field.name}"`);
          return of(null); // Emite null se o controle não existir
        }
        // Monitora cada controle, começando com seu valor atual
        return control.valueChanges.pipe(startWith(control.value));
      });

      // Stream que emite o estado completo das dependências
      const dependencyState$ = combineLatest(dependencyStreams$).pipe(
        map(values => {
          const depValueMap: { [key: string]: any } = {};
          let allDependenciesMet = true; // Verifica se *todas* as dependências têm valor

          values.forEach((value, index) => {
            const name = this.dependencyNames[index];
            depValueMap[name] = value;
            if (!value) { // Se QUALQUER dependência for nula/falsy
              allDependenciesMet = false;
            }
          });

          return { map: depValueMap, allMet: allDependenciesMet };
        }),
        distinctUntilChanged((prev, curr) => JSON.stringify(prev.map) === JSON.stringify(curr.map)),
        tap(depState => {
          console.log(`Dependencies changed for ${this.field.name}:`, depState.map);

          // Habilita/Desabilita baseado em TODAS as dependências
          if (depState.allMet) {
            // Dependências atendidas (ex: 'region' foi de null para 'Goiás')
            // APENAS HABILITE. Não limpe o valor.
            this.myControl.enable({ emitEvent: false });
          } else {
            // Dependências NÃO atendidas (ex: 'region' foi de 'Goiás' para null)
            // AGORA SIM: Desabilite E LIMPE o valor.
            this.myControl.disable({ emitEvent: false });
            this.myControl.setValue('', { emitEvent: false }); // <-- VALOR MOVIDO PARA CÁ
          }
        })
      );

      // Load dependent data (ONLY for 'remote' type)
      if (dataSource?.type === 'remote') {
        dependencyState$.pipe(
          takeUntilDestroyed(this.destroyRef),
          // Só prossegue se todas as dependências tiverem valor
          switchMap(depState => {
            if (depState.allMet) {
              console.log(`Loading dependent remote data for ${this.field.name} with deps:`, depState.map);
              // Passa o MAPA de dependências para a função load
              return (dataSource as RemoteDataSource).load(depState.map).pipe(
                catchError((err) => {
                  console.error(`Error loading dependent remote data for ${this.field.name}:`, err);
                  return of([]); // Retorna vazio em caso de erro
                })
              );
            } else {
              return of([]); // Dependências não atendidas, envia lista vazia
            }
          })
        ).subscribe(data => {
          console.log(`Loaded dependent data for ${this.field.name}:`, data);
          this.dependentDataList$.next(data); // Atualiza o BehaviorSubject
        });
      }

      // O stream principal (dependency$) deve emitir apenas o MAPA
      dependency$ = dependencyState$.pipe(map(state => state.map));

    } else {
      // No dependency: Enable field and load non-dependent data
      this.myControl.enable({ emitEvent: false });
      dependency$ = of(null); // Default: no dependency

      if (dataSource?.type === 'remote') {
        (dataSource as RemoteDataSource).load().pipe(
          takeUntilDestroyed(this.destroyRef),
          catchError((err) => {
            console.error(`Error loading non-dependent remote data for ${this.field.name}:`, err);
            return of([]);
          })
        ).subscribe(data => {
          console.log(`Loaded non-dependent remote data for ${this.field.name}:`, data);
          this.nonDependentDataList$.next(data); // Update the BehaviorSubject
        });
      } else if (dataSource?.type === 'static') {
        // Handle static data immediately
        this.nonDependentDataList$.next(dataSource.data);
      }
    }

    // --- Filtering Logic ---
    this.filteredItems$ = combineLatest([
      query$,
      dependency$, // Este agora é o Observable<{[key: string]: any} | null>
      // Choose the correct data source based on dependency and type
      this.dependencyNames.length > 0 && dataSource?.type === 'remote'
        ? this.dependentDataList$
        : this.nonDependentDataList$ // Handles non-dependent 'remote' and 'static'
    ]).pipe(
      // *** NEW TAP OPERATOR TO AUTO-SELECT OBJECT ***
      tap(([query, dependencyValueMap, dataList]) => {
        // (Lógica de auto-seleção permanece a mesma)
        if (typeof query === 'string' && query && typeof this.myControl.value === 'string') {
          const displayKey = this.field.displayBy || 'name';
          const matchingItem = dataList.find(item =>
            item && typeof item[displayKey] === 'string'
            && item[displayKey].toLowerCase() === query.toLowerCase()
          );

          if (matchingItem) {
            console.log(`Auto-selecting object for string "${query}" in ${this.field.name}:`, matchingItem);
            this.myControl.setValue(matchingItem, {emitEvent: false});
            this.myControl.markAsDirty();
          }
        }
      }),
      switchMap(([query, dependencyValueMap, dataList]) => {
        const currentQueryValue = this.myControl.value;
        const queryString = (typeof currentQueryValue === 'object' && currentQueryValue !== null)
          ? currentQueryValue[this.field.displayBy || 'name'] || ''
          : currentQueryValue || '';

        // Handle remote-search first (network call)
        if (dataSource?.type === 'remote-search') {

          // Verifica se todas as dependências (se houver) estão atendidas
          const allDepsMet = this.dependencyNames.length === 0 ||
            (!!dependencyValueMap && this.dependencyNames.every(name => !!dependencyValueMap[name]));

          if (!allDepsMet) {
            console.log(`Remote search (${this.field.name}) skipped: Dependencies not met.`);
            return of([]); // Não busca se as dependências não estiverem prontas
          }

          console.log(`Executing remote search (${this.field.name}) - Query: '${queryString}', Dependencies:`, dependencyValueMap);
          // Passa o mapa de dependências (ou undefined se o mapa for nulo)
          const searchResult$ = (dataSource as SearchDataSource).search(queryString, dependencyValueMap ?? undefined);

          return searchResult$.pipe(
            tap(results => console.log(`Remote search results (${this.field.name}):`, results)),
            catchError((err) => {
              console.error(`Remote search error (${this.field.name}):`, err);
              return of([]);
            })
          );
        } else { // Handle local filtering for 'static' and 'remote'
          const filterValue = (queryString || '').toLowerCase();
          if (!filterValue) {
            console.log(`Local filter (${this.field.name}): Empty query, returning full list:`, dataList);
            return of(dataList); // Return full list if query is empty
          }

          const displayKey = this.field.displayBy || 'name';
          const filtered = dataList.filter(item =>
            item && typeof item[displayKey] === 'string'
            && item[displayKey].toLowerCase().includes(filterValue)
          );
          console.log(`Local filter result (${this.field.name}) for '${filterValue}':`, filtered);
          return of(filtered);
        }
      }),
      // Final log before hitting the template
      tap(finalList => console.log(`Final list to template (${this.field.name}):`, finalList))
    );
  }

  /**
   * A function passed to the mat-autocomplete `[displayWith]` input.
   * It determines the string value to display in the input field once an object is selected.
   * @param data The selected item object.
   * @returns The string to display.
   */
  public displayFn = (data: any): string => {
    if (!data) {
      return '';
    }
    if (typeof data === 'string') {
      return data;
    }
    const displayKey = this.field.displayBy || 'name';
    return data[displayKey] || '';
  }

  /**
   * Subscribes to language changes and re-triggers the valueChanges observable
   * to re-filter the list with potentially new translated data.
   */
  private subscribeToLanguageChanges(): void {
    this.sharedLanguageService.getLanguageChange().pipe(
      takeUntilDestroyed(this.destroyRef),
      distinctUntilChanged()
    ).subscribe(() => {
      console.log(`Language change detected for ${this.field.name}, re-triggering value.`);

      // Re-emitting the value to trigger re-filtering
      const control = this.formGroup.controls[this.field.name];
      control.setValue(control.value);

      // --- Recarregar dados dependendo da linguagem ---

      // Exemplo para 'remote' com dependências
      if (this.dependencyNames.length > 0 && this.field.dataSource?.type === 'remote') {
        const depValueMap: { [key: string]: any } = {};
        let allDepsMet = true;

        // Constrói o mapa de dependências a partir dos valores atuais do form
        this.dependencyNames.forEach(depName => {
          const depControl = this.formGroup.get(depName);
          const value = depControl?.value;
          if (!depControl || !value) {
            allDepsMet = false;
          }
          depValueMap[depName] = value;
        });

        if (allDepsMet) {
          (this.field.dataSource as RemoteDataSource).load(depValueMap).pipe(
            catchError(() => of([]))
          ).subscribe(data => this.dependentDataList$.next(data));
        } else {
          this.dependentDataList$.next([]); // Limpa a lista se as dependências não estiverem prontas
        }
      }
      // Exemplo para 'remote' sem dependências
      else if (this.dependencyNames.length === 0 && this.field.dataSource?.type === 'remote') {
        (this.field.dataSource as RemoteDataSource).load().pipe(
          catchError(() => of([]))
        ).subscribe(data => this.nonDependentDataList$.next(data));
      }

      // 'remote-search' e 'static' não precisam de recarga aqui,
      // pois 'remote-search' recarrega a cada digitação
      // e 'static' (se for traduzido) deveria ser tratado em um nível superior (reconstruindo o form)
    });
  }
}
