import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { ProductApiService } from '../../../api/services/product-api.service';
import type { ResponseProductGetAll } from '../../../api-generated/models/response-product-get-all';

interface CartItem {
    product: ResponseProductGetAll;
    quantity: number;
}

@Component({
    selector: 'app-sales-point',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './sales-point.html',
    styleUrl: './sales-point.css'
})
export class SalesPoint implements OnInit {

    private readonly productApi = inject(ProductApiService);

    readonly products = signal<ResponseProductGetAll[]>([]);
    readonly cart = signal<CartItem[]>([]);

    readonly loading = signal(false);
    readonly searchTerm = signal('');
    readonly selectedCategory = signal('Todas');
    readonly paymentMethod = signal('EFECTIVO');

    readonly notice = signal('');
    readonly noticeType = signal<'success' | 'error' | 'info'>('info');

    readonly categories = computed(() => {
        const names = this.products()
            .map(product => product.categoryName?.trim())
            .filter((name): name is string => !!name);

        return ['Todas', ...new Set(names)];
    });

    readonly filteredProducts = computed(() => {
        const search = this.searchTerm().trim().toLowerCase();
        const category = this.selectedCategory();

        return this.products().filter(product => {
            const matchesCategory =
                category === 'Todas' || product.categoryName === category;

            const searchableText = [
                product.name ?? '',
                product.code ?? '',
                product.barcode ?? '',
                product.description ?? '',
                product.categoryName ?? ''
            ].join(' ').toLowerCase();

            return matchesCategory && searchableText.includes(search);
        });
    });

    readonly cartCount = computed(() =>
        this.cart().reduce((total, item) => total + item.quantity, 0)
    );

    readonly cartTotal = computed(() =>
        this.cart().reduce(
            (total, item) =>
                total + this.getPrice(item.product) * item.quantity,
            0
        )
    );

    ngOnInit(): void {
        this.loadProducts();
    }

    loadProducts(): void {
        this.loading.set(true);
        this.notice.set('');

        this.productApi.getAll()
            .pipe(finalize(() => this.loading.set(false)))
            .subscribe({
                next: products => {
                    this.products.set(
                        products.filter(product => product.status === true)
                    );
                },
                error: () => {
                    this.products.set([]);
                    this.showNotice(
                        'No se pudieron cargar los productos. Comprueba que el backend esté disponible.',
                        'error'
                    );
                }
            });
    }

    getPrice(product: ResponseProductGetAll): number {
        return Number(product.salePrice ?? 0);
    }

    getStock(product: ResponseProductGetAll): number {
        return Number(product.stock ?? 0);
    }

    addToCart(product: ResponseProductGetAll): void {
        const stock = this.getStock(product);

        if (stock <= 0) {
            this.showNotice('Este producto no tiene existencias disponibles.', 'error');
            return;
        }

        const idProduct = product.idProduct;

        if (!idProduct) {
            this.showNotice('El producto no tiene un identificador válido.', 'error');
            return;
        }

        const current = this.cart().find(
            item => item.product.idProduct === idProduct
        );

        if (current && current.quantity >= stock) {
            this.showNotice(
                `No hay más existencias disponibles de ${product.name}.`,
                'error'
            );
            return;
        }

        this.cart.update(items => {
            const exists = items.some(
                item => item.product.idProduct === idProduct
            );

            if (exists) {
                return items.map(item =>
                    item.product.idProduct === idProduct
                        ? { ...item, quantity: item.quantity + 1 }
                        : item
                );
            }

            return [...items, { product, quantity: 1 }];
        });

        this.showNotice(`${product.name} agregado al carrito.`, 'success');
    }

    setQuantity(product: ResponseProductGetAll, value: number): void {
        const idProduct = product.idProduct;
        const quantity = Math.floor(Number(value));
        const stock = this.getStock(product);

        if (!idProduct || !Number.isFinite(quantity)) {
            return;
        }

        if (quantity < 1) {
            this.removeFromCart(idProduct);
            return;
        }

        if (quantity > stock) {
            this.showNotice(
                `Solo hay ${stock} unidades disponibles de ${product.name}.`,
                'error'
            );
            return;
        }

        this.cart.update(items =>
            items.map(item =>
                item.product.idProduct === idProduct
                    ? { ...item, quantity }
                    : item
            )
        );
    }

    removeFromCart(idProduct: string | undefined): void {
        if (!idProduct) {
            return;
        }

        this.cart.update(items =>
            items.filter(item => item.product.idProduct !== idProduct)
        );
    }

    clearCart(): void {
        this.cart.set([]);
        this.showNotice('Se vació el carrito.', 'info');
    }

    showNotice(
        message: string,
        type: 'success' | 'error' | 'info'
    ): void {
        this.notice.set(message);
        this.noticeType.set(type);
    }
}