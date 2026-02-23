import { Component, inject, OnInit } from '@angular/core';
import { OidcSecurityService } from "angular-auth-oidc-client";
import { Product } from "../../model/product";
import { ProductService } from "../../services/product/product.service";
import { Router } from "@angular/router";
import { Order } from "../../model/order";
import { FormsModule } from "@angular/forms";
import { OrderService } from "../../services/order/order.service";

@Component({
  selector: 'app-homepage',
  templateUrl: './home-page.component.html',
  standalone: true,
  imports: [FormsModule],
  styleUrl: './home-page.component.css'
})
export class HomePageComponent implements OnInit {

  private readonly oidcSecurityService = inject(OidcSecurityService);
  private readonly productService = inject(ProductService);
  private readonly orderService = inject(OrderService);
  private readonly router = inject(Router);

  isAuthenticated = false;
  products: Product[] = [];

  quantityIsNull = false;
  orderSuccess = false;
  orderFailed = false;

  userDetails!: {
    email: string;
    firstName: string;
    lastName: string;
  };

  ngOnInit(): void {
    this.oidcSecurityService.isAuthenticated$.subscribe(({ isAuthenticated }) => {
      this.isAuthenticated = isAuthenticated;

      if (isAuthenticated) {

        // ✅ Load user details ONCE
        this.oidcSecurityService.userData$.subscribe(result => {
          this.userDetails = {
            email: result.userData.email,
            firstName: result.userData.given_name,
            lastName: result.userData.family_name

          };
        });

        // ✅ Load products
        this.productService.getProducts().subscribe(products => {
          this.products = products;
        });
      }
    });
  }

  goToCreateProductPage() {
    this.router.navigateByUrl('/add-product');
  }

  orderProduct(product: Product, quantity: string) {

    if (!quantity) {
      this.quantityIsNull = true;
      this.orderFailed = true;
      this.orderSuccess = false;
      return;
    }

    const order: Order = {
      skuCode: product.skuCode,
      price: product.price,
      quantity: Number(quantity),
      userDetails: this.userDetails
    };

    console.log('Order Payload:', order);

    this.orderService.placeOrder(order).subscribe({
      next: () => {
        this.orderSuccess = true;
        this.orderFailed = false;
      },
      error: () => {
        this.orderFailed = true;
        this.orderSuccess = false;
      }
    });
  }
}
