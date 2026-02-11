import { AfterViewInit, Component, ElementRef, OnDestroy, OnInit, QueryList, ViewChildren } from '@angular/core';
import { RouterLink } from '@angular/router';
import { WheresLogoComponent } from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { TranslateModule } from "@ngx-translate/core";


interface Feature {
  emoji: string;
  title: string;
  description: string;
  examples: string[];
}

@Component({
  selector: 'app-landing',
  imports: [
    MatButtonModule,
    MatIconModule,
    WheresLogoComponent,
    RouterLink,
    TranslateModule
  ],
  templateUrl: './landing.component.html',
  styleUrl: './landing.component.css'
})
export class LandingComponent implements OnInit, OnDestroy, AfterViewInit {
  @ViewChildren('featureSection') featureSections!: QueryList<ElementRef>;

  features: Feature[] = [
    {
      emoji: '🪩',
      title: 'Eventos',
      description: 'Descubra eventos incríveis próximos a você e conecte-se com pessoas que compartilham seus interesses.',
      examples: ['Festas', 'Shows', 'Encontros', 'Workshops']
    },
    {
      emoji: '🏝️',
      title: 'Lugares',
      description: 'Explore os melhores lugares da sua região e descubra novas experiências.',
      examples: ['Restaurantes', 'Parques', 'Praias', 'Pontos turísticos']
    },
    {
      emoji: '✌️',
      title: 'Pessoas',
      description: 'Faça novas amizades e participe de comunidades com interesses em comum.',
      examples: ['Grupos', 'Comunidades', 'Amizades', 'Networking']
    }
  ];

  dynamicFeature = {
    emojis: ['📦', '👟', '🕶️', '🧢', '🛍️', '🛠️', '💅', '💈', '🪚', '🛋️', '🏃‍♂️', '🏒', '🚴', '⛹️‍♂️', '🏄', '➕'],
    descriptions: ['Produtos', 'Serviços', 'Atividades', 'E mais'],
    current: {
      emoji: '📦',
      description: 'Produtos'
    },
    examples: ['Encontre produtos locais', 'Descubra serviços', 'Participe de atividades', 'E muito mais']
  };

  private observer!: IntersectionObserver;

  constructor() {
  }

  ngOnInit(): void {
    this.startEmojiChange();
  }

  ngAfterViewInit(): void {
    this.setupIntersectionObserver();
  }

  private setupIntersectionObserver(): void {
    const options = {
      root: null,
      rootMargin: '0px',
      threshold: 0.5
    };

    this.observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          entry.target.classList.add('visible');
        } else {
          entry.target.classList.remove('visible');
        }
      });
    }, options);

    this.featureSections.forEach(section => {
      this.observer.observe(section.nativeElement);
    });
  }

  startEmojiChange(): void {
    setInterval(() => {
      const emojiIndex = (this.dynamicFeature.emojis.indexOf(this.dynamicFeature.current.emoji) + 1) % this.dynamicFeature.emojis.length;
      const descriptionIndex = Math.floor(emojiIndex / 5) % this.dynamicFeature.descriptions.length;

      this.dynamicFeature.current = {
        emoji: this.dynamicFeature.emojis[emojiIndex],
        description: this.dynamicFeature.descriptions[descriptionIndex]
      };
    }, 1700);
  }

  scrollToSection(index: number): void {
    const section = this.featureSections.toArray()[index];
    if (section) {
      section.nativeElement.scrollIntoView({ behavior: 'smooth' });
    }
  }

  ngOnDestroy(): void {
    if (this.observer) {
      this.observer.disconnect();
    }
  }
}
