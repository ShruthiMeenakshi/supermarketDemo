import { Component, inject, OnInit, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Product, Shop } from '../../services/shop';

@Component({
  imports: [RouterLink, CurrencyPipe],
  selector: 'app-home',
  styleUrl: './home.scss',
  templateUrl: './home.html',
})
export class Home implements OnInit {
  readonly shop = inject(Shop);
  readonly products = signal<Product[]>([]);
  readonly loading = signal(true);
  readonly loadError = signal('');

  async ngOnInit(): Promise<void> {
    try {
      this.products.set((await this.shop.getProducts()).slice(0, 4));
    } catch {
      this.loadError.set('Products could not be loaded. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }
}
