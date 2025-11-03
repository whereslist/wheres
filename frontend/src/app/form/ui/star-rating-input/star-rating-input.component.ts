import { Component, Input, forwardRef } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-star-rating-input',
  imports: [CommonModule, MatIconModule],
  templateUrl: './star-rating-input.component.html',
  styleUrls: ['./star-rating-input.component.css'],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => StarRatingInputComponent),
      multi: true
    }
  ]
})
export class StarRatingInputComponent implements ControlValueAccessor {

  // O seu backend espera de 1 a 10
  @Input() maxRating: number = 10;

  rating: number = 0;
  hoveredRating: number = 0;

  // Array com os números de 1 a maxRating
  get ratingArray(): number[] {
    return Array(this.maxRating).fill(0).map((_, i) => i + 1);
  }

  // --- Implementação do ControlValueAccessor ---

  // Funções para notificar o Angular Forms sobre mudanças
  onChange: (value: number) => void = () => {};
  onTouched: () => void = () => {};

  /**
   * Chamado pelo Angular Forms para definir o valor inicial
   */
  writeValue(value: number): void {
    this.rating = value || 0;
  }

  /**
   * Registra a função de callback para quando o valor muda
   */
  registerOnChange(fn: (value: number) => void): void {
    this.onChange = fn;
  }

  /**
   * Registra a função de callback para quando o controle é "tocado"
   */
  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  // --- Métodos do Componente ---

  /**
   * Define a nota quando o usuário clica
   */
  onRate(rating: number): void {
    this.rating = rating;
    this.onChange(this.rating); // Notifica o form da mudança
    this.onTouched(); // Notifica o form que foi tocado
  }

  /**
   * Atualiza a UI para o efeito de "hover"
   */
  onHover(rating: number): void {
    this.hoveredRating = rating;
  }

  /**
   * Reseta o "hover" quando o mouse sai
   */
  onHoverOut(): void {
    this.hoveredRating = 0;
  }

  /**
   * Retorna o ícone correto (cheio ou vazio)
   */
  getIcon(index: number): string {
    const currentRating = this.hoveredRating > 0 ? this.hoveredRating : this.rating;
    return index <= currentRating ? 'star' : 'star_outline';
  }
}
