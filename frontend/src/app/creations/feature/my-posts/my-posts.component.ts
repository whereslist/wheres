import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { PostService } from '../../../post/data-access/post.service';
import { PostSummary } from '../../../post/data-access/model/post.model';

@Component({
    selector: 'app-my-posts',
    imports: [
        CommonModule,
        RouterLink,
        MatButtonModule,
        MatIconModule,
        MatProgressSpinnerModule,
        TranslateModule
    ],
    templateUrl: './my-posts.component.html',
    styleUrl: './my-posts.component.css'
})
export class MyPostsComponent implements OnInit {

    posts: PostSummary[] = [];
    isLoading = true;

    private navigationService = inject(NavigationService);
    private postService = inject(PostService);

    ngOnInit(): void {
        this.postService.getMyPosts(0, 100).subscribe({
            next: page => {
                this.posts = page.content;
                this.isLoading = false;
            },
            error: () => { this.isLoading = false; }
        });
    }

    onCardClick(post: PostSummary): void {
        this.navigationService.navigate('/post', post.slug);
    }

    goBack(): void {
        this.navigationService.back();
    }
}
