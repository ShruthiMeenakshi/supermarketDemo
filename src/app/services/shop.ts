import { Injectable, computed, signal } from '@angular/core';

export interface Product {
  id: number;
  name: string;
  detail: string;
  price: number;
  oldPrice?: number;
  emoji: string;
  badge?: string;
}

export interface CartItem extends Product {
  quantity: number;
}

@Injectable({ providedIn: 'root' })
export class Shop {
  readonly cart = signal<CartItem[]>([]);
  readonly deliveryMethod = signal<'express' | 'scheduled'>('express');
  readonly deliveryAddress = signal('');
  readonly deliveryDay = signal('Today');
  readonly deliveryTime = signal('30–45 min');

  readonly cartCount = computed(() => this.cart().reduce((sum, item) => sum + item.quantity, 0));
  readonly subtotal = computed(() => this.cart().reduce((sum, item) => sum + item.price * item.quantity, 0));
  readonly deliveryFee = computed(() => this.deliveryMethod() === 'express' ? 2.99 : 0);
  readonly total = computed(() => this.subtotal() + this.deliveryFee());

  add(product: Product): void {
    const items = this.cart();
    const existing = items.find((item) => item.id === product.id);
    this.cart.set(existing
      ? items.map((item) => item.id === product.id ? { ...item, quantity: item.quantity + 1 } : item)
      : [...items, { ...product, quantity: 1 }]);
  }

  changeQuantity(id: number, change: number): void {
    this.cart.set(this.cart()
      .map((item) => item.id === id ? { ...item, quantity: item.quantity + change } : item)
      .filter((item) => item.quantity > 0));
  }

  remove(id: number): void {
    this.cart.set(this.cart().filter((item) => item.id !== id));
  }
}
