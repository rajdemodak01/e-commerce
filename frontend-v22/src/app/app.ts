import { Component, OnDestroy, OnInit, ViewEncapsulation, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  Address,
  Category,
  ConsumerProfile,
  OrderPlacementResponse,
  Product,
  StoreApiService,
} from './store-api.service';
import { AuthSession } from './auth-session';
import { BusinessStudioComponent } from './business/business-studio.component';
import { ConsumerWorkspaceComponent } from './consumer/consumer-workspace.component';

type AuthMode = 'signin' | 'signup';
type WorkspaceTab = 'shop' | 'addresses' | 'profile' | 'cart';
type Workspace = 'consumer' | 'business';

interface CartLine {
  product: Product;
  quantity: number;
}

const PREVIEW_PRODUCTS: Product[] = [
  {
    id: 'preview-earrings',
    businessId: 'preview',
    name: 'Gold-tone everyday earrings',
    description: 'Lightweight hoops with a warm finish, made to go with everything.',
    price: 799,
    stock: '20',
    category: 'Accessories',
    isPreview: true,
  },
  {
    id: 'preview-kurta',
    businessId: 'preview',
    name: 'Everyday cotton kurta',
    description: 'An easy, breathable staple for slow mornings and busy days.',
    price: 1499,
    stock: '10',
    category: "Women's wear",
    isPreview: true,
  },
];

