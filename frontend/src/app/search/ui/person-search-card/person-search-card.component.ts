import { Component, computed, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { PersonSearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';
import { FollowStateService } from '../../../follow/data-access/follow-state.service';

/**
 * Person-specific search card with follower info.
 * Uses teal/cyan theme for people - social and friendly.
 */
@Component({
  selector: 'app-person-search-card',
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './person-search-card.component.html',
  styleUrl: './person-search-card.component.css'
})
export class PersonSearchCardComponent {
  private sharedAccountService = inject(SharedAccountService);
  private followStateService = inject(FollowStateService);

  @Input() result!: PersonSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  // Teal theme for people - social and friendly
  personColor = '#00BFA5';

  isCurrentUser = computed(() => {
    const currentUser = this.sharedAccountService.currentUser();
    return currentUser?.user?.aliasName === this.result?.aliasName;
  });

  isLoggedIn = this.sharedAccountService.isLoggedIn;

  // Reactive: reads from global cache
  isFollowing = computed(() => {
    // Trigger reactivity by reading the cache signal
    this.followStateService.followStatusCache();
    return this.followStateService.isFollowing('PERSON', this.result?.aliasName);
  });

  get personResult(): PersonSearchResultDto | null {
    return this.isPersonResult(this.result) ? this.result : null;
  }

  private isPersonResult(result: any): result is PersonSearchResultDto {
    // Backend returns 'persons' (index name), frontend uses 'person'
    return result && (result.type === 'person' || result.type === 'persons');
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }

  onConnect(event: Event): void {
    event.stopPropagation();

    if (!this.isLoggedIn() || this.isCurrentUser()) return;

    if (this.isFollowing()) {
      this.followStateService.unfollow('PERSON', this.result.aliasName);
    } else {
      this.followStateService.follow('PERSON', this.result.aliasName);
    }
  }

  formatFollowerCount(count: number | undefined): string {
    if (count === undefined) return '';
    if (count >= 1000000) {
      return `${(count / 1000000).toFixed(1)}M`;
    }
    if (count >= 1000) {
      return `${(count / 1000).toFixed(1)}K`;
    }
    return count.toString();
  }
}
