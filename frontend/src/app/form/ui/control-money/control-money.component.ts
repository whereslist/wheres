import { Component, Input } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatButtonModule } from '@angular/material/button';
import { CommonModule } from '@angular/common';
import { FormFieldModel } from '../../data-access/model/form-field.model';

@Component({
    selector: 'app-control-money',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatIconModule, MatMenuModule, MatButtonModule],
    templateUrl: './control-money.component.html',
    styleUrls: ['./control-money.component.css']
})
export class ControlMoneyComponent {
    @Input() formGroup!: FormGroup;
    @Input() field!: FormFieldModel;

    isFocused = false;

    private static readonly SYMBOL_MAP: Record<string, string> = {
        'BRL': 'R$', 'USD': '$', 'EUR': '\u20AC', 'GBP': '\u00A3',
        'JPY': '\u00A5', 'ARS': '$', 'CLP': '$', 'COP': '$',
        'MXN': '$', 'PEN': 'S/', 'UYU': '$U', 'PYG': '\u20B2',
        'BOB': 'Bs', 'CAD': 'C$', 'AUD': 'A$', 'CHF': 'Fr',
    };

    get priceControlName(): string {
        return this.field.priceControlName || `${this.field.name}Price`;
    }

    get currencyControlName(): string {
        return this.field.currencyControlName || `${this.field.name}Currency`;
    }

    get currencies(): any[] {
        return this.field.currencies || this.field.prefixOptions || [];
    }

    getSelectedCurrencyCode(): string {
        return this.formGroup.get(this.currencyControlName)?.value
            || (this.currencies[0]?.value || '');
    }

    getCurrencySymbol(): string {
        return this.getSymbolFor(this.getSelectedCurrencyCode());
    }

    getSymbolFor(code: string): string {
        if (!code) return '';
        if (ControlMoneyComponent.SYMBOL_MAP[code]) {
            return ControlMoneyComponent.SYMBOL_MAP[code];
        }
        try {
            const parts = new Intl.NumberFormat(undefined, {
                style: 'currency', currency: code, currencyDisplay: 'narrowSymbol'
            }).formatToParts(1);
            const sym = parts.find(p => p.type === 'currency');
            if (sym?.value) return sym.value;
        } catch { /* fallback */ }
        return code;
    }

    selectCurrency(code: string): void {
        const control = this.formGroup.get(this.currencyControlName);
        if (!control) return;
        control.setValue(code);
        control.markAsDirty();
        control.markAsTouched();
    }

    hasPrice(): boolean {
        const val = this.formGroup.get(this.priceControlName)?.value;
        return val !== null && val !== undefined && String(val).trim() !== '';
    }

    onFocus(): void {
        this.isFocused = true;
        const control = this.formGroup.get(this.priceControlName);
        if (!control) return;
        const val = control.value;
        if (val === null || val === undefined || val === '') return;
        const num = Number(String(val).replace(/,/g, '.'));
        if (Number.isNaN(num)) return;
        control.setValue(Number.isInteger(num) ? String(num) : String(num));
    }

    onBlur(): void {
        this.isFocused = false;
        const control = this.formGroup.get(this.priceControlName);
        if (!control) return;
        const val = control.value;
        if (val === null || val === undefined || val === '') return;
        const num = Number(String(val).replace(/,/g, '.'));
        if (Number.isNaN(num)) return;
        control.setValue(num.toFixed(2));
    }
}
