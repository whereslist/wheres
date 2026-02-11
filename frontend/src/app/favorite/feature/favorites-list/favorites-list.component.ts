import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { FavoriteService } from '../../data-access/favorite.service';
import { FavoriteListDTO } from '../../data-access/model/favorite-list.dto';
import { NavigationService } from '../../../shared/data-access/navigation.service';

type FilterType = 'ALL' | 'PERSON' | 'PLACE' | 'EVENT';

@Component({
    selector: 'app-favorites-list',
    imports: [CommonModule, MatIconModule, MatTooltipModule, TranslateModule, AvatarComponent, ButtonComponent],
    templateUrl: './favorites-list.component.html',
    styleUrl: './favorites-list.component.css'
})
export class FavoritesListComponent implements OnInit {
    private favoriteService = inject(FavoriteService);
    private navigationService = inject(NavigationService);
    private translate = inject(TranslateService);

    private _favorites = signal<FavoriteListDTO[]>([]);
    activeFilter = signal<FilterType>('ALL');

    people = computed(() => this._favorites().filter(i => i.type === 'PERSON'));
    places = computed(() => this._favorites().filter(i => i.type === 'PLACE'));
    events = computed(() => this._favorites().filter(i => i.type === 'EVENT'));
    totalCount = computed(() => this._favorites().length);

    filteredFavorites = computed(() => {
        const filter = this.activeFilter();
        if (filter === 'ALL') return this._favorites();
        return this._favorites().filter(i => i.type === filter);
    });

    filters = [
        { value: 'ALL' as FilterType, labelKey: 'favorites.all', icon: 'apps', count: this.totalCount },
        { value: 'PERSON' as FilterType, labelKey: 'favorites.people', icon: 'person', count: computed(() => this.people().length) },
        { value: 'PLACE' as FilterType, labelKey: 'favorites.places', icon: 'place', count: computed(() => this.places().length) },
        { value: 'EVENT' as FilterType, labelKey: 'favorites.events', icon: 'event', count: computed(() => this.events().length) },
    ];

    ngOnInit() {
        this.loadData();
    }

    loadData() {
        this.favoriteService.myFavorites().subscribe(list => {
            this._favorites.set(list || []);
        });
    }

    goToProfile(item: FavoriteListDTO) {
        if (!item) return;
        this.navigationService.navigate(`${item.aliasName}`);
    }

    goBack() {
        this.navigationService.back();
    }

    unfavorite(event: MouseEvent, item: FavoriteListDTO) {
        event.stopPropagation();
        this.favoriteService.unfavorite(item.type, item.aliasName!).subscribe(() => {
            this._favorites.update(list => list.filter(f => f.aliasName !== item.aliasName));
        });
    }

    getTypeIcon(type: string): string {
        switch (type) {
            case 'PERSON': return 'person';
            case 'PLACE': return 'place';
            case 'EVENT': return 'event';
            default: return 'star';
        }
    }

    getTypeLabel(type: string): string {
        switch (type) {
            case 'PERSON': return this.translate.instant('favorites.person');
            case 'PLACE': return this.translate.instant('favorites.place');
            case 'EVENT': return this.translate.instant('favorites.event');
            default: return '';
        }
    }

    getEmptyIcon(): string {
        switch (this.activeFilter()) {
            case 'PERSON': return 'person_off';
            case 'PLACE': return 'location_off';
            case 'EVENT': return 'event_busy';
            default: return 'star_outline';
        }
    }

    getEmptyTitle(): string {
        switch (this.activeFilter()) {
            case 'PERSON': return this.translate.instant('favorites.emptyPerson');
            case 'PLACE': return this.translate.instant('favorites.emptyPlace');
            case 'EVENT': return this.translate.instant('favorites.emptyEvent');
            default: return this.translate.instant('favorites.emptyAll');
        }
    }

    getEmptyDescription(): string {
        switch (this.activeFilter()) {
            case 'PERSON': return this.translate.instant('favorites.hintPerson');
            case 'PLACE': return this.translate.instant('favorites.hintPlace');
            case 'EVENT': return this.translate.instant('favorites.hintEvent');
            default: return this.translate.instant('favorites.hintAll');
        }
    }
}
