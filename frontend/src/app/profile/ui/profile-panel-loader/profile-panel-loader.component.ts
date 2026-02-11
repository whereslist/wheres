import { Component, ContentChild, inject, Input, OnInit, signal, TemplateRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { Observable, of } from 'rxjs';
import { catchError, finalize, tap } from 'rxjs/operators';
import { ProfileTooth } from '../../data-access/model/profile-tooth.enum';
import { ProfileStateService } from '../../data-access/profile-state.service';
import { PageModel } from "../../../shared/data-access/page.model";
import { TranslateModule } from "@ngx-translate/core";

type FetchDataFn<T> = (page: number, size: number) => Observable<PageModel<T>>;

@Component({
  selector: 'app-profile-panel-loader',
  imports: [
    CommonModule,
    MatExpansionModule,
    MatProgressSpinnerModule,
    MatButtonModule,
    TranslateModule
  ],
  templateUrl: './profile-panel-loader.component.html',
  styleUrl: './profile-panel-loader.component.css'
})
export class ProfilePanelLoaderComponent<T> implements OnInit {
  /**
   * O tipo do painel (ex: 'Product') para saber o título.
   */
  @Input() panelType!: ProfileTooth;

  /**
   * A *função* que este componente chamará para buscar dados.
   * Ex: (page, size) => this.productService.getProducts(alias, page, size)
   */
  @Input() fetchDataFn: FetchDataFn<T> = () => of(this.getMockPage());

  /**
   * Para o painel de expansão, define se ele deve começar expandido.
   */
  @Input() expanded: boolean = true;

  // 2. TEMPLATES
  /**
   * O template para renderizar cada item (ex: o 'app-product-card').
   * Isso é passado pelo componente pai (ex: profile-place.component.html).
   */
  @ContentChild('item', { read: TemplateRef }) itemTemplate!: TemplateRef<any>;

  // 3. STATE SIGNALS
  private state = inject(ProfileStateService);
  public items = signal<T[]>([]);
  public isLoading = signal<boolean>(false);
  public error = signal<string | null>(null);

  // Pagination state
  public currentPage = signal(0);
  public totalPages = signal(0);
  public totalElements = signal(0);

  ngOnInit(): void {
    this.loadData();
  }

  public getTitle(): string {
    // Você pode expandir isso para dar títulos melhores
    return this.panelType.toString();
  }

  /**
   * Carrega os dados para a página atual.
   */
  public loadData(): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.fetchDataFn(this.currentPage(), 10) // 10 é o 'size'
      .pipe(
        tap(page => this.handleSuccess(page)),
        catchError(err => this.handleError(err)),
        finalize(() => this.isLoading.set(false))
      ).subscribe();
  }

  private handleSuccess(page: PageModel<T>): void {
    // Adiciona os novos itens à lista existente
    this.items.update(existingItems => [...existingItems, ...page.content]);
    this.totalPages.set(page.totalPages);
    this.totalElements.set(page.totalElements);
    this.currentPage.set(page.number);
  }

  private handleError(err: any): Observable<null> {
    console.error(`Falha ao carregar painel ${this.panelType}`, err);
    this.error.set('Não foi possível carregar os itens.');
    return of(null);
  }

  /**
   * Carrega a próxima página de resultados.
   */
  public loadMore(): void {
    if (this.currentPage() + 1 >= this.totalPages()) return; // Já está na última página

    this.currentPage.update(page => page + 1);
    this.loadData();
  }

  public get hasMorePages(): boolean {
    return this.currentPage() < this.totalPages() - 1;
  }

  /**
   * Usado quando os endpoints reais não estiverem prontos.
   */
  private getMockPage(): PageModel<T> {
    console.warn(`Usando dados mockados para o painel ${this.panelType}.`);
    return {
      content: [], // Retorna vazio por padrão
      totalPages: 0,
      totalElements: 0,
      number: 0,
      size: 10,
      first: true,
      last: true,
      empty: true,
    };
  }
}
