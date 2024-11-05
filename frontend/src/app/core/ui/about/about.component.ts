import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import {MatButtonModule} from "@angular/material/button";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'about',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    WheresLogoComponent,
    RouterLink],
  templateUrl: './about.component.html',
  styleUrl: './about.component.css'
})
export class AboutComponent implements OnInit {

  emojis: string[] = ['📦', '👟', '🕶️', '🧢', '🛍️', '🛠️',  '💅', '💈', '🪚', '🛋️', '🏃‍♂️', '🏒', '🚴', '⛹️‍♂️', '🏄','➕'];
  descriptions: string[] = ['Produtos', 'Serviços', 'Atividades','E mais']
  currentEmoji: string = this.emojis[0];
  currentDescription: string = this.descriptions[0];
  currentEmojiIndex: number = 0;
  currentDescriptionIndex: number = 0;

  ngOnInit(): void {
    this.startEmojiChange();
  }

  startEmojiChange(): void {
    setInterval(() => {
      this.currentEmojiIndex = (this.currentEmojiIndex + 1) % this.emojis.length;
      this.currentDescriptionIndex = Math.floor(this.currentEmojiIndex / 5) % this.descriptions.length;
      this.currentEmoji = this.emojis[this.currentEmojiIndex];
      this.currentDescription = this.descriptions[this.currentDescriptionIndex];
    }, 1700);
  }

}
