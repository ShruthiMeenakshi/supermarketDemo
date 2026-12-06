import { Component, inject } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { Product, Shop } from '../../services/shop';

@Component({ imports:[CurrencyPipe], selector:'app-deals', templateUrl:'./deals.html', styleUrl:'./deals.scss' })
export class Deals {
  readonly shop = inject(Shop);
  deals: Product[] = [
    {id:11,name:'Golden Bananas',detail:'Organic · 1kg',price:2.49,oldPrice:3.49,emoji:'🍌',badge:'29% OFF'},
    {id:12,name:'Farm Tomatoes',detail:'Vine ripened · 500g',price:3.99,oldPrice:5.49,emoji:'🍅',badge:'27% OFF'},
    {id:13,name:'Greek Yogurt',detail:'Natural · 500g',price:4.29,oldPrice:5.29,emoji:'🥣',badge:'$1 OFF'},
    {id:14,name:'Atlantic Salmon',detail:'Fresh cut · 300g',price:8.99,oldPrice:11.99,emoji:'🐟',badge:'25% OFF'},
    {id:15,name:'Baby Spinach',detail:'Washed · 200g',price:2.79,oldPrice:3.79,emoji:'🥬',badge:'26% OFF'},
    {id:16,name:'Sourdough Loaf',detail:'Artisan · 600g',price:4.49,oldPrice:5.49,emoji:'🥖',badge:'SAVE $1'}
  ];
}
