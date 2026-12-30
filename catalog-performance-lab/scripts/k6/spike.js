import http from 'k6/http';
import { check } from 'k6';
import exec from 'k6/execution';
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

function stagesFor(normalRate, peakRate) {
    return [
        { target: normalRate, duration: '60s' },
        { target: peakRate, duration: '1s' },
        { target: peakRate, duration: '29s' },
        { target: normalRate, duration: '1s' },
        { target: normalRate, duration: '89s' },
    ];
}

const phaseThresholds = {};
for (const phase of ['baseline', 'spike', 'recovery']) {
    phaseThresholds[`http_req_duration{phase:${phase}}`] = ['p(95)<50', 'p(99)<100'];
    phaseThresholds[`http_req_failed{phase:${phase}}`] = ['rate<0.01'];
    phaseThresholds[`checks{phase:${phase}}`] = ['rate>0.99'];
}

export const options = {
    scenarios: {
        product_by_id: {
            executor: 'ramping-arrival-rate',
            exec: 'productById',
            startRate: 700,
            timeUnit: '1s',
            stages: stagesFor(700, 3500),
            preAllocatedVUs: 350,
            maxVUs: 700,
        },
        products_by_category: {
            executor: 'ramping-arrival-rate',
            exec: 'productsByCategory',
            startRate: 300,
            timeUnit: '1s',
            stages: stagesFor(300, 1500),
            preAllocatedVUs: 150,
            maxVUs: 300,
        },
    },
    thresholds: {
        http_req_failed: [{ threshold: 'rate<0.10', abortOnFail: true, delayAbortEval: '30s' }],
        dropped_iterations: ['count==0'],
        ...phaseThresholds,
    },
    summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
};

function currentPhase() {
    const elapsedSeconds = exec.instance.currentTestRunDuration / 1000;
    if (elapsedSeconds < 60) return 'baseline';
    if (elapsedSeconds < 91) return 'spike';
    return 'recovery';
}

export function productById() {
    const id = productIds[Math.floor(Math.random() * productIds.length)];
    const tags = { name: '/catalog/{id}', endpoint: 'product', phase: currentPhase() };
    const response = http.get(`${baseUrl}/catalog/${id}`, { tags });

    check(response, {
        'product: status 200 and requested ID returned': (res) => {
            if (res.status !== 200) return false;
            try {
                return String(res.json('id')) === id;
            } catch (error) {
                return false;
            }
        },
    }, tags);
}

export function productsByCategory() {
    const number = Math.floor(Math.random() * 100) + 1;
    const slug = `k6-category-${String(number).padStart(3, '0')}`;
    const tags = { name: '/catalog', endpoint: 'category', phase: currentPhase() };
    const response = http.get(`${baseUrl}/catalog?category=${slug}&page=0&size=20`, { tags });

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
    }, tags);
}
