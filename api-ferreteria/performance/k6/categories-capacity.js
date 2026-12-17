import http from 'k6/http';
import { check, sleep } from 'k6';
import exec from 'k6/execution';
import { Gauge } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const TOKEN = __ENV.K6_TOKEN;

// Niveles progresivos de usuarios virtuales.
const LOAD_LEVELS = [160, 180, 200, 220, 240, 260];

// Métrica para registrar los VUs activos observados.
const activeVUs = new Gauge('active_vus_observed');

if (!TOKEN) {
    throw new Error('Debes proporcionar el token K6_TOKEN.');
}

// Construir las etapas: 15 segundos de incremento
// y 25 segundos manteniendo cada nivel.
const stages = [];

for (const level of LOAD_LEVELS) {
    stages.push({ duration: '15s', target: level });
    stages.push({ duration: '25s', target: level });
}

// Crear umbrales independientes para cada nivel.
const thresholds = {};

for (const level of LOAD_LEVELS) {
    const tag = `{load_level:${level}}`;

    thresholds[`http_req_duration${tag}`] = [
        {
            threshold: 'p(95)<3000',
            abortOnFail: true,
            delayAbortEval: '10s'
        }
    ];

    thresholds[`http_req_failed${tag}`] = [
        {
            threshold: 'rate<0.01',
            abortOnFail: true,
            delayAbortEval: '10s'
        }
    ];

    thresholds[`checks${tag}`] = [
        {
            threshold: 'rate>0.99',
            abortOnFail: true,
            delayAbortEval: '10s'
        }
    ];
}

export const options = {
    scenarios: {
        capacity_test: {
            executor: 'ramping-vus',
            startVUs: 0,
            stages,
            gracefulRampDown: '10s',
            gracefulStop: '10s'
        }
    },
    thresholds
};

let lastPrintedLevel = 0;

export default function () {
    // Cada nivel ocupa 40 segundos:
    // 15 segundos de rampa + 25 segundos de mantenimiento.
    const elapsedSeconds =
        exec.instance.currentTestRunDuration / 1000;

    const levelIndex = Math.min(
        Math.floor(elapsedSeconds / 40),
        LOAD_LEVELS.length - 1
    );

    const loadLevel = LOAD_LEVELS[levelIndex];
    const levelTag = String(loadLevel);

    if (
        exec.vu.idInInstance === 1 &&
        lastPrintedLevel !== loadLevel
    ) {
        console.log(
            `[CAPACIDAD] Iniciando nivel de ${loadLevel} VUs`
        );
        lastPrintedLevel = loadLevel;
    }

    const tags = {
        name: 'GET /api/categories',
        load_level: levelTag
    };

    activeVUs.add(exec.instance.vusActive, {
        load_level: levelTag
    });

    const response = http.get(
        `${BASE_URL}/api/categories`,
        {
            headers: {
                Authorization: `Bearer ${TOKEN}`,
                Accept: 'application/json'
            },
            tags,
            timeout: '10s'
        }
    );

    // Un HTTP 401 significa que debemos revisar el token,
    // no que hayamos encontrado el límite de capacidad.
    if (response.status === 401) {
        console.error(
            'HTTP 401: token de Keycloak inválido o expirado.'
        );

        exec.test.abort(
            'Prueba detenida por error de autenticación HTTP 401.'
        );
    }

    check(
        response,
        {
            'Respuesta HTTP 200': (r) => r.status === 200,
            'Respuesta JSON': (r) =>
                String(r.headers['Content-Type'] || '')
                    .includes('application/json')
        },
        { load_level: levelTag }
    );

    sleep(1);
}
