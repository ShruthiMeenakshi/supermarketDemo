import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Category, Shop } from '../../services/shop';

@Component({
  imports: [RouterLink],
  selector: 'app-categories',
  templateUrl: './categories.html',
  styleUrl: './categories.scss',
})
export class Categories implements OnInit {
  private readonly shop = inject(Shop);
  readonly categories = signal<Array<Category & { emoji: string }>>([]);
  readonly loading = signal(true);
  readonly loadError = signal('');

  async ngOnInit(): Promise<void> {
    try {
      this.categories.set((await this.shop.getCategories()).map((category) => ({
        ...category,
        emoji: this.emojiFor(category.name),
      })));
    } catch {
      this.loadError.set('Categories could not be loaded. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }

  private emojiFor(name: string): string {
    const category = name.toLowerCase();
    if (category.includes('produce')) return '🥬';
    if (category.includes('dairy')) return '🥛';
    if (category.includes('bakery')) return '🥐';
    if (category.includes('meat') || category.includes('seafood')) return '🐟';
    if (category.includes('frozen')) return '🧊';
    if (category.includes('pantry')) return '🥫';
    return '🛒';
  }
}
