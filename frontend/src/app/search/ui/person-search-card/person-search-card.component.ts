import { Component, computed, EventEmitter, inject, Input, OnChanges, Output, signal, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { PersonSearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';
import { FollowStateService } from '../../../follow/data-access/follow-state.service';
import { TranslateModule } from '@ngx-translate/core';

/**
 * Person-specific search card with follower info.
 * Uses teal/cyan theme for people - social and friendly.
 */
@Component({
  selector: 'app-person-search-card',
  imports: [
    CommonModule,
    TranslateModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './person-search-card.component.html',
  styleUrl: './person-search-card.component.css'
})
export class PersonSearchCardComponent implements OnChanges {
  private sharedAccountService = inject(SharedAccountService);
  private followStateService = inject(FollowStateService);

  @Input() result!: PersonSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  // Azul Wheres para pessoas — social, acolhedor
  personColor = '#4a90e2';

  // Local state for follower count adjustment
  private followerCountAdjustment = signal(0);

  ngOnChanges(changes: SimpleChanges): void {
    // Reset adjustment when result changes
    if (changes['result']) {
      this.followerCountAdjustment.set(0);
    }
  }

  isCurrentUser = computed(() => {
    const currentUser = this.sharedAccountService.currentUser();
    return currentUser?.user?.aliasName === this.result?.aliasName;
  });

  isLoggedIn = this.sharedAccountService.isLoggedIn;

  // Reactive: reads from global cache
  isFollowing = computed(() => {
    // Trigger reactivity by reading the cache signal
    this.followStateService.followStatusCache();
    return this.followStateService.isFollowing('PERSON', this.result?.aliasName!);
  });

  // Computed follower count with local adjustment
  displayFollowerCount = computed(() => {
    // Access directly from result since GeneralResponseDto now has followerCount
    const baseCount = (this.result as any)?.followerCount || 0;
    return Math.max(0, baseCount + this.followerCountAdjustment());
  });

  get followingCount(): number {
    return (this.result as any)?.followingCount || 0;
  }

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
      this.followStateService.unfollow('PERSON', this.result.aliasName!);
      this.followerCountAdjustment.update(v => v - 1);
    } else {
      this.followStateService.follow('PERSON', this.result.aliasName!);
      this.followerCountAdjustment.update(v => v + 1);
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
