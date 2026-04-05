import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ProfileLinkPageService } from '../../../profile-link-page/data-access/profile-link-page.service';
import { ProfileLinkPageDto, ProfileLinkPageItemDto } from '../../../profile-link-page/data-access/model/profile-link-page.model';
import { WheresLogoComponent } from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import { AliasService } from '../../../alias/data-access/alias.service';
import { PersonService } from '../../../person/data-access/person.service';
import { PlaceService } from '../../../place/data-access/place.service';
import { EventService } from '../../../event/data-access/event.service';
import { ServiceProviderApiService } from '../../../service-provider/data-access/service-provider-api.service';
import { CommunityApiService } from '../../../community/data-access/community-api.service';
import { Title } from '@angular/platform-browser';
import { TranslateModule } from '@ngx-translate/core';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';

@Component({
    selector: 'app-profile-me-page',
    imports: [RouterLink, WheresLogoComponent, TranslateModule],
    templateUrl: './profile-me-page.component.html',
    styleUrl: './profile-me-page.component.css'
})
export class ProfileMePageComponent implements OnInit {

    private route = inject(ActivatedRoute);
    private profileLinkPageService = inject(ProfileLinkPageService);
    private destroyRef = inject(DestroyRef);
    private aliasService = inject(AliasService);
    private titleService = inject(Title);
    private sharedAccountService = inject(SharedAccountService);
    private personService = inject(PersonService);
    private placeService = inject(PlaceService);
    private eventService = inject(EventService);
    private serviceProviderService = inject(ServiceProviderApiService);
    private communityService = inject(CommunityApiService);

    aliasName = signal<string>('');
    isLoading = signal<boolean>(true);
    hasError = signal<boolean>(false);
    page = signal<ProfileLinkPageDto | null>(null);
    visibleItems = signal<ProfileLinkPageItemDto[]>([]);
    ownerPhotoUrl = signal<string | null>(null);
    ownerDisplayName = signal<string | null>(null);
    ownerDescription = signal<string | null>(null);
    isLoggedIn = this.sharedAccountService.isLoggedIn;

    ngOnInit(): void {
        this.route.paramMap.pipe(
            takeUntilDestroyed(this.destroyRef)
        ).subscribe(paramMap => {
            const aliasName = paramMap.get('aliasName');
            if (!aliasName) {
                this.hasError.set(true);
                this.isLoading.set(false);
                return;
            }

            this.aliasName.set(aliasName);
            this.titleService.setTitle(`${aliasName} ~ Wheres`);
            this.isLoading.set(true);
            this.hasError.set(false);
            this.page.set(null);
            this.visibleItems.set([]);
            this.ownerPhotoUrl.set(null);
            this.ownerDisplayName.set(null);
            this.ownerDescription.set(null);

            this.loadOwnerPhoto(aliasName);

            this.profileLinkPageService.getPublic(aliasName).subscribe({
                next: (page) => {
                    this.page.set(page);
                    this.visibleItems.set(this.sortItems(page.items || []));
                    this.isLoading.set(false);
                },
                error: () => {
                    this.page.set(null);
                    this.visibleItems.set([]);
                    this.hasError.set(true);
                    this.isLoading.set(false);
                }
            });
        });
    }

    resolveItemPath(item: ProfileLinkPageItemDto): string | null {
        return item.destinationPath || item.url || null;
    }

    resolveInternalPath(item: ProfileLinkPageItemDto): string | null {
        const resolvedPath = this.resolveItemPath(item);
        if (!resolvedPath) return null;

        if (resolvedPath.startsWith('/')) {
            return resolvedPath;
        }

        try {
            const url = new URL(resolvedPath);
            if (url.origin === window.location.origin) {
                const path = `${url.pathname}${url.search}${url.hash}`;
                return path || '/';
            }
        } catch {
            return null;
        }

        return null;
    }

    isExternalItem(item: ProfileLinkPageItemDto): boolean {
        const path = this.resolveItemPath(item);
        if (!path) return false;

        if (this.resolveInternalPath(item)) {
            return false;
        }

        return /^https?:\/\//i.test(path);
    }

    hasItems(): boolean {
        return this.visibleItems().length > 0;
    }

    displayTitle(data: ProfileLinkPageDto): string {
        const customTitle = (data.title || '').trim();
        if (customTitle) return customTitle;

        const ownerName = (this.ownerDisplayName() || '').trim();
        if (ownerName) return ownerName;

        return `&${this.aliasName()}`;
    }

