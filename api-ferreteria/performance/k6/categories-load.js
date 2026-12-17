import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const TOKEN = __ENV.K6_TOKEN;

// Contabiliza las respuestas según su código HTTP.
const statusCounter = new Counter('http_status_count');

// Evita imprimir repetidamente el mismo tipo de error
// dentro de cada usuario virtual.
const reportedErrors = {};

if (!TOKEN) {
    throw new Error('Debes proporcionar el token K6_TOKEN.');
}

export const options = {
    scenarios: {
        category_load: {
            executor: 'constant-vus',
            vus: Number(__ENV.VUS || 5),
            duration: __ENV.DURATION || '2m'
        }
    },

    thresholds: {
        http_req_duration: [
            'p(95)<3000'
        ],

        http_req_failed: [
            'rate<0.01'
        ],

        checks: [
            'rate>0.99'
        ]
    }
};

export default function () {

    const response = http.get(
        `${BASE_URL}/api/categories`,
        {
            headers: {
                Authorization: `Bearer ${TOKEN}`,
                Accept: 'application/json'
            },
            tags: {
                name: 'GET /api/categories'
            }
        }
    );

    const status = response.status === 0
        ? 'NO_RESPONSE'
        : String(response.status);

    const contentType = String(
        response.headers['Content-Type'] ||
        response.headers['content-type'] ||
        ''
    );

    const isJson = contentType
        .toLowerCase()
        .includes('application/json');

    // Registrar todas las respuestas, incluidas las exitosas.
    statusCounter.add(1, {
        status: status
    });

    // Mostrar una muestra cuando aparezca una respuesta incorrecta.
    const errorKey = `${status}_${isJson ? 'JSON' : 'NO_JSON'}`;

    if ((response.status !== 200 || !isJson) && !reportedErrors[errorKey]) {

        reportedErrors[errorKey] = true;

        const bodySample = response.body
            ? String(response.body).substring(0, 300)
            : '(sin cuerpo)';

        const transportError = response.error
            ? String(response.error)
            : 'ninguno';

        console.error(
            `ERROR DETECTADO | HTTP: ${status} | ` +
            `CONTENT TYPE: ${contentType || '(no disponible)'} | ` +
            `TRANSPORT ERROR: ${transportError} | ` +
            `RESPUESTA: ${bodySample}`
        );
    }

    check(response, {

        'Respuesta HTTP 200': (r) => r.status === 200,

        'Respuesta JSON': () =>
            isJson

    });

    sleep(1);
}
