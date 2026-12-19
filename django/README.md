# Django Todo App
A server-rendered todo application built with Django. It lets users create, view, edit, and delete tasks. Each task has details, a category, a status, and creation and update timestamps.

## Project scope
- Django function-based views and a `Todo` model
- HTML templates styled with Bootstrap
- SQLite for local development and Django tests
- MySQL for production deployments

The Django project is in this directory; the repository also contains separate Django REST Framework and FastAPI projects.

## Set up locally
From this directory, create and activate a virtual environment, then install the dependencies:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
```

Create a `.env` file based on `.env.example`. Set a private `SECRET_KEY` and `DEBUG=True` for local development. With debug enabled, the app uses SQLite and does not require the database connection values.

Apply migrations and start the development server:
```bash
python manage.py migrate
python manage.py runserver
```

## Tests
Run the Django app tests with verbose test names:
```bash
python manage.py test main --verbosity 2
```

## Production database
When `DEBUG=False`, the settings use MySQL. Configure `DB_NAME`, `DB_HOST`, `DB_USER`, `DB_PORT`, and `DB_PASS` in the environment, along with a production `SECRET_KEY`.
