import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { PersonService } from '../../data-access/person.service';
import { ProfileLinkPageService } from '../../../profile-link-page/data-access/profile-link-page.service';
import {
    ProfileLinkEntityType,
    ProfileLinkPageDto,
    ProfileLinkPageItemDto,
    UpsertProfileLinkPageRequestDto
} from '../../../profile-link-page/data-access/model/profile-link-page.model';
import { OwnerProfileOption, OwnerProfileOptionsService } from '../../../account/data-access/owner-profile-options.service';
import {
    OwnerLinkableEntitiesResponse,
    OwnerLinkableEntitiesService
} from '../../../account/data-access/owner-linkable-entities.service';

interface EntityChoice {
    entityType: ProfileLinkEntityType;
    aliasName: string;
    name: string;
    value: string;
}

@Component({
    selector: 'app-update-me-page',
    imports: [
        FormsModule,
        RouterLink,
        MatFormFieldModule,
        MatInputModule,
        MatSelectModule,
        MatCheckboxModule,
        MatButtonModule,
        MatIconModule,
        TranslateModule,
        ButtonComponent
    ],
    templateUrl: './update-me-page.component.html',
    styleUrl: './update-me-page.component.css'
})
export class UpdateMePageComponent implements OnInit {

    private static readonly ENTITY_SELECTION_SEPARATOR = '::';

    private personService = inject(PersonService);
    private profileLinkPageService = inject(ProfileLinkPageService);
    private ownerOptionsService = inject(OwnerProfileOptionsService);
    private ownerLinkableEntitiesService = inject(OwnerLinkableEntitiesService);
    private snackBar = inject(MatSnackBar);
    private translate = inject(TranslateService);
    private navigationService = inject(NavigationService);

    aliasName = signal<string>('');
    isLoading = signal<boolean>(true);
    isSaving = signal<boolean>(false);
    page = signal<ProfileLinkPageDto | null>(null);
    savedPublishedState = signal<boolean>(false);
    useEntityProfileHeader = signal<boolean>(true);
    ownerDefaultTitle = signal<string>('');
    ownerDefaultSubtitle = signal<string>('');

    readonly entityTypeOptions: ProfileLinkEntityType[] = [
        'PERSON',
        'SERVICE_PROVIDER',
        'PLACE',
        'EVENT',
        'PRODUCT',
        'SERVICE',
        'ANNOUNCEMENT',
        'ACTIVITY',
        'POST',
        'COMMUNITY'
    ];

    listableOwnerOptionsByEntityType: Partial<Record<ProfileLinkEntityType, OwnerProfileOption[]>> = {};
    listableChildOptionsByEntityType: Partial<Record<ProfileLinkEntityType, OwnerProfileOption[]>> = {};

    readonly quickSectionLinks = [
        { key: 'services', path: 'services' },
        { key: 'events', path: 'events' },
        { key: 'items', path: 'items' },
        { key: 'announcements', path: 'announcements' },
        { key: 'activities', path: 'activities' }
    ] as const;

    private readonly ownedEntityTypeOrder: ProfileLinkEntityType[] = [
        'PERSON',
        'SERVICE_PROVIDER',
        'PLACE',
        'EVENT',
        'COMMUNITY',
        'SERVICE',
        'PRODUCT',
        'ANNOUNCEMENT',
        'ACTIVITY'
    ];

    ngOnInit(): void {
        this.personService.getCurrentPerson().subscribe({
            next: (person) => {
                this.aliasName.set(person.aliasName);
                this.ownerDefaultTitle.set(person.profile?.name || '');
                this.ownerDefaultSubtitle.set(person.profile?.description || '');
                this.loadOwnerOptions();
                this.loadLinkableChildEntities();
                this.loadPage(person.aliasName);
            },
            error: () => {
                this.isLoading.set(false);
            }
        });
    }

