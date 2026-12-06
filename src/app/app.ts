import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Shop } from './services/shop';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  templateUrl: './app.shell.html',
  styleUrl: './app.shell.scss',
})
export class App {
  readonly shop = inject(Shop);
  menuOpen = false;

  categories = [
    { name: 'Fresh Produce', icon: '🥬' },
    { name: 'Dairy & Eggs', icon: '🥛' },
    { name: 'Bakery', icon: '🥐' },
    { name: 'Meat & Seafood', icon: '🐟' },
    { name: 'Pantry', icon: '🥫' },
    { name: 'Frozen', icon: '🧊' },
  ];

  featured = [
    { name: 'Organic Avocado', detail: 'Fresh · 2 pack', price: '$4.99', oldPrice: '$6.49', emoji: '🥑', badge: '20% OFF' },
    { name: 'Farm Fresh Eggs', detail: 'Free range · 12 pack', price: '$5.49', oldPrice: '', emoji: '🥚', badge: 'FRESH' },
    { name: 'Whole Wheat Bread', detail: 'Artisan baked · 500g', price: '$3.29', oldPrice: '$4.00', emoji: '🍞', badge: 'SAVE $0.71' },
    { name: 'Sweet Strawberries', detail: 'Premium · 250g', price: '$4.49', oldPrice: '$5.49', emoji: '🍓', badge: 'LOCAL' },
  ];

  toggleMenu(): void {
    this.menuOpen = !this.menuOpen;
  }
}