    displaySubtitle(data: ProfileLinkPageDto): string | null {
        const customSubtitle = (data.subtitle || '').trim();
        if (customSubtitle) return customSubtitle;

        const ownerDescription = (this.ownerDescription() || '').trim();
        return ownerDescription || null;
    }

    private loadOwnerPhoto(aliasName: string): void {
        this.aliasService.findAliasByName(aliasName).subscribe({
            next: (alias) => {
                const normalizedType = this.normalizeAliasType(String((alias as any)?.aliasType || ''));

                if (normalizedType === 'PERSON') {
                    this.personService.findByAliasName(aliasName).subscribe({
                        next: (person) => {
                            this.ownerPhotoUrl.set(person?.profile?.photoUrl || null);
                            this.ownerDisplayName.set(person?.profile?.name || null);
                            this.ownerDescription.set(person?.profile?.description || null);
                        },
                        error: () => {
                            this.ownerPhotoUrl.set(null);
                            this.ownerDisplayName.set(null);
                            this.ownerDescription.set(null);
                        }
                    });
                    return;
                }

                if (normalizedType === 'PLACE') {
                    this.placeService.findByAliasName(aliasName).subscribe({
                        next: (place) => {
                            this.ownerPhotoUrl.set(place?.profile?.photoUrl || place?.photoUrl || null);
                            this.ownerDisplayName.set(place?.profile?.name || place?.name || null);
                            this.ownerDescription.set(place?.profile?.description || place?.description || null);
                        },
                        error: () => {
                            this.ownerPhotoUrl.set(null);
                            this.ownerDisplayName.set(null);
                            this.ownerDescription.set(null);
                        }
                    });
                    return;
                }

                if (normalizedType === 'EVENT') {
                    this.eventService.findByAliasName(aliasName).subscribe({
                        next: (event) => {
                            this.ownerPhotoUrl.set(event?.profile?.photoUrl || null);
                            this.ownerDisplayName.set(event?.profile?.name || null);
                            this.ownerDescription.set(event?.profile?.description || null);
                        },
                        error: () => {
                            this.ownerPhotoUrl.set(null);
                            this.ownerDisplayName.set(null);
                            this.ownerDescription.set(null);
                        }
                    });
                    return;
                }

                if (normalizedType === 'SERVICE_PROVIDER') {
                    this.serviceProviderService.getByAliasName(aliasName).subscribe({
                        next: (serviceProvider) => {
                            this.ownerPhotoUrl.set(serviceProvider?.photoUrl || null);
                            this.ownerDisplayName.set(serviceProvider?.name || null);
                            this.ownerDescription.set(serviceProvider?.description || null);
                        },
                        error: () => {
                            this.ownerPhotoUrl.set(null);
                            this.ownerDisplayName.set(null);
                            this.ownerDescription.set(null);
                        }
                    });
                    return;
                }

                if (normalizedType === 'COMMUNITY') {
                    this.communityService.getByAliasName(aliasName).subscribe({
                        next: (community) => {
                            this.ownerPhotoUrl.set(community?.profile?.photoUrl || null);
                            this.ownerDisplayName.set(community?.profile?.name || null);
                            this.ownerDescription.set(community?.profile?.description || null);
                        },
                        error: () => {
                            this.ownerPhotoUrl.set(null);
                            this.ownerDisplayName.set(null);
                            this.ownerDescription.set(null);
                        }
                    });
                    return;
                }

                this.ownerPhotoUrl.set(null);
                this.ownerDisplayName.set(null);
                this.ownerDescription.set(null);
            },
            error: () => {
                this.ownerPhotoUrl.set(null);
                this.ownerDisplayName.set(null);
                this.ownerDescription.set(null);
            }
        });
    }

    private normalizeAliasType(rawType: string): 'PERSON' | 'PLACE' | 'EVENT' | 'SERVICE_PROVIDER' | 'COMMUNITY' | null {
        const value = rawType.trim().toUpperCase();

        if (value === 'PE' || value === 'PERSON') return 'PERSON';
        if (value === 'PL' || value === 'PLACE') return 'PLACE';
        if (value === 'EV' || value === 'EVENT') return 'EVENT';
        if (value === 'SP' || value === 'SERVICE_PROVIDER') return 'SERVICE_PROVIDER';
        if (value === 'CM' || value === 'COMMUNITY') return 'COMMUNITY';

        return null;
    }

    private sortItems(items: ProfileLinkPageItemDto[]): ProfileLinkPageItemDto[] {
        return [...items].sort((a, b) => {
            const left = a.position ?? Number.MAX_SAFE_INTEGER;
            const right = b.position ?? Number.MAX_SAFE_INTEGER;
            return left - right;
        });
    }
}