    addExternalItem(): void {
        const current = this.page();
        if (!current) return;
        if (current.items.length >= 20) {
            this.showMaxItemsMessage();
            return;
        }

        const next = [...current.items, {
            type: 'EXTERNAL_LINK',
            label: '',
            url: '',
            entityType: null,
            entityAliasOrSlug: null,
            position: current.items.length,
            isActive: true
        } as ProfileLinkPageItemDto];

        this.page.set({ ...current, items: next });
    }

    addInternalItem(): void {
        const current = this.page();
        if (!current) return;
        const ownedEntities = this.getOwnedEntityChoices();
        if (ownedEntities.length === 0) {
            this.snackBar.open(this.translate.instant('settings.updateMePage.noOwnedEntities'), this.translate.instant('form.ok'), { duration: 3000 });
            return;
        }
        if (current.items.length >= 20) {
            this.showMaxItemsMessage();
            return;
        }

        const firstOwnedEntity = ownedEntities.find(choice => !this.isOwnedChoiceSelected(choice.value));
        if (!firstOwnedEntity) {
            this.snackBar.open(this.translate.instant('settings.updateMePage.allOwnedEntitiesAlreadyAdded'), this.translate.instant('form.ok'), { duration: 3000 });
            return;
        }

        const next = [...current.items, {
            type: 'INTERNAL_ENTITY',
            label: firstOwnedEntity.name,
            url: null,
            entityType: firstOwnedEntity.entityType,
            entityAliasOrSlug: firstOwnedEntity.aliasName,
            position: current.items.length,
            isActive: true
        } as ProfileLinkPageItemDto];

        this.page.set({ ...current, items: next });
    }

    quickAddOwnerOption(entityType: ProfileLinkEntityType, option: OwnerProfileOption): void {
        const current = this.page();
        if (!current) return;

        if (current.items.length >= 20) {
            this.showMaxItemsMessage();
            return;
        }

        const exists = current.items.some(item =>
            item.type === 'INTERNAL_ENTITY'
            && item.entityType === entityType
            && (item.entityAliasOrSlug || '').trim().toLowerCase() === option.aliasName.trim().toLowerCase()
        );

        if (exists) {
            this.snackBar.open(this.translate.instant('settings.updateMePage.duplicateItem'), this.translate.instant('form.ok'), { duration: 2500 });
            return;
        }

        const next = [...current.items, {
            type: 'INTERNAL_ENTITY',
            label: option.name,
            url: null,
            entityType,
            entityAliasOrSlug: option.aliasName,
            position: current.items.length,
            isActive: true
        } as ProfileLinkPageItemDto];

        this.page.set({ ...current, items: next });
    }

    quickAddChoice(choice: EntityChoice): void {
        this.quickAddOwnerOption(choice.entityType, {
            aliasName: choice.aliasName,
            name: choice.name,
            photoUrl: null,
            type: 'SERVICE_PROVIDER'
        });
    }

    quickAddSection(pathSegment: string): void {
        const current = this.page();
        const aliasName = this.aliasName();
        if (!current || !aliasName) return;

        if (current.items.length >= 20) {
            this.showMaxItemsMessage();
            return;
        }

        const sectionUrl = this.buildAbsoluteSectionUrl(aliasName, pathSegment);
        const sectionLabel = this.translate.instant(`settings.updateMePage.section.${pathSegment}`);

        const exists = current.items.some(item =>
            item.type === 'EXTERNAL_LINK'
            && (item.url || '').trim().toLowerCase() === sectionUrl.toLowerCase()
        );

        if (exists) {
            this.snackBar.open(this.translate.instant('settings.updateMePage.duplicateItem'), this.translate.instant('form.ok'), { duration: 2500 });
            return;
        }

        const next = [...current.items, {
            type: 'EXTERNAL_LINK',
            label: sectionLabel,
            url: sectionUrl,
            entityType: null,
            entityAliasOrSlug: null,
            position: current.items.length,
            isActive: true
        } as ProfileLinkPageItemDto];

        this.page.set({ ...current, items: next });
    }

