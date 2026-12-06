import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-categories',
  templateUrl: './categories.html',
  styleUrl: './categories.scss',
})
export class Categories {
  categories = [
    { name: 'Fresh Produce', emoji: '🥬', count: '42 products' },
    { name: 'Dairy & Eggs', emoji: '🥛', count: '28 products' },
    { name: 'Bakery', emoji: '🥐', count: '24 products' },
    { name: 'Meat & Seafood', emoji: '🐟', count: '35 products' },
    { name: 'Pantry', emoji: '🥫', count: '68 products' },
    { name: 'Frozen', emoji: '🧊', count: '31 products' },
  ];
}
