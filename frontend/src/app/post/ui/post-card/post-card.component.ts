import { Component, inject, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { PostSummary } from '../../data-access/model/post.model';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';

@Component({
  selector: 'app-post-card',
  imports: [CommonModule, RouterModule, MatIconModule, TranslateModule, AvatarComponent],
  templateUrl: './post-card.component.html',
  styleUrl: './post-card.component.css'
})
export class PostCardComponent {
  @Input() post!: PostSummary;
  @Input() showAuthor = true;

  private router = inject(Router);
  private translate = inject(TranslateService);

  get timeAgo(): string {
    if (!this.post?.createdAt) return '';
    const diff = Date.now() - new Date(this.post.createdAt).getTime();
    const mins = Math.floor(diff / 60_000);
    const hours = Math.floor(diff / 3_600_000);
    const days = Math.floor(diff / 86_400_000);
    if (mins < 1) return this.translate.instant('feed.time.now');
    if (mins < 60) return this.translate.instant('feed.time.minutes', { count: mins });
    if (hours < 24) return this.translate.instant('feed.time.hours', { count: hours });
    return this.translate.instant('feed.time.days', { count: days });
  }

  navigateToPost(): void {
    this.router.navigate(['/post', this.post.slug]);
  }

  navigateToAlias(event: Event): void {
    event.stopPropagation();
    this.router.navigate(['/', this.post.ownerAliasName]);
  }
}