    removeItem(index: number): void {
        const current = this.page();
        if (!current) return;
        const next = [...current.items];
        next.splice(index, 1);
        this.page.set({ ...current, items: this.reindex(next) });
    }

    moveItem(index: number, direction: -1 | 1): void {
        const current = this.page();
        if (!current) return;
        const target = index + direction;
        if (target < 0 || target >= current.items.length) return;

        const next = [...current.items];
        [next[index], next[target]] = [next[target], next[index]];
        this.page.set({ ...current, items: this.reindex(next) });
    }

    onInternalOptionChanged(item: ProfileLinkPageItemDto, value: string): void {
        if (this.isOwnedChoiceSelected(value, item)) {
            this.snackBar.open(this.translate.instant('settings.updateMePage.duplicateItem'), this.translate.instant('form.ok'), { duration: 2500 });
            return;
        }

        const [entityTypeRaw, aliasName] = this.splitEntitySelectionValue(value);
        const entityType = this.isProfileLinkEntityType(entityTypeRaw) ? entityTypeRaw : null;

        item.entityType = entityType;
        item.entityAliasOrSlug = aliasName || null;

        const selectedEntity = this.getOwnedEntityChoices().find(choice =>
            choice.entityType === entityType && choice.aliasName === aliasName
        );

        if (selectedEntity && !(item.label || '').trim()) {
            item.label = selectedEntity.name;
        }
    }

    getOptionsFor(item: ProfileLinkPageItemDto): OwnerProfileOption[] {
        if (!item.entityType) return [];
        return this.listableOwnerOptionsByEntityType[item.entityType] || [];
    }

    isListableEntityType(entityType: ProfileLinkEntityType | null | undefined): boolean {
        if (!entityType) return false;
        return !!this.listableOwnerOptionsByEntityType[entityType] || !!this.listableChildOptionsByEntityType[entityType];
    }

    getOwnedEntityChoices(): Array<{ entityType: ProfileLinkEntityType; aliasName: string; name: string; value: string }> {
        const choices: EntityChoice[] = [];
        const allSources: Array<Partial<Record<ProfileLinkEntityType, OwnerProfileOption[]>>> = [
            this.listableOwnerOptionsByEntityType,
            this.listableChildOptionsByEntityType
        ];

        for (const source of allSources) {
            for (const entityType of Object.keys(source) as ProfileLinkEntityType[]) {
                const options = source[entityType] || [];
                for (const option of options) {
                    choices.push({
                        entityType,
                        aliasName: option.aliasName,
                        name: option.name,
                        value: this.buildEntitySelectionValue(entityType, option.aliasName)
                    });
                }
            }
        }

        const uniqueByValue = new Map<string, EntityChoice>();
        for (const choice of choices) {
            if (!uniqueByValue.has(choice.value)) {
                uniqueByValue.set(choice.value, choice);
            }
        }

        return Array.from(uniqueByValue.values());
    }

    getOwnedEntityGroups(): Array<{
        entityType: ProfileLinkEntityType;
        labelKey: string;
        choices: EntityChoice[];
    }> {
        const choices = this.getOwnedEntityChoices();

        return this.ownedEntityTypeOrder
            .map(entityType => {
                const groupedChoices = choices.filter(choice => choice.entityType === entityType);
                return {
                    entityType,
                    labelKey: this.getEntityTypeLabelKey(entityType),
                    choices: groupedChoices
                };
            })
            .filter(group => group.choices.length > 0);
    }

    private loadLinkableChildEntities(): void {
        this.ownerLinkableEntitiesService.getMyLinkableEntities().subscribe({
            next: (response) => {
                this.listableChildOptionsByEntityType = this.toChildOptionsByEntityType(response);
            },
            error: () => {
                this.listableChildOptionsByEntityType = {};
            }
        });
    }

