import http from 'k6/http';
import { check } from 'k6';
import { SharedArray } from 'k6/data';

const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
const productIds = new SharedArray('product IDs', () => {
    const ids = open(__ENV.PRODUCT_IDS_FILE || './product-ids.txt')
        .split(/\r?\n/)
        .map((id) => id.trim())
        .filter((id) => id !== '');

    if (ids.length === 0 || ids.some((id) => !/^[1-9]\d*$/.test(id))) {
        throw new Error('The product IDs file must contain one positive ID per line.');
    }

    return ids;
});

export const options = {
    scenarios: {
        product_by_id: {
            executor: 'constant-arrival-rate',
            exec: 'productById',
            rate: Number(__ENV.PRODUCT_RATE || 700),
            timeUnit: '1s',
            duration: __ENV.DURATION || '300s',
            preAllocatedVUs: 50,
            maxVUs: 200,
        },
        products_by_category: {
            executor: 'constant-arrival-rate',
            exec: 'productsByCategory',
            rate: Number(__ENV.CATEGORY_RATE || 300),
            timeUnit: '1s',
            duration: __ENV.DURATION || '300s',
            preAllocatedVUs: 30,
            maxVUs: 100,
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<50', 'p(99)<100'],
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
        dropped_iterations: ['count==0'],
    },
    summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
};

export function productById() {
    const id = productIds[Math.floor(Math.random() * productIds.length)];
    const response = http.get(`${baseUrl}/catalog/${id}`, {
        tags: { name: '/catalog/{id}', endpoint: 'product' },
    });

    check(response, {
        'product: status 200 and requested ID returned': (res) => {
            if (res.status !== 200) return false;
            try {
                return String(res.json('id')) === id;
            } catch (error) {
                return false;
            }
        },
    });
}

export function productsByCategory() {
    const number = Math.floor(Math.random() * 100) + 1;
    const slug = `k6-category-${String(number).padStart(3, '0')}`;
    const response = http.get(`${baseUrl}/catalog?category=${slug}&page=0&size=20`, {
        tags: { name: '/catalog', endpoint: 'category' },
    });

    check(response, {
        'category: status 200 and 20 products returned': (res) => {
            if (res.status !== 200) return false;
            try {
                const products = res.json();
                return Array.isArray(products) && products.length === 20;
            } catch (error) {
                return false;
            }
        },
    });
}
