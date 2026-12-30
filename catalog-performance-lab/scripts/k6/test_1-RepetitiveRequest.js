import http from 'k6/http';
import { check } from 'k6';

// Cambia la ruta aquí o pásala al ejecutar con -e URL=...
const URL = __ENV.URL || 'http://localhost:8080/catalog/1';

export const options = {
  vus: Number(__ENV.VUS || 1),                // usuarios virtuales a la vez
  iterations: Number(__ENV.ITERATIONS || 50), // peticiones totales, repartidas entre los VUs
  thresholds: {
    http_req_duration: ['p(95)<100'], // el 95 % por debajo de 100 ms
    http_req_failed: ['rate<0.01'],   // menos del 1 % de fallos
  },
};

// Cada iteración hace una petición a la misma URL
export default function () {
  const res = http.get(URL);

  check(res, {
    'status 200': (r) => r.status === 200,
  });
}