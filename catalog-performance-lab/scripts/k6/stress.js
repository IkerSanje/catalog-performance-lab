import http from 'k6/http';
import { check } from 'k6';
import exec from 'k6/execution';
import { SharedArray } from 'k6/data';

const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
const stepRate = Number(__ENV.STEP_RATE || 1000);
const steps = Number(__ENV.STEPS || 5);
const productShare = 0.7;
const rampSeconds = 10;
const holdSeconds = 50;
const stepSeconds = rampSeconds + holdSeconds;
const recoveryRampSeconds = 30;
const recoveryHoldSeconds = 60;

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

// Each step: ramp for 10 s, then hold for 50 s. Afterwards, drop back to the
// first step to check whether the service recovers.
function stagesFor(share) {
    const stages = [];
    for (let step = 1; step <= steps; step++) {
        const target = Math.round(stepRate * step * share);
        stages.push({ target, duration: `${rampSeconds}s` });
        stages.push({ target, duration: `${holdSeconds}s` });
    }
    const recoveryTarget = Math.round(stepRate * share);
    stages.push({ target: recoveryTarget, duration: `${recoveryRampSeconds}s` });
    stages.push({ target: recoveryTarget, duration: `${recoveryHoldSeconds}s` });
    return stages;
}

const stepNames = Array.from({ length: steps }, (_, i) => String(stepRate * (i + 1)));

const perStepThresholds = {};
for (const name of [...stepNames, 'recovery']) {
    perStepThresholds[`http_req_duration{step:${name}}`] = ['p(95)<50', 'p(99)<100'];
    perStepThresholds[`http_req_failed{step:${name}}`] = ['rate<0.01'];
}

export const options = {
    scenarios: {
        product_by_id: {
            executor: 'ramping-arrival-rate',
            exec: 'productById',
            startRate: 0,
            timeUnit: '1s',
            stages: stagesFor(productShare),
            preAllocatedVUs: 100,
            maxVUs: Number(__ENV.PRODUCT_MAX_VUS || 700),
        },
        products_by_category: {
            executor: 'ramping-arrival-rate',
            exec: 'productsByCategory',
            startRate: 0,
            timeUnit: '1s',
            stages: stagesFor(1 - productShare),
            preAllocatedVUs: 50,
            maxVUs: Number(__ENV.CATEGORY_MAX_VUS || 300),
        },
    },
    // The goal is to find the breaking point, so per-step thresholds are
    // informative. Only a high global error rate stops the test early.
    thresholds: {
        http_req_failed: [{ threshold: 'rate<0.10', abortOnFail: true, delayAbortEval: '30s' }],
        ...perStepThresholds,
    },
    summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
};

function currentStep() {
    const elapsedSeconds = exec.instance.currentTestRunDuration / 1000;
    const step = Math.floor(elapsedSeconds / stepSeconds);
    return step < steps ? stepNames[step] : 'recovery';
}

export function productById() {
    const id = productIds[Math.floor(Math.random() * productIds.length)];
    const response = http.get(`${baseUrl}/catalog/${id}`, {
        tags: { name: '/catalog/{id}', endpoint: 'product', step: currentStep() },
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
        tags: { name: '/catalog', endpoint: 'category', step: currentStep() },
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
