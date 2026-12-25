# Todo API
A RESTful todo application built with Django and Django REST Framework (DRF). The project demonstrates Django models, ORM queries, DRF serialization, API routing, database configuration, API documentation, containerization, and automated testing/deployment.

## Scope
The API provides basic todo-management operations:
- Create, read, update, and delete todo items.
- Assign each todo a category and completion status.
- Store task details and automatic creation/update timestamps.
- List todos in descending creation-date order.
- Access interactive API documentation and an OpenAPI schema.
- Use SQLite for local development and a CockroachDB-compatible PostgreSQL connection for production.

## Todo model
| Field | Type | Default | Rules |
| --- | --- | --- | --- |
| `id` | Integer | Generated | Primary key |
| `task` | String | Required | Maximum 225 characters |
| `details` | String | Required | Text field |
| `category` | String | `None` | `None`, `Work`, `Personal`, `Family affair`, or `Study` |
| `status` | String | `Pending` | `Pending` or `Done` |
| `created_on` | Date and time | Generated | Set when a todo is created |
| `updated_on` | Date and time | Generated | Updated whenever a todo is saved |

## API endpoints
The API is available below the `/api/v1/` prefix.
| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/todos/` | List todos |
| `POST` | `/api/v1/todos/` | Create a todo |
| `GET` | `/api/v1/todos/{id}/` | Retrieve a todo |
| `PUT` | `/api/v1/todos/{id}/` | Replace a todo |
| `PATCH` | `/api/v1/todos/{id}/` | Partially update a todo |
| `DELETE` | `/api/v1/todos/{id}/` | Delete a todo |

Example create request:
```json
{
  "task": "Write project documentation",
  "details": "Document the Todo API scope and setup",
  "category": "Work",
  "status": "Pending"
}
```

## Documentation
When the development server is running:
- Swagger UI: `http://127.0.0.1:8000/docs/`
- ReDoc: `http://127.0.0.1:8000/redoc/`
- OpenAPI schema: `http://127.0.0.1:8000/schema/`
- Django admin: `http://127.0.0.1:8000/admin/`

## Local setup
Python 3.11 or newer is recommended.
```bash
cd drf

python3 -m venv venv

source venv/bin/activate

pip install --upgrade pip

pip install -r requirements.txt

python manage.py migrate

python manage.py runserver
```

The server starts at `http://127.0.0.1:8000/`. With `DEBUG=True`, Django uses `db.sqlite3`; no database credentials are required.

## Environment configuration
The project uses `python-decouple` for environment variables.
| Variable | Required | Purpose |
| --- | --- | --- |
| `SECRET_KEY` | Production | Django secret key |
| `DEBUG` | No | Enables SQLite when `True`; defaults to `True` |
| `DB_USER` | Production | Database user |
| `DB_NAME` | Production | Database name |
| `DB_PASS` | Production | Database password |
| `DB_HOST` | Production | Database host |
| `DB_PORT` | Production | Database port |

Production configuration uses the `django-cockroachdb` database backend. Review database and host settings before deploying.

## Testing
The Django test suite is located in `main/tests.py`.
```bash
cd drf
python manage.py test main --verbosity 3
```

## Docker
Build and run the image from the project directory:
```bash
cd drf

docker build -t todo-drf .

docker run --rm -p 8000:8000 --env DEBUG=True todo-drf
```

The image is based on Python 3.11, installs the project dependencies, runs as a non-root user, and exposes port 8000.

## CI/CD
`jenkinsfile` defines a Jenkins pipeline that:
- Creates a virtual environment and installs dependencies.
- Runs the `main` Django tests.
- Builds and publishes a Docker image for `main` and `staging` branches.
- Deploys the resulting image tag to the production or staging environment.
