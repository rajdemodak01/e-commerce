import { Component, Input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  BusinessProfile,
  BusinessRequest,
  Category,
  ProviderOrder,
  ProviderOrderDetails,
  ProviderProduct,
  ProviderProductRequest,
  StoreApiService,
} from '../store-api.service';
import type { App } from '../app';

type BusinessTab = 'overview' | 'products' | 'orders' | 'store';

interface BusinessForm {
  businessName: string;
  description: string;
  contactEmail: string;
  contactPhone: string;
  address: string;
  city: string;
  state: string;
  pinCode: string;
  status: string;
}

interface ProductForm {
  name: string;
  description: string;
  stock: string;
  price: number;
  categoryId: string;
}

@Component({
  imports: [FormsModule],
  selector: 'app-business-studio',
  styleUrl: './business-studio.component.css',
  templateUrl: './business-studio.component.html',
})
export class BusinessStudioComponent implements OnInit {
  @Input({ required: true }) controller!: App;

  readonly business = signal<BusinessProfile | null>(null);
  readonly categories = signal<Category[]>([]);
  readonly products = signal<ProviderProduct[]>([]);
  readonly orders = signal<ProviderOrder[]>([]);
  readonly productCount = signal(0);
  readonly orderCount = signal(0);
  readonly productPage = signal(0);
  readonly productPages = signal(0);
  readonly orderPage = signal(0);
  readonly orderPages = signal(0);
  readonly selectedOrder = signal<ProviderOrderDetails | null>(null);
  readonly activeTab = signal<BusinessTab>('overview');
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly businessMissing = signal(false);
  readonly businessFormOpen = signal(false);
  readonly productFormOpen = signal(false);
  readonly editingProductId = signal<string | null>(null);
  readonly error = signal('');
  readonly success = signal('');
  readonly productSearch = signal('');
  readonly productCategoryFilter = signal('');
  readonly productSort = signal('lastUpdatedAt');
  readonly productSortDirection = signal('desc');
  readonly orderStatusFilter = signal('');
  readonly orderStartDate = signal('');
  readonly orderEndDate = signal('');

  businessForm: BusinessForm = emptyBusinessForm();
  productForm: ProductForm = emptyProductForm();
  orderStatusDraft = '';

  constructor(private readonly api: StoreApiService) {}

  ngOnInit(): void {
    void this.loadWorkspace();
  }

  async loadWorkspace(): Promise<void> {
    this.loading.set(true);
    this.error.set('');
    this.success.set('');
    this.businessMissing.set(false);

    try {
      const business = await this.api.businessMe();
      this.business.set(business);
      this.businessForm = businessToForm(business);
      await this.loadBusinessData();
    } catch (error) {
      const detail = this.api.providerErrorDetail(error);
      if (detail?.toLowerCase().includes('business not found')) {
        this.business.set(null);
        this.businessMissing.set(true);
      } else {
        this.setError(error);
      }
    } finally {
      this.loading.set(false);
    }
  }

  selectTab(tab: BusinessTab): void {
    this.activeTab.set(tab);
    this.productFormOpen.set(false);
    this.selectedOrder.set(null);
    this.error.set('');
    this.success.set('');
  }

  beginBusinessEdit(): void {
    const business = this.business();
    this.businessForm = business ? businessToForm(business) : emptyBusinessForm();
    this.businessFormOpen.set(true);
    this.error.set('');
    this.success.set('');
  }

  async saveBusiness(): Promise<void> {
    this.saving.set(true);
    this.error.set('');
    this.success.set('');
    try {
      const request: BusinessRequest = {
        ...this.businessForm,
        description: nullable(this.businessForm.description),
        contactEmail: nullable(this.businessForm.contactEmail),
        contactPhone: nullable(this.businessForm.contactPhone),
      };
      const result = this.business()
        ? await this.api.updateBusiness(request)
        : await this.api.createBusiness(request);
      this.business.set(result);
      this.businessForm = businessToForm(result);
      this.businessMissing.set(false);
      this.businessFormOpen.set(false);
      if (this.products().length === 0 && this.categories().length === 0) {
        await this.loadBusinessData();
      }
      this.success.set('Business details saved.');
    } catch (error) {
      this.setError(error);
    } finally {
      this.saving.set(false);
    }
  }

  beginProductAdd(): void {
    this.editingProductId.set(null);
    this.productForm = emptyProductForm(this.categories()[0]?.id ?? '');
    this.productFormOpen.set(true);
    this.error.set('');
    this.success.set('');
  }

  async beginProductEdit(product: ProviderProduct): Promise<void> {
    this.error.set('');
    try {
      product = await this.api.providerProduct(product.id);
    } catch (error) {
      this.setError(error);
      return;
    }
    this.editingProductId.set(product.id);
    this.productForm = {
      name: product.name,
      description: product.description ?? '',
      stock: product.stock,
      price: product.price,
      categoryId: product.categoryId,
    };
    this.productFormOpen.set(true);
    this.error.set('');
    this.success.set('');
  }

  async applyProductFilters(): Promise<void> {
    this.productPage.set(0);
    this.error.set('');
    try {
      await this.reloadProducts();
    } catch (error) {
      this.setError(error);
    }
  }

  async applyOrderFilters(): Promise<void> {
    this.orderPage.set(0);
    this.error.set('');
    try {
      await this.reloadOrders();
    } catch (error) {
      this.setError(error);
    }
  }

  async goToProductPage(page: number): Promise<void> {
    if (page < 0 || page >= this.productPages()) {
      return;
    }
    this.productPage.set(page);
    await this.applyProductPage();
  }

