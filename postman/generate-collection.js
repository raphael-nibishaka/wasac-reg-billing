const fs = require('fs');
const path = require('path');

const source = JSON.parse(
  fs.readFileSync(path.join(__dirname, 'api-endpoints-test-data.json'), 'utf8')
);

const SAVE_TOKEN_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 200 || pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.accessToken) pm.collectionVariables.set('token', json.accessToken);",
      "  if (json.refreshToken) pm.collectionVariables.set('refreshToken', json.refreshToken);",
      "  if (json.userId) pm.collectionVariables.set('userId', String(json.userId));",
      '}',
    ],
    type: 'text/javascript',
  },
};

const SAVE_CUSTOMER_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.id) pm.collectionVariables.set('customerId', String(json.id));",
      '}',
    ],
    type: 'text/javascript',
  },
};

const SAVE_METER_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.id) pm.collectionVariables.set('meterId', String(json.id));",
      '}',
    ],
    type: 'text/javascript',
  },
};

const SAVE_READING_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.id) pm.collectionVariables.set('readingId', String(json.id));",
      '}',
    ],
    type: 'text/javascript',
  },
};

const SAVE_BILL_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.id) pm.collectionVariables.set('billId', String(json.id));",
      "  if (json.billReference) pm.collectionVariables.set('billReference', json.billReference);",
      '}',
    ],
    type: 'text/javascript',
  },
};

const SAVE_PAYMENT_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.id) pm.collectionVariables.set('paymentId', String(json.id));",
      '}',
    ],
    type: 'text/javascript',
  },
};

const SAVE_TARIFF_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.id) pm.collectionVariables.set('tariffId', String(json.id));",
      '}',
    ],
    type: 'text/javascript',
  },
};

const SAVE_USER_SCRIPT = {
  listen: 'test',
  script: {
    exec: [
      'if (pm.response.code === 201) {',
      '  const json = pm.response.json();',
      "  if (json.id) pm.collectionVariables.set('userId', String(json.id));",
      '}',
    ],
    type: 'text/javascript',
  },
};

function substituteVars(text) {
  if (!text) return text;
  return text
    .replace(/\/api\/users\/\{id\}/g, '/api/users/{{userId}}')
    .replace(/\/api\/customers\/\{id\}/g, '/api/customers/{{customerId}}')
    .replace(/\/api\/customers\/profile\/\{userId\}/g, '/api/customers/profile/{{userId}}')
    .replace(/\/api\/meters\/\{id\}/g, '/api/meters/{{meterId}}')
    .replace(/\/api\/meters\/customer\/\{customerId\}/g, '/api/meters/customer/{{customerId}}')
    .replace(/\/api\/meters\/number\/\{meterNumber\}/g, '/api/meters/number/WTR-001-2026')
    .replace(/\/api\/meter-readings\/\{id\}/g, '/api/meter-readings/{{readingId}}')
    .replace(/\/api\/meter-readings\/meter\/\{meterId\}/g, '/api/meter-readings/meter/{{meterId}}')
    .replace(/\/api\/tariffs\/\{id\}/g, '/api/tariffs/{{tariffId}}')
    .replace(/\/api\/tariffs\/type\/\{meterType\}/g, '/api/tariffs/type/WATER')
    .replace(/\/api\/bills\/\{id\}/g, '/api/bills/{{billId}}')
    .replace(/\/api\/bills\/status\/\{status\}/g, '/api/bills/status/PENDING')
    .replace(/\/api\/bills\/reference\/\{reference\}/g, '/api/bills/reference/{{billReference}}')
    .replace(/\/api\/bills\/customer\/\{customerId\}/g, '/api/bills/customer/{{customerId}}')
    .replace(/\/api\/payments\/\{id\}/g, '/api/payments/{{paymentId}}')
    .replace(/\/api\/payments\/bill\/\{billId\}/g, '/api/payments/bill/{{billId}}')
    .replace(/\/api\/payments\/customer\/\{customerId\}/g, '/api/payments/customer/{{customerId}}')
    .replace(/\/api\/notifications\/\{id\}/g, '/api/notifications/{{notificationId}}')
    .replace(/\/api\/notifications\/customer\/\{customerId\}/g, '/api/notifications/customer/{{customerId}}');
}

