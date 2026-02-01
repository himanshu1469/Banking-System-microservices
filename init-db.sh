#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE customer_db;
    CREATE DATABASE account_db;
    CREATE DATABASE transaction_db;
    
    GRANT ALL PRIVILEGES ON DATABASE customer_db TO postgres;
    GRANT ALL PRIVILEGES ON DATABASE account_db TO postgres;
    GRANT ALL PRIVILEGES ON DATABASE transaction_db TO postgres;
EOSQL 