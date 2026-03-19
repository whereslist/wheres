import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { PostService } from '../../data-access/post.service';
import { AudienceType, CreatePostDto } from '../../data-access/model/post.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { PersonService } from '../../../person/data-access/person.service';

@Component({
    selector: 'app-post-create',
    imports: [
        CommonModule,
        FormsModule,
        MatIconModule,
        MatButtonModule,
        MatProgressSpinnerModule,
        TranslateModule,
        ButtonComponent,
        AvatarComponent
    ],
    templateUrl: './post-create.component.html',
    styleUrl: './post-create.component.css'
})
export class PostCreateComponent {
    private postService = inject(PostService);
    private navigationService = inject(NavigationService);
    private snackBar = inject(MatSnackBar);
    private translate = inject(TranslateService);
    private personService = inject(PersonService);

    content = signal('');
    audienceType = signal<AudienceType>('NEIGHBORHOOD');
    isSending = signal(false);
    photoFiles = signal<File[]>([]);
    photoPreviews = signal<string[]>([]);

    aliasName = signal('');
    aliasPhotoUrl = signal<string | null>(null);

    readonly maxLength = 2000;

    ngOnInit(): void {
        this.personService.getCurrentPerson().subscribe({
            next: (person) => {
                this.aliasName.set(person.aliasName ?? '');
                this.aliasPhotoUrl.set(person.profile?.photoUrl ?? null);
            }
        });
    }

    get charCount(): number {
        return this.content().length;
    }

    get canSubmit(): boolean {
        return this.content().trim().length > 0 && !this.isSending();
    }

    toggleAudience(): void {
        this.audienceType.set(
            this.audienceType() === 'NEIGHBORHOOD' ? 'FOLLOWERS' : 'NEIGHBORHOOD'
        );
    }

    onContentInput(event: Event): void {
        const value = (event.target as HTMLTextAreaElement).value;
        if (value.length <= this.maxLength) {
            this.content.set(value);
        }
    }

    onPhotoSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        if (!input.files) return;
        const newFiles = Array.from(input.files);
        this.photoFiles.update(files => [...files, ...newFiles]);
        newFiles.forEach(file => {
            const reader = new FileReader();
            reader.onload = () => {
                this.photoPreviews.update(urls => [...urls, reader.result as string]);
            };
            reader.readAsDataURL(file);
        });
        input.value = '';
    }

    removePhoto(index: number): void {
        this.photoFiles.update(files => files.filter((_, i) => i !== index));
        this.photoPreviews.update(urls => urls.filter((_, i) => i !== index));
    }

    submit(): void {
        if (!this.canSubmit) return;
        this.isSending.set(true);

        const mentionedAliasNames = this.extractMentions(this.content());

        const dto: CreatePostDto = {
            content: this.content().trim(),
            audienceType: this.audienceType(),
            mentionedAliasNames: mentionedAliasNames.length ? mentionedAliasNames : undefined
        };

        this.postService.create(dto).subscribe({
            next: (post) => {
                if (this.photoFiles().length > 0) {
                    this.uploadPhotosSequentially(post.slug, 0);
                } else {
                    this.onSuccess();
                }
            },
            error: () => {
                this.isSending.set(false);
                this.snackBar.open(this.translate.instant('post.error.create'), 'Ok');
            }
        });
    }

    goBack(): void {
        this.navigationService.back();
    }

    private uploadPhotosSequentially(slug: string, index: number): void {
        const files = this.photoFiles();
        if (index >= files.length) {
            this.onSuccess();
            return;
        }
        this.postService.uploadPhoto(slug, files[index]).subscribe({
            next: () => this.uploadPhotosSequentially(slug, index + 1),
            error: () => {
                this.onSuccess();
            }
        });
    }

    private onSuccess(): void {
        this.isSending.set(false);
        this.snackBar.open(this.translate.instant('post.success.create'), 'Ok');
        this.navigationService.navigate('/feed');
    }

    private extractMentions(text: string): string[] {
        const regex = /&(\w[\w.-]*)/g;
        const mentions: string[] = [];
        let match;
        while ((match = regex.exec(text)) !== null) {
            mentions.push(match[1]);
        }
        return [...new Set(mentions)];
    }
}
