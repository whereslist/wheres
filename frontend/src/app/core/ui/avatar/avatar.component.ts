import {Component, Input} from '@angular/core';
import {NgOptimizedImage, NgStyle} from "@angular/common";

@Component({
  selector: 'avatar',
  standalone: true,
  imports: [
    NgOptimizedImage,
    NgStyle
  ],
  templateUrl: './avatar.component.html',
  styleUrl: './avatar.component.css'
})
export class AvatarComponent {

  @Input() photoUrl?: string;

  user = {
    name: 'John Doe',
    photoUrl: null
  };

  emojiMap: { [key: string]: string } = {
    A: '🐶', B: '🐱', C: '🦊', D: '🐻', E: '🐯', F: '🐸',
    G: '🐵', H: '🐼', I: '🐧', J: '🥚', K: '🐰', L: '🦁',
    M: '🐮', N: '🐷', O: '🐴', P: '🐺', Q: '🐦', R: '🐤',
    S: '🐍', T: '🐢', U: '🦄', V: '🐙', W: '🐳', X: '🐋',
    Y: '🦉', Z: '🐞'
  };

  getEmoji(name: string | undefined): string {
    if (!name) return '🌟';
    const firstLetter = name.charAt(0).toUpperCase();
    return this.emojiMap[firstLetter as keyof typeof this.emojiMap] || '🌟';
  }

  backgroundColor = '#00f074';
}
