from sqlalchemy import create_engine
from sqlalchemy.orm import declarative_base, sessionmaker
from decouple import config

DEBUG = config("DEBUG", default=False, cast=bool)

# create database engine
if DEBUG:
    DATABASE_URL = "sqlite:///./todo.db"
    engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False}, future=True)
else:
    DATABASE_URL = config("DATABASE_URL")
    engine = create_engine(DATABASE_URL, future=True)

Base = declarative_base()

SessionLocal = sessionmaker(bind=engine, expire_on_commit=False, future=True)

# create function to get session
def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
