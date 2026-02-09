import { Component, Input } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatMenuModule } from '@angular/material/menu';
import { MatButtonModule } from '@angular/material/button';
import { MatTooltipModule } from '@angular/material/tooltip';
import { CommonModule } from '@angular/common';
import { FormFieldModel } from '../../data-access/model/form-field.model';

@Component({
    selector: 'app-control-money',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatMenuModule, MatButtonModule, MatTooltipModule],
    templateUrl: './control-money.component.html',
    styleUrls: ['./control-money.component.css']
})
export class ControlMoneyComponent {
    @Input() formGroup!: FormGroup;
    @Input() field!: FormFieldModel;

    get priceControlName(): string {
        return this.field.priceControlName || `${this.field.name}Price`;
    }

    get currencyControlName(): string {
        return this.field.currencyControlName || `${this.field.name}Currency`;
    }

    get currencies(): any[] {
        return this.field.currencies || this.field.prefixOptions || [];
    }

    getSelectedCurrencyLabel(): string {
        const val = this.formGroup.get(this.currencyControlName)?.value;
        if (!val) return '';
        const found = this.currencies.find(c => c.value === val);
        return found ? found.label : val;
    }

    getSelectedCurrencyCode(): string {
        const val = this.formGroup.get(this.currencyControlName)?.value;
        if (!val) return '';
        // Prefer the option value (code) or the first token of the label (e.g. 'BRL - Real')
        const found = this.currencies.find(c => c.value === val);
        if (found) return found.value || (typeof found.label === 'string' ? found.label.split(' - ')[0] : String(val));
        return val;
    }

    selectCurrency(code: string): void {
        const control = this.formGroup.get(this.currencyControlName);
        if (!control) return;
        control.setValue(code);
        control.markAsDirty();
        control.markAsTouched();
    }

    hasPrice(): boolean {
        const control = this.formGroup.get(this.priceControlName);
        if (!control) return false;
        const val = control.value;
        return val !== null && val !== undefined && String(val).trim() !== '';
    }

    onPriceBlur(): void {
        const control = this.formGroup.get(this.priceControlName);
        if (!control) return;
        const val = control.value;
        if (val === null || val === undefined || val === '') return;
        const num = Number(String(val).replace(/,/g, '.'));
        if (Number.isNaN(num)) return;
        // format to two decimals
        control.setValue(num.toFixed(2));
    }

    onPriceFocus(): void {
        const control = this.formGroup.get(this.priceControlName);
        if (!control) return;
        const val = control.value;
        if (val === null || val === undefined || val === '') return;
        // when focusing, remove trailing zeros to ease editing
        const num = Number(String(val).replace(/,/g, '.'));
        if (Number.isNaN(num)) return;
        // if integer like 12.00 -> show 12
        if (Number.isInteger(num)) {
            control.setValue(String(num));
        } else {
            // show minimal decimal representation
            control.setValue(String(num));
        }
    }

    getCurrencySymbol(): string {
        const code = this.formGroup.get(this.currencyControlName)?.value || (this.currencies[0]?.value || '');
        if (!code) return '';
        try {
            const parts = new Intl.NumberFormat(undefined, { style: 'currency', currency: String(code), currencyDisplay: 'symbol' }).formatToParts(1);
            const currencyPart = parts.find(p => p.type === 'currency');
            if (currencyPart && currencyPart.value) return currencyPart.value;
        } catch (e) {
            // fallback
        }
        // fallback mapping for common currencies
        const map: { [k: string]: string } = { 'BRL': 'R$', 'USD': '$', 'EUR': '€', 'GBP': '£' };
        return map[String(code)] || String(code);
    }
}
