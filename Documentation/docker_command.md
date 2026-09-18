
Run this command to execute sql query inside docker terminal  { 
# docker exec -it event-platform-postgres psql -U postgres -d event_platform
And once inside the Postgres shell, you can run:
}

Run sql to verify 
# SELECT * FROM flyway_schema_history;
This will display the migration history table that Flyway maintains for your event_platform database.