    private toChildOptionsByEntityType(response: OwnerLinkableEntitiesResponse): Partial<Record<ProfileLinkEntityType, OwnerProfileOption[]>> {
        return {
            SERVICE: (response.services || []).map(service => ({
                aliasName: service.slug,
                name: service.name,
                photoUrl: service.photoUrl,
                type: 'SERVICE_PROVIDER'
            })),
            PRODUCT: (response.products || []).map(product => ({
                aliasName: product.slug,
                name: product.name,
                photoUrl: product.photoUrl,
                type: 'SERVICE_PROVIDER'
            })),
            ANNOUNCEMENT: (response.announcements || []).map(announcement => ({
                aliasName: announcement.slug,
                name: announcement.name,
                photoUrl: announcement.photoUrl,
                type: 'SERVICE_PROVIDER'
            })),
            ACTIVITY: (response.activities || []).map(activity => ({
                aliasName: activity.slug,
                name: activity.name,
                photoUrl: activity.photoUrl,
                type: 'SERVICE_PROVIDER'
            }))
        };
    }

    getEntityTypeMaterialIcon(entityType: ProfileLinkEntityType): string {
        return {
            PERSON: 'person',
            SERVICE_PROVIDER: 'business_center',
            EVENT: 'event',
            PLACE: 'place',
            COMMUNITY: 'groups',
            PRODUCT: 'inventory_2',
            SERVICE: 'handyman',
            ANNOUNCEMENT: 'campaign',
            ACTIVITY: 'local_activity',
            POST: 'article'
        }[entityType] || 'link';
    }

    isOwnedChoiceSelected(value: string, currentItem?: ProfileLinkPageItemDto): boolean {
        const [entityTypeRaw, aliasName] = this.splitEntitySelectionValue(value);
        const entityType = this.isProfileLinkEntityType(entityTypeRaw) ? entityTypeRaw : null;

        if (!entityType || !aliasName) return false;

        const page = this.page();
        if (!page) return false;

        return page.items.some(item =>
            item !== currentItem
            && item.type === 'INTERNAL_ENTITY'
            && item.entityType === entityType
            && ((item.entityAliasOrSlug || '').trim().toLowerCase() === aliasName.trim().toLowerCase())
        );
    }

    getInternalSelectionValue(item: ProfileLinkPageItemDto): string | null {
        if (!item.entityType || !item.entityAliasOrSlug) return null;
        return this.buildEntitySelectionValue(item.entityType, item.entityAliasOrSlug);
    }

    hasItemError(item: ProfileLinkPageItemDto): boolean {
        const normalized = this.normalizeItem(item);

        if (!normalized.label || !normalized.label.trim()) return true;

        if (normalized.type === 'EXTERNAL_LINK') {
            return !this.isValidHttpsUrl(normalized.url);
        }

        return !(normalized.entityType && normalized.entityAliasOrSlug && normalized.entityAliasOrSlug.trim());
    }

    canSave(): boolean {
        const current = this.page();
        if (!current) return false;
        return current.items.every(item => !this.hasItemError(item));
    }

    savePageSettings(): void {
        this.saveWithMessage('settings.updateMePage.saveSettingsSuccess');
    }

    saveLinksAndEntities(): void {
        this.saveWithMessage('settings.updateMePage.saveLinksSuccess');
    }

    getPublishStatusTextKey(): string {
        if (this.isPublishStatusPending()) {
            return this.page()?.isPublished
                ? 'settings.updateMePage.publishStatusPendingPublish'
                : 'settings.updateMePage.publishStatusPendingUnpublish';
        }

        return this.savedPublishedState()
            ? 'settings.updateMePage.publishStatusPublished'
            : 'settings.updateMePage.publishStatusUnpublished';
    }

    getPublishStatusHintKey(): string {
        if (this.isPublishStatusPending()) {
            return this.page()?.isPublished
                ? 'settings.updateMePage.publishStatusPendingPublishHint'
                : 'settings.updateMePage.publishStatusPendingUnpublishHint';
        }

        return this.savedPublishedState()
            ? 'settings.updateMePage.publishStatusPublishedHint'
            : 'settings.updateMePage.publishStatusUnpublishedHint';
    }

