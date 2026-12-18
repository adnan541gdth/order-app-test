import { test, expect } from '@playwright/test';

// Student: replace the text below with your student number
const STUDENT_ID = '202310816';

test.describe(`Orders API [${STUDENT_ID}]`, () => {

  test('valid request returns 201 with id, status and total', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: 'C-1', quantity: 2, unitPrice: 30 },
    });

    expect(response.status()).toBe(201);

    const body = await response.json();
    expect(typeof body.id).toBe('string');
    expect(body.id.length).toBeGreaterThan(0);
    expect(body.status).toBe('PAID');
    expect(typeof body.total).toBe('number');
  });

  const totalCases = [
    { name: 'no discount below 100',        quantity: 2, unitPrice: 30,  expected: 60 },
    { name: 'no discount at exactly 100',   quantity: 2, unitPrice: 50,  expected: 100 },
    { name: 'discount just above 100',      quantity: 1, unitPrice: 101, expected: 90.9 },
    { name: 'discount on a larger order',   quantity: 4, unitPrice: 30,  expected: 108 },
  ];

  for (const c of totalCases) {
    test(`total is correct: ${c.name}`, async ({ request }) => {
      const response = await request.post('/api/orders', {
        data: { customerId: 'C-1', quantity: c.quantity, unitPrice: c.unitPrice },
      });

      expect(response.status()).toBe(201);
      const body = await response.json();
      expect(body.total).toBeCloseTo(c.expected, 2);
    });
  }

  test('empty customer id returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: '', quantity: 1, unitPrice: 10 },
    });

    expect(response.status()).toBe(400);
    expect(await response.text()).toContain('Customer id is required');
  });

  test('quantity of zero returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: 'C-1', quantity: 0, unitPrice: 30 },
    });

    expect(response.status()).toBe(400);
    expect(await response.text()).toContain('Quantity must be positive');
  });

  test('unknown order id returns 404', async ({ request }) => {
    const response = await request.get('/api/orders/does-not-exist');
    expect(response.status()).toBe(404);
  });

  test('created order can be read back with GET', async ({ request }) => {
    const created = await request.post('/api/orders', {
      data: { customerId: 'C-7', quantity: 3, unitPrice: 20 },
    });
    expect(created.status()).toBe(201);
    const order = await created.json();

    const read = await request.get(`/api/orders/${order.id}`);
    expect(read.status()).toBe(200);

    const body = await read.json();
    expect(body.id).toBe(order.id);
    expect(body.customerId).toBe('C-7');
    expect(body.quantity).toBe(3);
    expect(body.total).toBeCloseTo(60, 2);
    expect(body.status).toBe('PAID');
  });
});
