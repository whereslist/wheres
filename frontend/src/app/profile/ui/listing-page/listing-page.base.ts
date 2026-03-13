import { inject, signal, OnInit, Directive } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { PageModel } from '../../../shared/data-access/page.model';
import { Observable } from 'rxjs';

@Directive()
export abstract class ListingPageBase<T> implements OnInit {

    protected route = inject(ActivatedRoute);
    protected router = inject(Router);
    protected navigationService = inject(NavigationService);

    items = signal<T[]>([]);
    totalElements = signal<number>(0);
    isLoading = signal<boolean>(false);
    currentPage = signal<number>(0);
    hasMore = signal<boolean>(false);
    currentSort = signal<string>('newest');
    entityName = signal<string>('');

    protected readonly PAGE_SIZE = 10;

    ngOnInit(): void {
        const nav = this.router.getCurrentNavigation();
        const state = nav?.extras?.state ?? history.state;
        if (state?.['entityName']) {
            this.entityName.set(state['entityName']);
        }

        this.route.params.subscribe(params => {
            this.handleParams(params);
            this.currentPage.set(0);
            this.items.set([]);
            this.loadItems();
        });
    }

    loadItems(): void {
        this.isLoading.set(true);
        if (!this.isReadyToLoad()) {
            this.isLoading.set(false);
            return;
        }

        this.fetchItems(this.currentPage(), this.PAGE_SIZE, this.currentSort()).subscribe({
            next: (page) => {
                if (this.currentPage() === 0) {
                    this.items.set(page.content);
                } else {
                    this.items.update(existing => [...existing, ...page.content]);
                }
                this.totalElements.set(page.totalElements);
                this.hasMore.set(!page.last);
                this.isLoading.set(false);
            },
            error: () => this.isLoading.set(false)
        });
    }

    loadMore(): void {
        this.currentPage.update(p => p + 1);
        this.loadItems();
    }

    onSortChange(sort: string): void {
        this.currentSort.set(sort);
        this.currentPage.set(0);
        this.items.set([]);
        this.loadItems();
    }

    goBack(): void {
        this.navigationService.back();
    }

    protected abstract fetchItems(page: number, size: number, sort: string): Observable<PageModel<T>>;
    protected abstract handleParams(params: any): void;
    protected isReadyToLoad(): boolean { return true; }

}