function buildRequest(endpoint) {
  const headers = [];
  if (endpoint.method !== 'GET' && endpoint.method !== 'DELETE') {
    headers.push({ key: 'Content-Type', value: 'application/json' });
  }
  if (endpoint.auth) {
    headers.push({ key: 'Authorization', value: 'Bearer {{token}}' });
  }

  const path = substituteVars(endpoint.path);
  const url = `{{baseUrl}}${path}`;

  const request = {
    method: endpoint.method,
    header: headers,
    url,
  };

  if (endpoint.body) {
    let body = JSON.parse(JSON.stringify(endpoint.body));
    if (body.refreshToken === 'eyJhbGciOiJIUzI1NiJ9.example.refresh.token') {
      body.refreshToken = '{{refreshToken}}';
    }
    if (body.billReference === 'BILL-2026-00001') {
      body.billReference = '{{billReference}}';
    }
    if (body.customerId === 1) body.customerId = '{{customerId}}';
    if (body.meterId === 1) body.meterId = '{{meterId}}';
    if (body.readingId === 1) body.readingId = '{{readingId}}';
    if (body.userId === 2) body.userId = '{{userId}}';

    let raw = JSON.stringify(body, null, 2);
    raw = raw.replace(/"customerId": "{{customerId}}"/g, '"customerId": {{customerId}}');
    raw = raw.replace(/"meterId": "{{meterId}}"/g, '"meterId": {{meterId}}');
    raw = raw.replace(/"readingId": "{{readingId}}"/g, '"readingId": {{readingId}}');
    raw = raw.replace(/"userId": "{{userId}}"/g, '"userId": {{userId}}');

    request.body = { mode: 'raw', raw };
  }

  const item = { name: endpoint.name, request };
  const events = [];

  const name = endpoint.name.toLowerCase();
  if (name.includes('login') || name.includes('verify account') || name.includes('complete first login') || name.includes('refresh token')) {
    events.push(SAVE_TOKEN_SCRIPT);
  }
  if (name.includes('create customer')) events.push(SAVE_CUSTOMER_SCRIPT);
  if (name.includes('create meter')) events.push(SAVE_METER_SCRIPT);
  if (name.includes('capture meter reading')) events.push(SAVE_READING_SCRIPT);
  if (name.includes('generate bill')) events.push(SAVE_BILL_SCRIPT);
  if (name.includes('record payment')) events.push(SAVE_PAYMENT_SCRIPT);
  if (name.includes('create flat-rate tariff') || name.includes('create tier-based tariff')) events.push(SAVE_TARIFF_SCRIPT);
  if (name.includes('create staff') || name.includes('create finance')) events.push(SAVE_USER_SCRIPT);

  if (events.length) item.event = events;
  return item;
}

const folderNames = {
  authentication: 'Authentication',
  users: 'User Management',
  customers: 'Customers',
  meters: 'Meters',
  meterReadings: 'Meter Readings',
  tariffs: 'Tariffs',
  bills: 'Bills',
  payments: 'Payments',
  notifications: 'Notifications',
  dashboard: 'Dashboard',
};

const collection = {
  info: {
    name: 'WASAC & REG Utility Billing API',
    description:
      'Complete Postman collection for all API endpoints. Run "Login (Admin)" first to set {{token}}. IDs auto-saved from create responses.',
    schema: 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json',
  },
  variable: [
    { key: 'baseUrl', value: source.baseUrl },
    { key: 'token', value: '' },
    { key: 'refreshToken', value: '' },
    { key: 'userId', value: String(source.sampleIds.userId) },
    { key: 'customerId', value: String(source.sampleIds.customerId) },
    { key: 'meterId', value: String(source.sampleIds.meterId) },
    { key: 'readingId', value: String(source.sampleIds.readingId) },
    { key: 'billId', value: String(source.sampleIds.billId) },
    { key: 'billReference', value: source.sampleIds.billReference },
    { key: 'tariffId', value: String(source.sampleIds.tariffId) },
    { key: 'paymentId', value: String(source.sampleIds.paymentId) },
    { key: 'notificationId', value: String(source.sampleIds.notificationId) },
  ],
  item: Object.entries(source.endpoints).map(([key, endpoints]) => ({
    name: folderNames[key] || key,
    item: endpoints.map((ep) => buildRequest(ep)),
  })),
};

const outPath = path.join(__dirname, 'WASAC-REG-Billing.postman_collection.json');
fs.writeFileSync(outPath, JSON.stringify(collection, null, 2) + '\n');

const count = Object.values(source.endpoints).reduce((n, arr) => n + arr.length, 0);
console.log(`Wrote ${count} requests to ${outPath}`);
