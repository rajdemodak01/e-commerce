import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import {
  BusinessRequest,
  PlaceOrderRequest,
  ProviderProductRequest,
  StoreApiService,
} from './store-api.service';

describe('StoreApiService provider contracts', () => {
  let api: StoreApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(StoreApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('uses the existing business profile endpoints and request fields', async () => {
    const body: BusinessRequest = {
      businessName: 'Sunday Studio',
      description: null,
      contactEmail: 'shop@example.test',
      contactPhone: null,
      address: '12 Market Road',
      city: 'Pune',
      state: 'Maharashtra',
      pinCode: '411001',
      status: 'ACTIVE',
    };

    const read = api.businessMe();
    http.expectOne({ method: 'GET', url: '/api/provider/businesses/me' }).flush({});
    await read;

    const create = api.createBusiness(body);
    const createRequest = http.expectOne({ method: 'POST', url: '/api/provider/businesses/add' });
    expect(createRequest.request.body).toEqual(body);
    createRequest.flush({});
    await create;

    const update = api.updateBusiness(body);
    const updateRequest = http.expectOne({ method: 'POST', url: '/api/provider/businesses/set' });
    expect(updateRequest.request.body).toEqual(body);
    updateRequest.flush({});
    await update;
  });

  it('uses the existing product list, get, add, update, and delete contracts', async () => {
    const requestBody: ProviderProductRequest = {
      name: 'Linen tote',
      description: 'Everyday carry bag',
      stock: '12',
      price: 950,
      categoryId: 'category-uuid',
    };

    const list = api.providerProducts('linen', 'category-uuid', 'price', 'asc', 2);
    const listRequest = http.expectOne((request) =>
      request.method === 'GET'
      && request.url === '/api/provider/products/list'
      && request.params.get('name') === 'linen'
      && request.params.get('categoryId') === 'category-uuid'
      && request.params.get('sortBy') === 'price'
      && request.params.get('direction') === 'asc'
      && request.params.get('page') === '2'
      && request.params.get('size') === '20');
    listRequest.flush({ content: [], totalElements: 0, totalPages: 0, number: 2, size: 20 });
    await list;

    const get = api.providerProduct('product-uuid');
    http.expectOne((request) => request.method === 'GET'
      && request.url === '/api/provider/products/get'
      && request.params.get('id') === 'product-uuid').flush({});
    await get;

    const add = api.addProviderProduct(requestBody);
    const addRequest = http.expectOne({ method: 'POST', url: '/api/provider/products/add' });
    expect(addRequest.request.body).toEqual(requestBody);
    addRequest.flush({});
    await add;

    const update = api.updateProviderProduct('product-uuid', requestBody);
    const updateRequest = http.expectOne((request) => request.method === 'POST'
      && request.url === '/api/provider/products/set'
      && request.params.get('id') === 'product-uuid');
    expect(updateRequest.request.body).toEqual(requestBody);
    updateRequest.flush({});
    await update;

    const remove = api.deleteProviderProduct('product-uuid');
    const deleteRequest = http.expectOne((request) => request.method === 'POST'
      && request.url === '/api/provider/products/delete'
      && request.params.get('id') === 'product-uuid');
    expect(deleteRequest.request.body).toBeNull();
    deleteRequest.flush({ message: 'Product deleted successfully' });
    await remove;
  });

  it('uses the existing order list, details, and status update contracts', async () => {
    const list = api.providerOrders('PROCESSING', '2026-01-01T00:00', '2026-12-31T23:59', 3);
    http.expectOne((request) => request.method === 'GET'
      && request.url === '/api/provider/orders/list'
      && request.params.get('status') === 'PROCESSING'
      && request.params.get('startDate') === '2026-01-01T00:00'
      && request.params.get('endDate') === '2026-12-31T23:59'
      && request.params.get('page') === '3'
      && request.params.get('size') === '20')
      .flush({ content: [], totalElements: 0, totalPages: 0, number: 3, size: 20 });
    await list;

    const details = api.providerOrder('order-uuid');
    http.expectOne((request) => request.method === 'GET'
      && request.url === '/api/provider/orders/get'
      && request.params.get('id') === 'order-uuid').flush({});
    await details;

    const update = api.updateProviderOrderStatus('order-uuid', 'SHIPPED');
    const updateRequest = http.expectOne((request) => request.method === 'POST'
      && request.url === '/api/provider/orders/set'
      && request.params.get('id') === 'order-uuid');
    expect(updateRequest.request.body).toEqual({ status: 'SHIPPED' });
    updateRequest.flush({});
    await update;
  });

  it('submits checkout to the authenticated consumer order endpoint', async () => {
    const body: PlaceOrderRequest = {
      addressId: 'address-uuid',
      items: [{ productId: 'product-uuid', quantity: 2 }],
    };
    const placement = api.placeConsumerOrder(body);
    const request = http.expectOne({ method: 'POST', url: '/api/consumer/orders' });
    expect(request.request.body).toEqual(body);
    request.flush({ orders: [] });
    await placement;
  });
});
