import { inject, Injectable, signal } from '@angular/core';
import { FollowService } from './follow.service';
import { SharedAccountService } from '../../account/data-access/shared-account.service';

/**
 * Global state manager for follow status.
 * Caches follow status to avoid redundant API calls.
 * Use this instead of calling FollowService directly from cards.
 */
@Injectable({ providedIn: 'root' })
export class FollowStateService {
    private followService = inject(FollowService);
    private sharedAccountService = inject(SharedAccountService);

    // Cache: Map<targetType:aliasName, isFollowing>
    private _followStatusCache = signal<Map<string, boolean>>(new Map());
    private _pendingRequests = new Set<string>();

    /**
     * Get follow status for a single alias (from cache or fetch)
     */
    isFollowing(targetType: string, aliasName: string): boolean {
        const key = `${targetType}:${aliasName}`;
        return this._followStatusCache().get(key) ?? false;
    }

    /**
     * Load follow status for multiple aliases in batch (single API call)
     */
    loadBatchFollowStatus(targetType: string, aliases: string[]): void {
        if (!this.sharedAccountService.isLoggedIn()) return;
        if (aliases.length === 0) return;

        // Filter out already cached or pending
        const toFetch = aliases.filter(alias => {
            const key = `${targetType}:${alias}`;
            return !this._followStatusCache().has(key) && !this._pendingRequests.has(key);
        });

        if (toFetch.length === 0) return;

        // Mark as pending
        toFetch.forEach(alias => this._pendingRequests.add(`${targetType}:${alias}`));

        this.followService.checkBatchFollowStatus(targetType, toFetch).subscribe({
            next: (statusMap) => {
                this._followStatusCache.update(cache => {
                    const newCache = new Map(cache);
                    Object.entries(statusMap).forEach(([alias, isFollowing]) => {
                        newCache.set(`${targetType}:${alias}`, isFollowing);
                        this._pendingRequests.delete(`${targetType}:${alias}`);
                    });
                    return newCache;
                });
            },
            error: () => {
                toFetch.forEach(alias => this._pendingRequests.delete(`${targetType}:${alias}`));
            }
        });
    }

    /**
     * Update cache after follow action
     */
    setFollowing(targetType: string, aliasName: string, isFollowing: boolean): void {
        const key = `${targetType}:${aliasName}`;
        this._followStatusCache.update(cache => {
            const newCache = new Map(cache);
            newCache.set(key, isFollowing);
            return newCache;
        });
    }

    /**
     * Follow and update cache
     */
    follow(targetType: string, aliasName: string): void {
        this.followService.follow(targetType, aliasName).subscribe({
            next: () => this.setFollowing(targetType, aliasName, true)
        });
    }

    /**
     * Unfollow and update cache
     */
    unfollow(targetType: string, aliasName: string): void {
        this.followService.unfollow(targetType, aliasName).subscribe({
            next: () => this.setFollowing(targetType, aliasName, false)
        });
    }

    /**
     * Get the signal for reactive updates
     */
    get followStatusCache() {
        return this._followStatusCache.asReadonly();
    }
}
