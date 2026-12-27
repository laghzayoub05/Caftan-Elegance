"""Connexion à la base. MySQL si DATABASE_URL est défini, sinon SQLite (essais rapides)."""
import os
from sqlalchemy import create_engine, event
from sqlalchemy.orm import declarative_base, sessionmaker

DATABASE_URL = os.getenv("DATABASE_URL", "sqlite:///./caftan.db")
EST_SQLITE = DATABASE_URL.startswith("sqlite")

engine = create_engine(
    DATABASE_URL,
    connect_args={"check_same_thread": False, "timeout": 30} if EST_SQLITE else {},
    pool_pre_ping=True,
    # READ COMMITTED : après un verrou, on relit les réservations validées entre-temps.
    **({} if EST_SQLITE else {"isolation_level": "READ COMMITTED"}),
)

if EST_SQLITE:
    # SQLite ignore SELECT ... FOR UPDATE : on prend le verrou d'écriture dès le BEGIN.
    @event.listens_for(engine, "connect")
    def _connect(conn, _):
        conn.isolation_level = None
        conn.execute("PRAGMA foreign_keys=ON")

    @event.listens_for(engine, "begin")
    def _begin(conn):
        conn.exec_driver_sql("BEGIN IMMEDIATE")

SessionLocal = sessionmaker(bind=engine, expire_on_commit=False)
Base = declarative_base()
