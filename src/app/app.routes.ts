import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Categories } from './pages/categories/categories';
import { Deals } from './pages/deals/deals';
import { About } from './pages/about/about';
import { Cart } from './cart/cart';

export const routes: Routes = [
  { path: '', component: Home, title: 'FreshMart | Home' },
  { path: 'categories', component: Categories, title: 'FreshMart | Categories' },
  { path: 'deals', component: Deals, title: 'FreshMart | Deals' },
  { path: 'about', component: About, title: 'FreshMart | About' },
  { path: 'cart', component: Cart, title: 'FreshMart | Cart & Delivery' },
  { path: '**', redirectTo: '' },
];
