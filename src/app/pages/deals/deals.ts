import { Component, inject, OnInit, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { Product, Shop } from '../../services/shop';

@Component({ imports:[CurrencyPipe], selector:'app-deals', templateUrl:'./deals.html', styleUrl:'./deals.scss' })
export class Deals implements OnInit {
  readonly shop = inject(Shop);
  private readonly route = inject(ActivatedRoute);
  readonly deals = signal<Product[]>([]);
  readonly loading = signal(true);
  readonly loadError = signal('');

  async ngOnInit(): Promise<void> {
    try {
      const categoryId = Number(this.route.snapshot.queryParamMap.get('categoryId'));
      this.deals.set(await this.shop.getProducts(categoryId > 0 ? categoryId : undefined));
    } catch {
      this.loadError.set('Products could not be loaded. Please try again later.');
    } finally {
      this.loading.set(false);
    }
  }
}
