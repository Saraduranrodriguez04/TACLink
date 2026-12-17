# Backend (pendiente)

Aquí irá el backend del TFG (Paso 4 de la guía):

```
backend/
├── main.py            Rutas FastAPI
├── db_ia.py           SQLAlchemy -> BD relacional de IA (PostgreSQL/Supabase)
├── db_firebase.py     firebase-admin -> Firestore y Storage
├── ia/                Harness, agentes, skills y prompts
│   └── skills/
└── procesado/         Pipeline de imágenes TAC
```

Endpoints previstos: `POST /solicitudes/{id}/analizar`, `GET /analisis/{id}`,
`POST /analisis/{id}/revision`, `GET /metricas/ia`.
