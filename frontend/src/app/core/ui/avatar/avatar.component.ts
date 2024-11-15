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

  getFontSize(): string {
    if(this.borderRadius == '50%'){
      return '30px';
    } else {
      return this.fontSize;
    }
  }

  backgroundColor = '#00f074';
}