    getPublishStatusIcon(): string {
        if (this.isPublishStatusPending()) {
            return 'schedule';
        }
        return this.savedPublishedState() ? 'public' : 'visibility_off';
    }

    getPublishStatusClass(): 'published' | 'unpublished' | 'pending' {
        if (this.isPublishStatusPending()) {
            return 'pending';
        }
        return this.savedPublishedState() ? 'published' : 'unpublished';
    }

    isPublishStatusPending(): boolean {
        const current = this.page();
        if (!current) return false;
        return current.isPublished !== this.savedPublishedState();
    }

    save(): void {
        this.saveWithMessage('settings.updateMePage.saveSuccess');
    }

    private saveWithMessage(successMessageKey: string): void {
        const current = this.page();
        if (!current || this.isSaving() || !this.aliasName()) return;

        if (!this.canSave()) {
            this.snackBar.open(this.translate.instant('settings.updateMePage.reviewRequired'), this.translate.instant('form.ok'), { duration: 3500 });
            return;
        }

        const items = this.reindex(current.items).map((rawItem, index) => {
            const item = this.normalizeItem(rawItem);

            return {
                type: item.type,
                label: (item.label || '').trim(),
                url: item.type === 'EXTERNAL_LINK' ? ((item.url || '').trim() || null) : null,
                entityType: item.type === 'INTERNAL_ENTITY' ? (item.entityType || null) : null,
                entityAliasOrSlug: item.type === 'INTERNAL_ENTITY' ? ((item.entityAliasOrSlug || '').trim() || null) : null,
                position: index,
                isActive: item.isActive
            }
        });

        const payload: UpsertProfileLinkPageRequestDto = {
            title: this.useEntityProfileHeader() ? null : ((current.title || '').trim() || null),
            subtitle: this.useEntityProfileHeader() ? null : ((current.subtitle || '').trim() || null),
            isPublished: current.isPublished,
            items
        };

        this.isSaving.set(true);
        this.profileLinkPageService.upsert(this.aliasName(), payload).subscribe({
            next: (saved) => {
                this.page.set({ ...saved, items: this.reindex(saved.items || []) });
                this.savedPublishedState.set(!!saved.isPublished);
                this.isSaving.set(false);
                this.snackBar.open(this.translate.instant(successMessageKey), this.translate.instant('form.ok'), { duration: 2500 });
            },
            error: () => {
                this.isSaving.set(false);
                this.snackBar.open(this.translate.instant('settings.updateMePage.saveError'), this.translate.instant('form.ok'), { duration: 3000 });
            }
        });
    }

    goBack(): void {
        this.navigationService.back();
    }

    onUseEntityProfileHeaderChange(checked: boolean): void {
        this.useEntityProfileHeader.set(checked);

        if (!checked) {
            const current = this.page();
            if (!current) return;

            this.page.set({
                ...current,
                title: (current.title || '').trim() ? current.title : (this.ownerDefaultTitle() || null),
                subtitle: (current.subtitle || '').trim() ? current.subtitle : (this.ownerDefaultSubtitle() || null)
            });
        }
    }

    private loadOwnerOptions(): void {
        this.ownerOptionsService.getMyOwnerOptions().subscribe({
            next: (options) => {
                this.listableOwnerOptionsByEntityType = {
                    PERSON: options.person ? [options.person] : [],
                    PLACE: options.places || [],
                    EVENT: options.events || [],
                    COMMUNITY: options.communities || [],
                    SERVICE_PROVIDER: options.serviceProviders || []
                };
            },
            error: () => {
                this.listableOwnerOptionsByEntityType = {};
            }
        });
    }

