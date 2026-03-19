import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';
import { PostService } from '../../data-access/post.service';
import { PostResponse, CommentResponse } from '../../data-access/model/post.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { PhotoGalleryComponent } from '../../../shared/ui/photo-gallery/photo-gallery.component';

@Component({
    selector: 'app-post-detail',
    imports: [
        CommonModule,
        RouterModule,
        FormsModule,
        MatIconModule,
        MatButtonModule,
        MatProgressSpinnerModule,
        TranslateModule,
        ButtonComponent,
        AvatarComponent,
        PhotoGalleryComponent
    ],
    templateUrl: './post-detail.component.html',
    styleUrl: './post-detail.component.css'
})
export class PostDetailComponent implements OnInit {
    private postService = inject(PostService);
    private route = inject(ActivatedRoute);
    private router = inject(Router);
    private navigationService = inject(NavigationService);
    private translate = inject(TranslateService);
    private sharedAccountService = inject(SharedAccountService);

    isLoggedIn = this.sharedAccountService.isLoggedIn;

    post = signal<PostResponse | null>(null);
    comments = signal<CommentResponse[]>([]);
    isLoading = signal(true);
    isLoadingComments = signal(false);
    activePhotoIndex = signal(0);

    commentText = signal('');
    isSendingComment = signal(false);
    liked = signal(false);
    likeCount = signal(0);

    commentsPage = 0;
    hasMoreComments = true;

    ngOnInit(): void {
        const slug = this.route.snapshot.paramMap.get('slug') ?? '';
        this.postService.getBySlug(slug).subscribe({
            next: (p) => {
                this.post.set(p);
                this.liked.set(p.likedByMe);
                this.likeCount.set(p.reactionCount);
                this.isLoading.set(false);
                this.loadComments(slug);
            },
            error: () => {
                this.isLoading.set(false);
            }
        });
        this.postService.incrementView(slug).subscribe();
    }

    get timeAgo(): string {
        const created = this.post()?.createdAt;
        if (!created) return '';
        const diff = Date.now() - new Date(created).getTime();
        const mins = Math.floor(diff / 60_000);
        const hours = Math.floor(diff / 3_600_000);
        const days = Math.floor(diff / 86_400_000);
        if (mins < 1) return this.translate.instant('feed.time.now');
        if (mins < 60) return this.translate.instant('feed.time.minutes', { count: mins });
        if (hours < 24) return this.translate.instant('feed.time.hours', { count: hours });
        return this.translate.instant('feed.time.days', { count: days });
    }

    goBack(): void {
        this.navigationService.back();
    }

    navigateToAlias(aliasName: string): void {
        this.router.navigate(['/', aliasName]);
    }

    toggleLike(): void {
        const slug = this.post()?.slug;
        if (!slug) return;
        const wasLiked = this.liked();
        this.liked.set(!wasLiked);
        this.likeCount.update(c => wasLiked ? c - 1 : c + 1);
        this.postService.toggleLike(slug).subscribe({
            error: () => {
                this.liked.set(wasLiked);
                this.likeCount.update(c => wasLiked ? c + 1 : c - 1);
            }
        });
    }

    onCommentInput(event: Event): void {
        this.commentText.set((event.target as HTMLInputElement).value);
    }

    submitComment(): void {
        const slug = this.post()?.slug;
        const text = this.commentText().trim();
        if (!slug || !text) return;
        this.isSendingComment.set(true);
        this.postService.addComment(slug, { content: text }).subscribe({
            next: (comment) => {
                this.comments.update(list => [comment, ...list]);
                this.commentText.set('');
                this.isSendingComment.set(false);
            },
            error: () => {
                this.isSendingComment.set(false);
            }
        });
    }

    loadMoreComments(): void {
        const slug = this.post()?.slug;
        if (!slug || !this.hasMoreComments || this.isLoadingComments()) return;
        this.commentsPage++;
        this.loadComments(slug);
    }

    commentTimeAgo(createdAt: string): string {
        const diff = Date.now() - new Date(createdAt).getTime();
        const mins = Math.floor(diff / 60_000);
        const hours = Math.floor(diff / 3_600_000);
        const days = Math.floor(diff / 86_400_000);
        if (mins < 1) return this.translate.instant('feed.time.now');
        if (mins < 60) return this.translate.instant('feed.time.minutes', { count: mins });
        if (hours < 24) return this.translate.instant('feed.time.hours', { count: hours });
        return this.translate.instant('feed.time.days', { count: days });
    }

    private loadComments(slug: string): void {
        this.isLoadingComments.set(true);
        this.postService.getComments(slug, this.commentsPage, 20).subscribe({
            next: (page) => {
                this.comments.update(list => [...list, ...page.content]);
                this.hasMoreComments = !page.last;
                this.isLoadingComments.set(false);
            },
            error: () => {
                this.isLoadingComments.set(false);
            }
        });
    }
}
