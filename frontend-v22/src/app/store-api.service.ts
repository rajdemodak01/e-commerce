import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

const IDENTITY_API = 'http://localhost:4001';
const CONSUMER_API = 'http://localhost:8082/api';
const PROVIDER_API = '/api/provider';
const ORDER_API = '/api/consumer/orders';

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface Category {
  id: string;
  name: string;
  description: string | null;
}

export interface Product {
  id: string;
  businessId: string;
  name: string;
  description: string | null;
  price: number;
  stock: string;
  category?: string;
  isPreview?: boolean;
}

export interface ProductPage {
  items: Product[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface Address {
  id: string;
  userId: string;
  fullName: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  pinCode: string;
  isDefault: boolean;
}

export interface ConsumerProfile {
  user: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
    accountStatus: string;
    roles: string[];
  };
  addresses: Address[];
}

export interface BusinessProfile {
  id: string;
  userId: string;
  businessName: string;
  description: string | null;
  contactEmail: string | null;
  contactPhone: string | null;
  address: string;
  city: string;
  state: string;
  pinCode: string;
  status: string;
  version: number;
  lastUpdatedAt: string;
}

export interface BusinessRequest {
  businessName: string;
  description: string | null;
  contactEmail: string | null;
  contactPhone: string | null;
  address: string;
  city: string;
  state: string;
  pinCode: string;
  status: string;
}

export interface ProviderProduct {
  id: string;
  name: string;
  description: string | null;
  stock: string;
  price: number;
  categoryId: string;
  categoryName: string;
  lastUpdatedAt: string;
}

export interface ProviderProductRequest {
  name: string;
  description: string | null;
  stock: string;
  price: number;
  categoryId: string;
}

export interface ProviderPage<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface ProviderOrder {
  id: string;
  orderStatus: string;
  paymentStatus: string;
  lastUpdatedAt: string;
}

export interface ProviderOrderDetails extends ProviderOrder {
  totalAmount: number;
  paymentMethod: string;
  deliveryAddress: {
    id: string;
    fullName: string;
    phone: string;
    address: string;
    city: string;
    state: string;
    pinCode: string;
  } | null;
  items: Array<{
    productId: string;
    productName: string;
    unitPrice: number;
    quantity: number;
    totalPrice: number;
  }>;
}

export interface PlaceOrderRequest {
  addressId: string;
  items: Array<{
    productId: string;
    quantity: number;
  }>;
}

export interface OrderPlacementResponse {
  orders: ProviderOrderDetails[];
}

export interface SignupRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface AddressRequest {
  fullName: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  pinCode: string;
  isDefault: boolean;
}

@Injectable({ providedIn: 'root' })
export class StoreApiService {
  constructor(private readonly http: HttpClient) {}

  signup(body: SignupRequest): Promise<void> {
    return firstValueFrom(this.http.post<void>(`${IDENTITY_API}/api/auth/signup`, body));
  }

  signin(email: string, password: string): Promise<TokenResponse> {
    return firstValueFrom(this.http.post<TokenResponse>(`${IDENTITY_API}/api/auth/signin`, {
      email,
      password,
    }));
  }

  async logout(refreshToken: string | null): Promise<void> {
    if (!refreshToken) {
      return;
    }
    await firstValueFrom(this.http.post<void>(`${IDENTITY_API}/api/auth/logout`, { refreshToken }));
  }

  categories(): Promise<Category[]> {
    return firstValueFrom(this.http.get<Category[]>(`${CONSUMER_API}/categories`));
  }

  products(query = '', categoryId?: string): Promise<ProductPage> {
    let params = new HttpParams().set('page', '0').set('size', '12');
    if (query) {
      params = params.set('q', query);
    }
    if (categoryId) {
      params = params.set('categoryId', categoryId);
    }

    const url = query
      ? `${CONSUMER_API}/products/search`
      : `${CONSUMER_API}/products`;
    return firstValueFrom(this.http.get<ProductPage>(url, { params }));
  }

  consumerProfile(): Promise<ConsumerProfile> {
    return firstValueFrom(this.http.get<ConsumerProfile>(`${CONSUMER_API}/consumer/profile`));
  }

  addresses(): Promise<Address[]> {
    return firstValueFrom(this.http.get<Address[]>(`${CONSUMER_API}/addresses`));
  }

  createAddress(body: AddressRequest): Promise<Address> {
    return firstValueFrom(this.http.post<Address>(`${CONSUMER_API}/addresses`, body));
  }

  deleteAddress(id: string): Promise<void> {
    return firstValueFrom(this.http.delete<void>(`${CONSUMER_API}/addresses/${id}`));
  }

  businessMe(): Promise<BusinessProfile> {
    return firstValueFrom(this.http.get<BusinessProfile>(`${PROVIDER_API}/businesses/me`));
  }

  createBusiness(body: BusinessRequest): Promise<BusinessProfile> {
    return firstValueFrom(this.http.post<BusinessProfile>(`${PROVIDER_API}/businesses/add`, body));
  }

  updateBusiness(body: BusinessRequest): Promise<BusinessProfile> {
    return firstValueFrom(this.http.post<BusinessProfile>(`${PROVIDER_API}/businesses/set`, body));
  }

