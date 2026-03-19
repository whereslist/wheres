import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { PageModel } from '../../shared/data-access/page.model';
import {
    PostResponse,
    PostSummary,
    CreatePostDto,
    UpdatePostDto,
    CommentResponse,
    CreateCommentDto
} from './model/post.model';

@Injectable({ providedIn: 'root' })
export class PostService {

    private readonly url = environment.BASE_URL;
    private readonly http = inject(HttpClient);

    getBySlug(slug: string): Observable<PostResponse> {
        return this.http.get<PostResponse>(`${this.url}/public/posts/${slug}`);
    }

    getByOwner(ownerAlias: string, page: number, size: number): Observable<PageModel<PostSummary>> {
        return this.http.get<PageModel<PostSummary>>(
            `${this.url}/public/posts?ownerAlias=${ownerAlias}&page=${page}&size=${size}`
        );
    }

    getMyPosts(page: number, size: number): Observable<PageModel<PostSummary>> {
        return this.http.get<PageModel<PostSummary>>(
            `${this.url}/auth/posts/mine?page=${page}&size=${size}`
        );
    }

    create(dto: CreatePostDto): Observable<PostResponse> {
        return this.http.post<PostResponse>(`${this.url}/auth/posts`, dto);
    }

    update(slug: string, dto: UpdatePostDto): Observable<PostResponse> {
        return this.http.put<PostResponse>(`${this.url}/auth/posts/${slug}`, dto);
    }

    delete(slug: string): Observable<void> {
        return this.http.delete<void>(`${this.url}/auth/posts/${slug}`);
    }

    uploadPhoto(slug: string, file: File): Observable<PostResponse> {
        const formData = new FormData();
        formData.append('file', file);
        return this.http.post<PostResponse>(`${this.url}/auth/posts/${slug}/photos`, formData);
    }

    incrementView(slug: string): Observable<void> {
        return this.http.post<void>(`${this.url}/public/posts/${slug}/view`, null);
    }

    // Comments
    getComments(slug: string, page: number, size: number): Observable<PageModel<CommentResponse>> {
        return this.http.get<PageModel<CommentResponse>>(
            `${this.url}/public/posts/${slug}/comments?page=${page}&size=${size}`
        );
    }

    addComment(slug: string, dto: CreateCommentDto): Observable<CommentResponse> {
        return this.http.post<CommentResponse>(`${this.url}/auth/posts/${slug}/comments`, dto);
    }

    deleteComment(slug: string, commentId: string): Observable<void> {
        return this.http.delete<void>(`${this.url}/auth/posts/${slug}/comments/${commentId}`);
    }

    // Reactions
    toggleLike(slug: string): Observable<boolean> {
        return this.http.post<boolean>(`${this.url}/auth/posts/${slug}/react`, null);
    }
}