@Component({
  encapsulation: ViewEncapsulation.None,
  imports: [BusinessStudioComponent, ConsumerWorkspaceComponent, FormsModule],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App implements OnDestroy, OnInit {
  readonly authMode = signal<AuthMode>('signin');
  readonly workspace = signal<Workspace>('consumer');
  readonly activeTab = signal<WorkspaceTab>('shop');
  readonly products = signal<Product[]>([]);
  readonly categories = signal<Category[]>([]);
  readonly addresses = signal<Address[]>([]);
  readonly profile = signal<ConsumerProfile | null>(null);
  readonly cart = signal<CartLine[]>([]);
  readonly orderConfirmation = signal<OrderPlacementResponse['orders'] | null>(null);
  readonly selectedCheckoutAddressId = signal('');
  readonly loading = signal(false);
  readonly savingAddress = signal(false);
  readonly placingOrder = signal(false);
  readonly pageError = signal('');
  readonly authError = signal('');
  readonly notice = signal('');
  readonly searchText = signal('');
  readonly selectedCategory = signal<string | null>(null);
  readonly addressFormOpen = signal(false);

  firstName = '';
  lastName = '';
  email = '';
  password = '';
  addressForm: AddressInput = emptyAddress();
  private readonly popStateHandler = (): void => this.syncRoute(window.location.pathname);

  constructor(
    readonly session: AuthSession,
    private readonly api: StoreApiService,
  ) {}

  ngOnInit(): void {
    window.addEventListener('popstate', this.popStateHandler);
    this.syncRoute(window.location.pathname);
  }

  ngOnDestroy(): void {
    window.removeEventListener('popstate', this.popStateHandler);
  }

  async submitAuth(): Promise<void> {
    this.authError.set('');
    this.notice.set('');
    this.loading.set(true);

    try {
      if (this.authMode() === 'signup') {
        await this.api.signup({
          firstName: this.firstName.trim(),
          lastName: this.lastName.trim(),
          email: this.email.trim(),
          password: this.password,
        });
      }

      const tokens = await this.api.signin(this.email.trim(), this.password);
      this.session.start(tokens);
      this.password = '';
      window.history.replaceState(null, '', this.workspace() === 'consumer' ? '/products' : '/business');
      if (this.workspace() === 'consumer') {
        await this.loadWorkspace();
      }
    } catch (error) {
      this.authError.set(this.api.errorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  async signOut(): Promise<void> {
    try {
      await this.api.logout(this.session.refreshToken());
    } catch (error) {
      this.pageError.set(`Signed out on this device, but the server could not revoke the refresh token: ${this.api.errorMessage(error)}`);
    } finally {
      this.session.end();
    }
    this.products.set([]);
    this.categories.set([]);
    this.addresses.set([]);
    this.profile.set(null);
    this.cart.set([]);
    this.orderConfirmation.set(null);
    this.activeTab.set('shop');
    this.workspace.set('consumer');
    this.pageError.set('');
    this.notice.set('You have been signed out.');
    window.history.replaceState(null, '', '/');
  }

  async loadWorkspace(): Promise<void> {
    this.loading.set(true);
    this.pageError.set('');
    try {
      const [catalog, categories, profile] = await Promise.all([
        this.api.products(),
        this.api.categories(),
        this.api.consumerProfile(),
      ]);
      this.products.set(this.includePreviewProducts(catalog.items));
      this.categories.set(categories);
      this.profile.set(profile);
      this.addresses.set(profile.addresses);
      this.selectDefaultAddress(profile.addresses);
    } catch (error) {
      this.pageError.set(this.api.errorMessage(error));
      if (this.api.isUnauthorized(error)) {
        this.session.end();
      }
    } finally {
      this.loading.set(false);
    }
  }

  selectWorkspace(workspace: Workspace): void {
    this.workspace.set(workspace);
    this.notice.set('');
    this.pageError.set('');
    this.navigate(workspace === 'consumer' ? '/products' : '/business');
  }

  async applySearch(): Promise<void> {
    await this.loadCatalog();
  }

  async selectCategory(categoryId: string | null): Promise<void> {
    this.selectedCategory.set(categoryId);
    this.searchText.set('');
    await this.loadCatalog();
  }

  async openAddresses(): Promise<void> {
    this.navigate('/addresses');
  }

  openProfile(): void {
    this.navigate('/profile');
  }

  async openShop(): Promise<void> {
    this.navigate('/products');
    this.addressFormOpen.set(false);
  }

  openCart(): void {
    this.navigate('/cart');
  }

  addToCart(product: Product): void {
    this.pageError.set('');
    this.orderConfirmation.set(null);
    if (product.isPreview) {
      this.pageError.set('Preview items are for display only and cannot be ordered.');
      return;
    }

    const stock = this.availableStock(product);
    if (stock < 1) {
      this.pageError.set('This product is currently out of stock.');
      return;
    }

    const existing = this.cart().find((line) => line.product.id === product.id);
    if (existing && existing.quantity >= stock) {
      this.pageError.set(`Only ${stock} of this product are available.`);
      return;
    }
    this.cart.update((lines) => {
      const current = lines.find((line) => line.product.id === product.id);
      if (current) {
        return lines.map((line) => line.product.id === product.id
          ? { ...line, quantity: line.quantity + 1 }
          : line);
      }
      return [...lines, { product, quantity: 1 }];
    });
    this.notice.set(`${product.name} added to your bag.`);
  }

  availableStock(product: Product): number {
    const quantity = Number(product.stock);
    return Number.isInteger(quantity) && quantity > 0 ? quantity : 0;
  }

  cartItemCount(): number {
    return this.cart().reduce((count, line) => count + line.quantity, 0);
  }

  cartTotal(): number {
    return this.cart().reduce((total, line) => total + line.product.price * line.quantity, 0);
  }

  adjustCartQuantity(product: Product, change: number): void {
    this.pageError.set('');
    const line = this.cart().find((item) => item.product.id === product.id);
    if (!line) {
      return;
    }
    const quantity = line.quantity + change;
    if (quantity < 1) {
      this.removeFromCart(product.id);
      return;
    }
    if (quantity > this.availableStock(product)) {
      this.pageError.set(`Only ${this.availableStock(product)} of ${product.name} are available.`);
      return;
    }
    this.cart.update((lines) => lines.map((item) => item.product.id === product.id
      ? { ...item, quantity }
      : item));
  }

  removeFromCart(productId: string): void {
    this.cart.update((lines) => lines.filter((line) => line.product.id !== productId));
    this.pageError.set('');
  }

  async placeOrder(): Promise<void> {
    this.pageError.set('');
    this.orderConfirmation.set(null);
    if (this.cart().length === 0) {
      this.pageError.set('Add a product to your bag before checking out.');
      return;
    }
    if (!this.selectedCheckoutAddressId()) {
      this.pageError.set('Choose a delivery address before placing your order.');
      return;
    }

    this.placingOrder.set(true);
    try {
      const response = await this.api.placeConsumerOrder({
        addressId: this.selectedCheckoutAddressId(),
        items: this.cart().map((line) => ({
          productId: line.product.id,
          quantity: line.quantity,
        })),
      });
      this.orderConfirmation.set(response.orders);
      this.cart.set([]);
      this.notice.set('Your order has been placed. Payment is due on delivery.');
    } catch (error) {
      this.pageError.set(this.api.checkoutErrorMessage(error));
      if (this.api.isUnauthorized(error)) {
        this.session.end();
      }
    } finally {
      this.placingOrder.set(false);
    }
  }

  private async refreshProfile(): Promise<void> {
    this.loading.set(true);
    this.pageError.set('');
    try {
      const profile = await this.api.consumerProfile();
      this.profile.set(profile);
      this.addresses.set(profile.addresses);
      this.selectDefaultAddress(profile.addresses);
    } catch (error) {
      this.pageError.set(this.api.errorMessage(error));
      if (this.api.isUnauthorized(error)) {
        this.session.end();
      }
    } finally {
      this.loading.set(false);
    }
  }

  private navigate(path: string): void {
    window.history.pushState(null, '', path);
    this.syncRoute(path);
  }

  private syncRoute(currentPath: string): void {
    const path = currentPath.split(/[?#]/, 1)[0] || '/';
    this.pageError.set('');
    this.notice.set('');

    if (path === '/') {
      this.workspace.set('consumer');
      this.activeTab.set('shop');
      if (this.session.accessToken()) {
        window.history.replaceState(null, '', '/products');
        this.syncRoute('/products');
      }
      return;
    }

    if (path === '/business') {
      this.workspace.set('business');
      return;
    }

    this.workspace.set('consumer');
    if (path === '/profile') {
      this.activeTab.set('profile');
      if (this.session.accessToken()) {
        void this.refreshProfile();
      }
    } else if (path === '/addresses') {
      this.activeTab.set('addresses');
      if (this.session.accessToken()) {
        void this.loadAddresses();
      }
    } else if (path === '/cart') {
      this.activeTab.set('cart');
      if (this.session.accessToken() && this.addresses().length === 0) {
        void this.loadAddresses();
      }
    } else {
      if (path !== '/products') {
        window.history.replaceState(null, '', '/products');
      }
      this.activeTab.set('shop');
      if (this.session.accessToken() && !this.profile()) {
        void this.loadWorkspace();
      }
    }
  }

  beginAddress(): void {
    this.addressForm = emptyAddress();
    this.addressFormOpen.set(true);
    this.pageError.set('');
  }

  cancelAddress(): void {
    this.addressFormOpen.set(false);
  }

  async saveAddress(): Promise<void> {
    this.savingAddress.set(true);
    this.pageError.set('');
    try {
      await this.api.createAddress(this.addressForm);
      this.addressFormOpen.set(false);
      this.notice.set('Delivery address saved.');
      await this.loadAddresses();
      if (this.profile()) {
        this.profile.update((profile) => profile ? { ...profile, addresses: this.addresses() } : profile);
      }
    } catch (error) {
      this.pageError.set(this.api.errorMessage(error));
    } finally {
      this.savingAddress.set(false);
    }
  }

  async deleteAddress(address: Address): Promise<void> {
    if (!window.confirm(`Remove the address for ${address.fullName}?`)) {
      return;
    }

    this.pageError.set('');
    try {
      await this.api.deleteAddress(address.id);
      await this.loadAddresses();
      if (this.profile()) {
        this.profile.update((profile) => profile ? { ...profile, addresses: this.addresses() } : profile);
      }
      this.notice.set('Address removed.');
    } catch (error) {
      this.pageError.set(this.api.errorMessage(error));
    }
  }

  formatPrice(price: number): string {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 2,
    }).format(price);
  }

  stockLabel(stock: string): string {
    return stock.trim().toLowerCase() === '0' ? 'Currently unavailable' : 'Ready to ship';
  }

  private async loadCatalog(): Promise<void> {
    this.loading.set(true);
    this.pageError.set('');
    try {
      const catalog = await this.api.products(
        this.searchText().trim(),
        this.selectedCategory() ?? undefined,
      );
      this.products.set(this.includePreviewProducts(catalog.items));
    } catch (error) {
      this.pageError.set(this.api.errorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  private async loadAddresses(): Promise<void> {
    this.loading.set(true);
    this.pageError.set('');
    try {
      const addresses = await this.api.addresses();
      this.addresses.set(addresses);
      this.selectDefaultAddress(addresses);
    } catch (error) {
      this.pageError.set(this.api.errorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  private includePreviewProducts(products: Product[]): Product[] {
    const query = this.searchText().trim().toLowerCase();
    const selectedCategory = this.categories()
      .find((category) => category.id === this.selectedCategory())
      ?.name.toLowerCase();
    const previewProducts = PREVIEW_PRODUCTS.filter((product) => {
      const matchesQuery = !query
        || `${product.name} ${product.description ?? ''} ${product.category ?? ''}`.toLowerCase().includes(query);
      const matchesCategory = !selectedCategory
        || product.category?.toLowerCase() === selectedCategory;
      return matchesQuery && matchesCategory;
    });

    return [...products, ...previewProducts];
  }

  private selectDefaultAddress(addresses: Address[]): void {
    if (addresses.some((address) => address.id === this.selectedCheckoutAddressId())) {
      return;
    }
    this.selectedCheckoutAddressId.set(
      addresses.find((address) => address.isDefault)?.id ?? addresses[0]?.id ?? '',
    );
  }
}

interface AddressInput {
  fullName: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  pinCode: string;
  isDefault: boolean;
}

function emptyAddress(): AddressInput {
  return {
    fullName: '',
    phone: '',
    address: '',
    city: '',
    state: '',
    pinCode: '',
    isDefault: false,
  };
}
