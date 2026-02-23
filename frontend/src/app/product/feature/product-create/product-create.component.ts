import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslateService } from '@ngx-translate/core';
import { TranslateModule } from '@ngx-translate/core';
import { ProductFormComponent } from '../product-form/product-form.component';
import { ProductService } from '../../data-access/product.service';
import { CreateProductDto } from '../../data-access/model/product.model';

@Component({
  selector: 'app-product-create',
  imports: [ProductFormComponent, TranslateModule],
  templateUrl: './product-create.component.html',
  styleUrl: './product-create.component.css'
})
export class ProductCreateComponent {
  private productService = inject(ProductService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  ownerAlias = this.route.snapshot.queryParamMap.get('alias') ?? '';

  onSubmit(dto: CreateProductDto | any): void {
    this.productService.create(dto as CreateProductDto).subscribe({
      next: (product) => {
        this.snackBar.open(this.translate.instant('product.form.save'), 'Ok', { duration: 3000 });
        this.router.navigate(['/p', product.slug]);
      },
      error: () => {
        this.snackBar.open('Erro ao publicar produto. Tente novamente.', 'Ok', { duration: 4000 });
      }
    });
  }

  onCancel(): void {
    this.router.navigate(['/feed']);
  }
}
