import { computed, inject, Injectable, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { catchError, EMPTY, tap } from 'rxjs';
import { NavigationService } from "../../shared/data-access/navigation.service";
import { ProfileData } from "./model/profile-data";
import { SharedAccountService } from "../../account/data-access/shared-account.service";
import { ProfileTooth } from "./model/profile-tooth.enum";
import { FollowService } from "../../follow/data-access/follow.service";
import { FavoriteService } from '../../favorite/data-access/favorite.service';
import { TranslateService } from "@ngx-translate/core";
import { EventService } from "../../event/data-access/event.service";
import { CommunityApiService } from '../../community/data-access/community-api.service';

@Injectable()
export class ProfileStateService {

  private sharedAccountService = inject(SharedAccountService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private followService = inject(FollowService);
  private favoriteService = inject(FavoriteService);
  private eventService = inject(EventService);
  private communityApi = inject(CommunityApiService);
  private translate = inject(TranslateService);

  readonly activePanel = signal<ProfileTooth | null>(null);

  private readonly _isLoading = signal<boolean>(false);
  public readonly isLoading = this._isLoading.asReadonly();

  private readonly _isFollowing = signal<boolean>(false);
  public readonly isFollowing = this._isFollowing.asReadonly();
  private readonly _isConfirmed = signal<boolean>(false);
  public readonly isConfirmed = this._isConfirmed.asReadonly();
  private readonly _data = signal<any>(null);
  private readonly _currentUserAliasName = signal<string | null>(null);
  private readonly _currentAliasType = signal<string | null>(null);
  private readonly _currentFetchData = signal<ProfileData | null>(null);
  private readonly _viewedProfileAliasName = signal<string | null>(null);
  private readonly _isOwnerOverride = signal<boolean | null>(null);

  public readonly isLoggedIn = this.sharedAccountService.isLoggedIn;
  public readonly data = this._data.asReadonly();
  public readonly isCurrentUser = computed<boolean>(() => {
    const override = this._isOwnerOverride();
    if (override !== null) return override;
    if (!this.isLoggedIn() || !this._currentUserAliasName() || !this._viewedProfileAliasName()) {
      return false;
    }
    return this._currentUserAliasName() === this._viewedProfileAliasName();
  });

  public readonly followButtonText = computed<string>(() => {
    if (this.isCurrentUser()) return this.translate.instant('profile.followButton.edit');

    const entityType = this._currentAliasType();
    if (entityType === 'COMMUNITY') {
      const membershipStatus = this._data()?.viewerMembershipStatus as string | null | undefined;
      if (membershipStatus === 'ACTIVE') {
        return this.translate.instant('community.membership.leave');
      }
      if (membershipStatus === 'PENDING') {
        return this.translate.instant('community.membership.cancelRequest');
      }
      const visibility = this._data()?.visibility as string | null | undefined;
      return visibility === 'PUBLIC'
        ? this.translate.instant('community.membership.join')
        : this.translate.instant('community.membership.requestToJoin');
    }

    return this.isFollowing() ? this.translate.instant('profile.followButton.following') : this.translate.instant('profile.followButton.follow');
  });

  public readonly confirmButtonText = computed<string>(() => {
    return this._isConfirmed()
      ? this.translate.instant('profile.confirmButton.confirmed')
      : this.translate.instant('profile.confirmButton.confirm');
  });

  constructor() {
    this.sharedAccountService.user$.subscribe(user => {
      if (user) {
        this._currentUserAliasName.set(user.user.aliasName);
      } else {
        this._currentUserAliasName.set(null);
      }
    });
  }

  public setTargetType(type: string): void {
    this._currentAliasType.set(type);
  }

  public setOwnerOverride(isOwner: boolean | null): void {
    this._isOwnerOverride.set(isOwner);
  }

  public loadProfile(aliasName: string, fetchData: ProfileData): void {
    this._isOwnerOverride.set(null);
    this._viewedProfileAliasName.set(aliasName);
    this._currentFetchData.set(fetchData);

    this._internalLoadProfile(aliasName, fetchData);
  }

  public reloadProfile(): void {
    const alias = this._viewedProfileAliasName();
    const fetcher = this._currentFetchData();
    if (alias && fetcher) {
      this._internalLoadProfile(alias, fetcher);
    }
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public followButtonAction(): void {
    if (this.isCurrentUser()) {
      // If the current viewed profile is a service provider, navigate to the creations edit route
      const alias = this._viewedProfileAliasName();
      const type = this._currentAliasType();
      if (type === 'SERVICE_PROVIDER' && alias) {
        this.navigationService.navigate('/my-creations', 'service-providers', alias);
        return;
      }
      if (type === 'COMMUNITY' && alias) {
        this.navigationService.navigate('/my-creations', 'communities', alias);
        return;
      }
      this.navigationService.navigate('/settings/my-profile');
    } else {
      if (this._currentAliasType() === 'COMMUNITY') {
        this.performCommunityMembershipAction();
        return;
      }
      this.performFollowAction();
    }
  }

  public confirmButtonAction(): void {
    const alias = this._viewedProfileAliasName();
    if (!alias || this._currentAliasType() !== 'EVENT') return;

    if (this._isConfirmed()) {
      this.eventService.cancelParticipation(alias).subscribe({
        next: () => this._isConfirmed.set(false),
        error: (err) => console.error('Erro ao cancelar participação', err)
      });
    } else {
      this.eventService.confirmParticipation(alias).subscribe({
        next: () => this._isConfirmed.set(true),
        error: (err) => console.error('Erro ao confirmar participação', err)
      });
    }
  }

  public selectPanel(panel: ProfileTooth) {
    this.activePanel.set(this.activePanel() === panel ? null : panel);
  }

  public shareProfile(): void {
    const data = this.data();
    if (!data) return;

    console.log(`Lógica para COMPARTILHAR o perfil ${data.aliasName}`);
    // Ex: Lógica com navigator.share
  }

  public favoriteProfile(): void {
    if (this.isCurrentUser() || !this.isLoggedIn()) return; // Não pode favoritar a si mesmo

    const data = this.data();
    if (!data) return;

    const type = this._currentAliasType();
    if (!type) return;

    const alias = data.aliasName;
    if (!alias) return;

    if (this._data().isFavorite) {
      this.favoriteService.unfavorite(type, alias).subscribe({
        next: () => this._data.set({ ...this._data(), isFavorite: false }),
        error: (err) => console.error('Erro ao desfavoritar', err)
      });
    } else {
      this.favoriteService.favorite(type, alias).subscribe({
        next: () => this._data.set({ ...this._data(), isFavorite: true }),
        error: (err) => console.error('Erro ao favoritar', err)
      });
    }
  }

  public reportProfile(): void {
    if (this.isCurrentUser() || !this.isLoggedIn()) return; // Não pode denunciar a si mesmo

    const data = this.data();
    if (!data) return;

    console.log(`Lógica para DENUNCIAR o perfil ${data.aliasName}`);
    // Ex: Abrir um modal de denúncia
  }

  // --- Fim dos novos métodos ---

  private _internalLoadProfile(aliasName: string, fetchData: ProfileData): void {
    this._isLoading.set(true);

    fetchData.loadByAliasName(aliasName).pipe(
      tap(data => this.handleData(data)),
      catchError(() => {
        this.handleError();
        return EMPTY;
      })
    ).subscribe();
  }

  private performFollowAction(): void {
    const data = this.data();
    const type = this._currentAliasType(); // Você pode extrair isso do ProfileOperator ou da URL
    const alias = this._viewedProfileAliasName();

    if (!data || !alias || !type) return;

    if (this.isFollowing()) {
      this.followService.unfollow(type, alias).subscribe({
        next: () => this._isFollowing.set(false),
        error: (err) => console.error('Erro ao dar unfollow', err)
      });
    } else {
      this.followService.follow(type, alias).subscribe({
        next: () => this._isFollowing.set(true),
        error: (err) => console.error('Erro ao seguir', err)
      });
    }
  }

  private performCommunityMembershipAction(): void {
    if (!this.isLoggedIn()) return;

    const alias = this._viewedProfileAliasName();
    const data = this.data();
    if (!alias || !data) return;

    const membershipStatus = data.viewerMembershipStatus as string | null | undefined;
    const request$ = membershipStatus === 'ACTIVE' || membershipStatus === 'PENDING'
      ? this.communityApi.leave(alias)
      : this.communityApi.join(alias);

    request$.subscribe({
      next: (community) => this.handleData(community),
      error: (err) => console.error('Erro ao atualizar membership da community', err)
    });
  }

  private handleData(data: any): void {
    this._data.set(data);
    this._isFollowing.set(data.isFollowing);
    this._isConfirmed.set(data.isConfirmed ?? false);
    this.titleService.setTitle(`${data.profile.name} (&${data.aliasName}) ~ Wheres`);
    this._isLoading.set(false);
  }

  private handleError(): void {
    this.navigationService.navigate('/page-not-found');
    this._isLoading.set(false);
  }
}