  providerProducts(
    name = '',
    categoryId = '',
    sortBy = 'lastUpdatedAt',
    direction = 'desc',
    page = 0,
  ): Promise<ProviderPage<ProviderProduct>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', '20')
      .set('sortBy', sortBy)
      .set('direction', direction);
    if (name.trim()) {
      params = params.set('name', name.trim());
    }
    if (categoryId) {
      params = params.set('categoryId', categoryId);
    }
    return firstValueFrom(this.http.get<ProviderPage<ProviderProduct>>(`${PROVIDER_API}/products/list`, { params }));
  }

  providerProduct(id: string): Promise<ProviderProduct> {
    const params = new HttpParams().set('id', id);
    return firstValueFrom(this.http.get<ProviderProduct>(`${PROVIDER_API}/products/get`, { params }));
  }

  addProviderProduct(body: ProviderProductRequest): Promise<ProviderProduct> {
    return firstValueFrom(this.http.post<ProviderProduct>(`${PROVIDER_API}/products/add`, body));
  }

  updateProviderProduct(id: string, body: ProviderProductRequest): Promise<ProviderProduct> {
    const params = new HttpParams().set('id', id);
    return firstValueFrom(this.http.post<ProviderProduct>(`${PROVIDER_API}/products/set`, body, { params }));
  }

  deleteProviderProduct(id: string): Promise<{ message: string }> {
    const params = new HttpParams().set('id', id);
    return firstValueFrom(this.http.post<{ message: string }>(`${PROVIDER_API}/products/delete`, null, { params }));
  }

  providerOrders(status = '', startDate = '', endDate = '', page = 0): Promise<ProviderPage<ProviderOrder>> {
    let params = new HttpParams().set('page', page).set('size', '20');
    if (status.trim()) {
      params = params.set('status', status.trim());
    }
    if (startDate) {
      params = params.set('startDate', startDate);
    }
    if (endDate) {
      params = params.set('endDate', endDate);
    }
    return firstValueFrom(this.http.get<ProviderPage<ProviderOrder>>(`${PROVIDER_API}/orders/list`, { params }));
  }

  providerOrder(id: string): Promise<ProviderOrderDetails> {
    const params = new HttpParams().set('id', id);
    return firstValueFrom(this.http.get<ProviderOrderDetails>(`${PROVIDER_API}/orders/get`, { params }));
  }

  updateProviderOrderStatus(id: string, status: string): Promise<ProviderOrderDetails> {
    const params = new HttpParams().set('id', id);
    return firstValueFrom(this.http.post<ProviderOrderDetails>(
      `${PROVIDER_API}/orders/set`,
      { status },
      { params },
    ));
  }

  placeConsumerOrder(body: PlaceOrderRequest): Promise<OrderPlacementResponse> {
    return firstValueFrom(this.http.post<OrderPlacementResponse>(ORDER_API, body));
  }

  isUnauthorized(error: unknown): boolean {
    return error instanceof HttpErrorResponse && error.status === 401;
  }

  errorMessage(error: unknown): string {
    if (!(error instanceof HttpErrorResponse)) {
      return 'Something went wrong. Please try again.';
    }
    if (error.status === 0) {
      return 'Can’t reach the services. Check that Identity (4001) and Consumer (8082) are running and their local CORS origins allow this app.';
    }
    if (error.status === 401) {
      return 'Your sign-in details were not accepted, or your session expired. Please sign in again.';
    }
    if (error.status === 403) {
      return 'This account does not have permission to access the consumer area.';
    }
    if (error.status === 409) {
      return 'An account with this email already exists. Try signing in instead.';
    }
    if (error.status === 400) {
      return 'Please check the fields and try again. Passwords must contain at least 8 characters.';
    }
    if (error.status === 503) {
      return 'Identity is temporarily unavailable. Make sure Identity Service is running on port 4001.';
    }
    return `The request failed (${error.status}). Please try again.`;
  }

  providerErrorMessage(error: unknown): string {
    if (!(error instanceof HttpErrorResponse)) {
      return 'The provider request failed. Please try again.';
    }
    if (error.status === 0) {
      return 'Can’t reach the provider API. Start the backend on port 8080 and run this frontend with npm start so its API proxy is active.';
    }

    const detail = this.providerErrorDetail(error);
    if (detail) {
      return detail;
    }
    if (error.status === 401) {
      return 'Identity did not accept the access token. Please sign in again.';
    }
    if (error.status === 403) {
      return 'Your account is not permitted to use this provider feature.';
    }
    return `The provider request failed (${error.status}). Please try again.`;
  }

  providerErrorDetail(error: unknown): string | null {
    if (!(error instanceof HttpErrorResponse)
      || typeof error.error !== 'object'
      || error.error === null
      || !('message' in error.error)
      || typeof error.error.message !== 'string') {
      return null;
    }
    return error.error.message;
  }

  checkoutErrorMessage(error: unknown): string {
    if (!(error instanceof HttpErrorResponse)) {
      return 'We couldn’t place your order. Please try again.';
    }
    if (error.status === 0) {
      return 'Can’t reach the order service. Make sure the backend is running on port 8080 and the frontend was started with npm start.';
    }
    return this.providerErrorDetail(error)
      ?? `We couldn’t place your order (${error.status}). Please try again.`;
  }
}
