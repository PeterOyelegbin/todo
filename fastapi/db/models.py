from sqlalchemy import Column, Integer, String, Text, Boolean, Uuid
import uuid
from .db_config import Base


# create database model
class Item(Base):
    __tablename__ = 'items'
    id = Column(Uuid(as_uuid=True), primary_key=True, default=uuid.uuid4)
    task = Column(String(256))
    description = Column(Text, nullable=True)
    done = Column(Boolean, default=False)
