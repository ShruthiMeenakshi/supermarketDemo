import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';

interface ApiProduct {
  id: number;
  name: string;
  description: string | null;
  price: number;
  categoryId: number;
  categoryName: string;
  active: boolean;
}

interface ApiCategory {
  id: number;
  name: string;
  description: string | null;
}

interface ApiCart {
  cartToken: string;
  items: ApiCartItem[];
}

interface ApiCartItem {
  productId: number;
  productName: string;
  quantity: number;
  unitPrice: number;
}

export interface Category {
  id: number;
  name: string;
  description: string;
}

export interface Product {
  id: number;
  name: string;
  detail: string;
  price: number;
  categoryId: number;
  categoryName: string;
  emoji: string;
  oldPrice?: number;
  badge?: string;
}

export interface CartItem extends Product {
  quantity: number;
}

const API_URL = '/api';

@Injectable({ providedIn: 'root' })
export class Shop {
  private readonly http = inject(HttpClient);
  private cartOperations: Promise<boolean> = Promise.resolve(true);
  private cartToken: string | null = null;
  private readonly productsById = new Map<number, Product>();

  readonly cart = signal<CartItem[]>([]);
  readonly error = signal('');
  readonly deliveryMethod = signal<'express' | 'scheduled'>('express');
  readonly deliveryAddress = signal('');
  readonly deliveryDay = signal('Today');
  readonly deliveryTime = signal('30–45 min');

  readonly cartCount = computed(() => this.cart().reduce((sum, item) => sum + item.quantity, 0));
  readonly subtotal = computed(() => this.cart().reduce((sum, item) => sum + item.price * item.quantity, 0));
  readonly deliveryFee = computed(() => this.deliveryMethod() === 'express' ? 2.99 : 0);
  readonly total = computed(() => this.subtotal() + this.deliveryFee());

  async getCategories(): Promise<Category[]> {
    this.error.set('');
    try {
      const categories = await firstValueFrom(this.http.get<ApiCategory[]>(`${API_URL}/categories`));
      return categories.map((category) => ({
        id: category.id,
        name: category.name,
        description: category.description ?? '',
      }));
    } catch (error) {
      this.error.set(this.errorMessage(error));
      throw error;
    }
  }

  async getProducts(categoryId?: number): Promise<Product[]> {
    this.error.set('');
    const url = categoryId === undefined
      ? `${API_URL}/products?activeOnly=true`
      : `${API_URL}/products/category/${categoryId}`;
    try {
      const products = await firstValueFrom(this.http.get<ApiProduct[]>(url));
      const mapped = products.map((product) => this.mapProduct(product));
      mapped.forEach((product) => this.productsById.set(product.id, product));
      return mapped;
    } catch (error) {
      this.error.set(this.errorMessage(error));
      throw error;
    }
  }

  add(product: Product): Promise<boolean> {
    return this.enqueueCartOperation(async () => {
      await this.ensureCart();
      this.productsById.set(product.id, product);
      const response = await firstValueFrom(this.http.post<ApiCart>(
        `${API_URL}/carts/${this.cartToken}/items`,
        { productId: product.id, quantity: 1 },
      ));
      this.applyCart(response);
    });
  }

  changeQuantity(id: number, change: number): Promise<boolean> {
    return this.enqueueCartOperation(async () => {
      const item = this.cart().find((cartItem) => cartItem.id === id);
      if (!item || !this.cartToken) return;

      const quantity = item.quantity + change;
      const response = quantity > 0
        ? await firstValueFrom(this.http.put<ApiCart>(
          `${API_URL}/carts/${this.cartToken}/items/${id}`,
          { quantity },
        ))
        : await firstValueFrom(this.http.delete<ApiCart>(
          `${API_URL}/carts/${this.cartToken}/items/${id}`,
        ));
      this.applyCart(response);
    });
  }

  remove(id: number): Promise<boolean> {
    return this.enqueueCartOperation(async () => {
      if (!this.cartToken) return;
      const response = await firstValueFrom(this.http.delete<ApiCart>(
        `${API_URL}/carts/${this.cartToken}/items/${id}`,
      ));
      this.applyCart(response);
    });
  }

  checkout(): Promise<boolean> {
    return this.enqueueCartOperation(async () => {
      if (!this.cartToken || this.cart().length === 0) {
        throw new Error('Add at least one product before checkout.');
      }
      await firstValueFrom(this.http.post(`${API_URL}/carts/${this.cartToken}/checkout`, null));
      this.cartToken = null;
      this.cart.set([]);
    });
  }

  private async ensureCart(): Promise<void> {
    if (this.cartToken) return;
    const response = await firstValueFrom(this.http.post<ApiCart>(`${API_URL}/carts`, null));
    this.cartToken = response.cartToken;
  }

  private applyCart(response: ApiCart): void {
    this.cartToken = response.cartToken;
    this.cart.set(response.items.map((item) => {
      const product = this.productsById.get(item.productId);
      return {
        id: item.productId,
        name: item.productName,
        detail: product?.detail ?? '',
        price: item.unitPrice,
        categoryId: product?.categoryId ?? 0,
        categoryName: product?.categoryName ?? '',
        emoji: product?.emoji ?? '🛒',
        oldPrice: product?.oldPrice,
        badge: product?.badge,
        quantity: item.quantity,
      };
    }));
  }

  private mapProduct(product: ApiProduct): Product {
    return {
      id: product.id,
      name: product.name,
      detail: product.description || product.categoryName,
      price: product.price,
      categoryId: product.categoryId,
      categoryName: product.categoryName,
      emoji: this.emojiFor(product.name, product.categoryName),
      badge: 'FRESH',
    };
  }

  private emojiFor(name: string, category: string): string {
    const value = `${name} ${category}`.toLowerCase();
    if (value.includes('avocado')) return '🥑';
    if (value.includes('egg')) return '🥚';
    if (value.includes('bread') || value.includes('bakery')) return '🍞';
    if (value.includes('strawberr')) return '🍓';
    if (value.includes('banana')) return '🍌';
    if (value.includes('tomato')) return '🍅';
    if (value.includes('yogurt') || value.includes('dairy')) return '🥛';
    if (value.includes('salmon') || value.includes('seafood') || value.includes('fish')) return '🐟';
    if (value.includes('spinach') || value.includes('produce')) return '🥬';
    if (value.includes('meat')) return '🥩';
    if (value.includes('frozen')) return '🧊';
    if (value.includes('pantry')) return '🥫';
    return '🛒';
  }

  private enqueueCartOperation(operation: () => Promise<void>): Promise<boolean> {
    const result = this.cartOperations.then(async () => {
      this.error.set('');
      await operation();
      return true;
    });
    this.cartOperations = result.catch((error: unknown) => {
      this.error.set(this.errorMessage(error));
      return false;
    });
    return this.cartOperations;
  }

  private errorMessage(error: unknown): string {
    if (error instanceof Error) return error.message;
    return 'The request could not be completed.';
  }
}
