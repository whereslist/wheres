import { AfterViewInit, Component, ElementRef, OnDestroy, OnInit, QueryList, ViewChildren } from '@angular/core';

import { RouterLink } from '@angular/router';
import { WheresLogoComponent } from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { TranslateModule } from "@ngx-translate/core";


interface Feature {
  emoji: string;
  titleKey: string;
  descriptionKey: string;
  examplesKey: string;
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
      titleKey: 'landing.features.events.title',
      descriptionKey: 'landing.features.events.description',
      examplesKey: 'landing.features.events.examples'
    },
    {
      emoji: '🏝️',
      titleKey: 'landing.features.places.title',
      descriptionKey: 'landing.features.places.description',
      examplesKey: 'landing.features.places.examples'
    },
    {
      emoji: '✌️',
      titleKey: 'landing.features.people.title',
      descriptionKey: 'landing.features.people.description',
      examplesKey: 'landing.features.people.examples'
    }
  ];

  dynamicFeature = {
    emojis: ['📦', '👟', '🕶️', '🧢', '🛍️', '🛠️', '💅', '💈', '🪚', '🛋️', '🏃‍♂️', '🏒', '🚴', '⛹️‍♂️', '🏄', '➕'],
    descriptionKeys: [
      'landing.dynamicFeature.products',
      'landing.dynamicFeature.services',
      'landing.dynamicFeature.activities',
      'landing.dynamicFeature.andMore'
    ],
    current: {
      emoji: '📦',
      descriptionKey: 'landing.dynamicFeature.products'
    },
    exampleKeys: [
      'landing.dynamicFeature.example1',
      'landing.dynamicFeature.example2',
      'landing.dynamicFeature.example3',
      'landing.dynamicFeature.example4'
    ]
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
      const descriptionIndex = Math.floor(emojiIndex / 5) % this.dynamicFeature.descriptionKeys.length;

      this.dynamicFeature.current = {
        emoji: this.dynamicFeature.emojis[emojiIndex],
        descriptionKey: this.dynamicFeature.descriptionKeys[descriptionIndex]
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