    private loadPage(aliasName: string): void {
        this.isLoading.set(true);
        this.profileLinkPageService.getEditable(aliasName).subscribe({
            next: (page) => {
                this.page.set({ ...page, items: this.reindex((page.items || []).map(item => this.normalizeItem(item))) });
                this.savedPublishedState.set(!!page.isPublished);
                this.useEntityProfileHeader.set(!((page.title || '').trim() || (page.subtitle || '').trim()));
                this.isLoading.set(false);
            },
            error: () => {
                this.page.set({
                    aliasName,
                    title: null,
                    subtitle: null,
                    isPublished: false,
                    items: []
                });
                this.savedPublishedState.set(false);
                this.useEntityProfileHeader.set(true);
                this.isLoading.set(false);
            }
        });
    }

    private reindex(items: ProfileLinkPageItemDto[]): ProfileLinkPageItemDto[] {
        return items.map((item, index) => ({ ...item, position: index }));
    }

    private normalizeItem(item: ProfileLinkPageItemDto): ProfileLinkPageItemDto {
        const maybeUrl = (item.url || '').trim();
        const hasInternalRef = !!((item.entityAliasOrSlug || '').trim()) || !!item.entityType;
        const type = item.type || (hasInternalRef ? 'INTERNAL_ENTITY' : 'EXTERNAL_LINK');

        if (type === 'INTERNAL_ENTITY') {
            return {
                ...item,
                type,
                url: null,
                entityType: item.entityType || 'PLACE',
                entityAliasOrSlug: item.entityAliasOrSlug || ''
            };
        }

        return {
            ...item,
            type: 'EXTERNAL_LINK',
            url: maybeUrl,
            entityType: null,
            entityAliasOrSlug: null
        };
    }

    private buildEntitySelectionValue(entityType: ProfileLinkEntityType, aliasName: string): string {
        return `${entityType}${UpdateMePageComponent.ENTITY_SELECTION_SEPARATOR}${aliasName}`;
    }

    private getEntityTypeLabelKey(entityType: ProfileLinkEntityType): string {
        return {
            PERSON: 'settings.updateMePage.entityPerson',
            SERVICE_PROVIDER: 'settings.updateMePage.entityServiceProvider',
            EVENT: 'settings.updateMePage.entityEvent',
            PLACE: 'settings.updateMePage.entityPlace',
            COMMUNITY: 'settings.updateMePage.entityCommunity',
            PRODUCT: 'settings.updateMePage.entityProduct',
            SERVICE: 'settings.updateMePage.entityService',
            ANNOUNCEMENT: 'settings.updateMePage.entityAnnouncement',
            ACTIVITY: 'settings.updateMePage.entityActivity',
            POST: 'settings.updateMePage.entityType'
        }[entityType];
    }

    private splitEntitySelectionValue(value: string): [ProfileLinkEntityType | string, string] {
        const separator = UpdateMePageComponent.ENTITY_SELECTION_SEPARATOR;
        const index = value.indexOf(separator);
        if (index < 0) return ['', ''];

        const entityType = value.slice(0, index);
        const aliasName = value.slice(index + separator.length);
        return [entityType, aliasName];
    }

    private isProfileLinkEntityType(value: string): value is ProfileLinkEntityType {
        return this.entityTypeOptions.includes(value as ProfileLinkEntityType);
    }

    private buildAbsoluteSectionUrl(aliasName: string, pathSegment: string): string {
        const normalizedAlias = aliasName.trim().replace(/^\/+|\/+$/g, '');
        const normalizedPath = pathSegment.trim().replace(/^\/+|\/+$/g, '');
        return `${window.location.origin}/${normalizedAlias}/${normalizedPath}`;
    }

    private showMaxItemsMessage(): void {
        this.snackBar.open(this.translate.instant('settings.updateMePage.maxItems'), this.translate.instant('form.ok'), { duration: 3000 });
    }

    private isValidHttpsUrl(value: string | null | undefined): boolean {
        const raw = (value || '').trim();
        if (!raw) return false;

        try {
            const parsed = new URL(raw);
            if (parsed.protocol === 'https:') {
                return true;
            }

            return parsed.protocol === 'http:' && (parsed.hostname === 'localhost' || parsed.hostname === '127.0.0.1');
        } catch {
            return false;
        }
    }
}
