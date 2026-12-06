import { Component, inject } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Product, Shop } from '../../services/shop';

@Component({
  imports: [RouterLink, CurrencyPipe],
  selector: 'app-home',
  styleUrl: './home.scss',
  templateUrl: './home.html',
})
export class Home {
  readonly shop = inject(Shop);

  products: Product[] = [
    { id: 1, name: 'Organic Avocado', detail: 'Fresh · 2 pack', price: 4.99, oldPrice: 6.49, emoji: '🥑', badge: '20% OFF' },
    { id: 2, name: 'Farm Fresh Eggs', detail: 'Free range · 12 pack', price: 5.49, emoji: '🥚', badge: 'FRESH' },
    { id: 3, name: 'Whole Wheat Bread', detail: 'Artisan baked · 500g', price: 3.29, oldPrice: 4, emoji: '🍞', badge: 'SAVE $0.71' },
    { id: 4, name: 'Sweet Strawberries', detail: 'Premium · 250g', price: 4.49, oldPrice: 5.49, emoji: '🍓', badge: 'LOCAL' },
  ];
}
