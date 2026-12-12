# Use an official lightweight Python runtime
FROM python:3.11-slim

# Prevent Python from writing .pyc files and enable unbuffered logs
ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1

WORKDIR /app

# Install dependencies first to leverage Docker layer caching
COPY requirements.txt .
RUN pip install --no-cache-dir --root-user-action=ignore --upgrade pip && \
    pip install --no-cache-dir --root-user-action=ignore -r requirements.txt

# Copy the rest of the application code (main.py, db/, etc.)
COPY . .

EXPOSE 8000

# Run migrations first, then start FastAPI with Uvicorn
CMD ["sh", "-c", "python manage.py migrate && uvicorn asgi:application --host 0.0.0.0 --port 8000"]
