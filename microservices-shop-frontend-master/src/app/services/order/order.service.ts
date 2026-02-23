import { Injectable } from '@angular/core';
import { Observable, from } from "rxjs";
import { HttpClient, HttpHeaders } from "@angular/common/http";
import { Order } from "../../model/order";
import { OidcSecurityService } from "angular-auth-oidc-client";
import { switchMap } from "rxjs/operators";

@Injectable({
  providedIn: 'root'
})
export class OrderService {

  constructor(
    private httpClient: HttpClient,
    private oidcSecurityService: OidcSecurityService
  ) {}

  placeOrder(order: Order): Observable<string> {
    return this.oidcSecurityService.getAccessToken().pipe(
      switchMap(token => {
        const httpOptions = {
          headers: new HttpHeaders({
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
          }),
          responseType: 'text' as 'json'
        };
        return this.httpClient.post<string>(
          'http://localhost:9000/api/order',
          order,
          httpOptions
        );
      })
    );
  }
}
