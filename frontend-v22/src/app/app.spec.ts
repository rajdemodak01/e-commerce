import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    window.history.replaceState(null, '', '/');
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient()],
    })
      .compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render the sign-in screen', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h2')?.textContent).toContain('Welcome back');
    expect(compiled.querySelector('form')).toBeTruthy();
    expect(window.location.pathname).toBe('/');
  });

  it('should update the page URL when switching to Business Studio', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;

    app.selectWorkspace('business');

    expect(window.location.pathname).toBe('/business');
  });

  it('should give the catalog and profile distinct page URLs', () => {
    const app = TestBed.createComponent(App).componentInstance;

    app.openShop();
    expect(window.location.pathname).toBe('/products');

    app.openProfile();
    expect(window.location.pathname).toBe('/profile');
  });

  it('adds purchasable catalog items to the bag but rejects preview items', () => {
    const app = TestBed.createComponent(App).componentInstance;
    const product = {
      id: 'real-product',
      businessId: 'business-id',
      name: 'Linen tote',
      description: null,
      price: 250,
      stock: '3',
    };

    app.addToCart(product);
    app.addToCart(product);
    expect(app.cartItemCount()).toBe(2);
    expect(app.cartTotal()).toBe(500);

    app.addToCart({ ...product, id: 'preview', isPreview: true });
    expect(app.cartItemCount()).toBe(2);
    expect(app.pageError()).toContain('Preview items');
  });
});