  async goToOrderPage(page: number): Promise<void> {
    if (page < 0 || page >= this.orderPages()) {
      return;
    }
    this.orderPage.set(page);
    await this.applyOrderPage();
  }

  async saveProduct(): Promise<void> {
    if (!this.productForm.categoryId) {
      this.error.set('Select a category before saving. Add categories through the existing category API.');
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.success.set('');
    try {
      const request: ProviderProductRequest = {
        name: this.productForm.name.trim(),
        description: nullable(this.productForm.description),
        stock: this.productForm.stock.trim(),
        price: Number(this.productForm.price),
        categoryId: this.productForm.categoryId,
      };
      const editingId = this.editingProductId();
      if (editingId) {
        await this.api.updateProviderProduct(editingId, request);
      } else {
        await this.api.addProviderProduct(request);
      }
      this.productFormOpen.set(false);
      this.success.set(editingId ? 'Product updated.' : 'Product added.');
      this.editingProductId.set(null);
      await this.reloadProducts();
    } catch (error) {
      this.setError(error);
    } finally {
      this.saving.set(false);
    }
  }

  async deleteProduct(product: ProviderProduct): Promise<void> {
    if (!window.confirm(`Delete "${product.name}" from your catalog?`)) {
      return;
    }
    this.error.set('');
    this.success.set('');
    try {
      await this.api.deleteProviderProduct(product.id);
      this.success.set('Product deleted.');
      await this.reloadProducts();
    } catch (error) {
      this.setError(error);
    }
  }

  async openOrder(order: ProviderOrder): Promise<void> {
    this.error.set('');
    this.success.set('');
    this.selectedOrder.set(null);
    try {
      const details = await this.api.providerOrder(order.id);
      this.selectedOrder.set(details);
      this.orderStatusDraft = details.orderStatus;
    } catch (error) {
      this.setError(error);
    }
  }

  async saveOrderStatus(): Promise<void> {
    const order = this.selectedOrder();
    const status = this.orderStatusDraft.trim();
    if (!order || !status) {
      this.error.set('Enter an order status before saving.');
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.success.set('');
    try {
      const updated = await this.api.updateProviderOrderStatus(order.id, status);
      this.selectedOrder.set(updated);
      this.orderStatusDraft = updated.orderStatus;
      await this.reloadOrders();
      this.success.set('Order status updated.');
    } catch (error) {
      this.setError(error);
    } finally {
      this.saving.set(false);
    }
  }

  formatDate(date: string): string {
    const parsedDate = new Date(date);
    return Number.isNaN(parsedDate.getTime())
      ? date
      : parsedDate.toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' });
  }

  stockTone(stock: string): 'low' | 'normal' {
    const quantity = Number(stock);
    return Number.isFinite(quantity) && quantity <= 5 ? 'low' : 'normal';
  }

  lowStockCount(): number {
    return this.products().filter((product) => this.stockTone(product.stock) === 'low').length;
  }

  private async reloadProducts(): Promise<void> {
    const page = await this.fetchProducts();
    this.products.set(page.content);
    this.productCount.set(page.totalElements);
    this.productPages.set(page.totalPages);
  }

  private fetchProducts() {
    return this.api.providerProducts(
      this.productSearch(),
      this.productCategoryFilter(),
      this.productSort(),
      this.productSortDirection(),
      this.productPage(),
    );
  }

  private async reloadOrders(): Promise<void> {
    const page = await this.fetchOrders();
    this.orders.set(page.content);
    this.orderCount.set(page.totalElements);
    this.orderPages.set(page.totalPages);
  }

  private fetchOrders() {
    return this.api.providerOrders(
      this.orderStatusFilter(),
      this.orderStartDate(),
      this.orderEndDate(),
      this.orderPage(),
    );
  }

  private async applyProductPage(): Promise<void> {
    this.error.set('');
    try {
      await this.reloadProducts();
    } catch (error) {
      this.setError(error);
    }
  }

  private async applyOrderPage(): Promise<void> {
    this.error.set('');
    try {
      await this.reloadOrders();
    } catch (error) {
      this.setError(error);
    }
  }

  private async loadBusinessData(): Promise<void> {
    const [products, orders] = await Promise.all([
      this.fetchProducts(),
      this.fetchOrders(),
    ]);
    this.products.set(products.content);
    this.productCount.set(products.totalElements);
    this.productPages.set(products.totalPages);
    this.orders.set(orders.content);
    this.orderCount.set(orders.totalElements);
    this.orderPages.set(orders.totalPages);

    try {
      this.categories.set(await this.api.categories());
    } catch (error) {
      this.setError(error);
    }
  }

  private setError(error: unknown): void {
    if (this.api.isUnauthorized(error)) {
      this.controller.session.end();
    }
    this.error.set(this.api.providerErrorMessage(error));
  }
}

function emptyBusinessForm(): BusinessForm {
  return {
    businessName: '',
    description: '',
    contactEmail: '',
    contactPhone: '',
    address: '',
    city: '',
    state: '',
    pinCode: '',
    status: 'ACTIVE',
  };
}

function businessToForm(business: BusinessProfile): BusinessForm {
  return {
    businessName: business.businessName,
    description: business.description ?? '',
    contactEmail: business.contactEmail ?? '',
    contactPhone: business.contactPhone ?? '',
    address: business.address,
    city: business.city,
    state: business.state,
    pinCode: business.pinCode,
    status: business.status,
  };
}

function emptyProductForm(categoryId = ''): ProductForm {
  return {
    name: '',
    description: '',
    stock: '0',
    price: 1,
    categoryId,
  };
}

function nullable(value: string): string | null {
  const trimmed = value.trim();
  return trimmed ? trimmed : null;
}
