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

  @Input() name: string = '';
  @Input() photoUrl?: string = '';
  @Input() width: string = '250px';
  @Input() height: string = '250px';
  @Input() borderRadius: string = '10px';

  private fontSize: string = '144px';

  // TODO criar categoria de emojis
  emojiMap: { [key: string]: string } = {
    A: '🐶', B: '🐱', C: '🦊', D: '🐻', E: '🐯', F: '🐸',
    G: '🐵', H: '🐼', I: '🐧', J: '🥚', K: '🐰', L: '🦁',
    M: '🐮', N: '🐷', O: '🐴', P: '🐺', Q: '🐦', R: '🐤',
    S: '🐍', T: '🐢', U: '🦄', V: '🐙', W: '🐳', X: '🐋',
    Y: '🦉', Z: '🐞'
  };

  // TODO criar categoria de cores
  backgroundColor = '#00f074';

  // TODO Usar algoritmo para selecionar o emoji
  getEmoji(name: string | undefined): string {
    if (!name) return '🌟';
    const firstLetter = name.charAt(0).toUpperCase();
    return this.emojiMap[firstLetter as keyof typeof this.emojiMap] || '🌟';
  }

  // TODO usar algoritmo para selecionar a cor
  getBackgroundColor(): string {
    if (this.borderRadius == '50%') {
      return 'white';
    } else {
      return this.backgroundColor;
    }
  }

  getFontSize(): string {
    if (this.borderRadius == '50%') {
      return '18px';
    } else {
      return this.fontSize;
    }
  }

}
