@rem Pass MySQL client options when calling the script, for example -u root -p.
@rem Resolve seed.sql from the folder containing this batch file.
@rem The MySQL client runs seed.sql to create the schema and add the classroom demo rows.
@mysql %* < "%~dp0WEB-INF\seed.sql"
