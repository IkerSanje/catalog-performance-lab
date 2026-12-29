import http from 'k6/http';
import { check } from 'k6';

export default function () {
    const id = Math.floor(Math.random() * 100000) + 1;

    // const res = http.get(`http://localhost:8080/catalog?category=k6-category-099&page=0&size=20`);
    const res = http.get(`http://localhost:8080/catalog/${id}`);

    check(res, {
        'status es 200': (r) => r.status === 200,
    });
}