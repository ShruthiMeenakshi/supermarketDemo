import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Shop } from '../services/shop';

@Component({
  imports:[CurrencyPipe,FormsModule,RouterLink],
  selector:'app-cart', templateUrl:'./cart.html', styleUrl:'./cart.scss'
})
export class Cart {
  readonly shop=inject(Shop);
  address='';
  day='Today';
  time='30–45 min';
  readonly placed=signal(false);
  readonly checkingOut=signal(false);

  setAddress(event: Event): void { this.address=(event.target as HTMLInputElement).value; }
  setDeliveryMethod(method:'express'|'scheduled'): void { this.shop.deliveryMethod.set(method); }
  setDay(event: Event): void { this.day=(event.target as HTMLSelectElement).value; }
  setTime(event: Event): void { this.time=(event.target as HTMLSelectElement).value; }
  async checkout(): Promise<void> {
    if (!this.address.trim() || this.checkingOut()) return;
    this.checkingOut.set(true);
    const succeeded=await this.shop.checkout();
    this.checkingOut.set(false);
    if (succeeded) {
      this.shop.deliveryAddress.set(this.address); this.shop.deliveryDay.set(this.day); this.shop.deliveryTime.set(this.time); this.placed.set(true);
    }
  }
}
