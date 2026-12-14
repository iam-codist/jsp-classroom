#!/bin/sh
# Pass MySQL client options after the script name, such as -u root -p.
# Locate seed.sql beside the script's project files and feed it to the MySQL client.
mysql "$@" < "$(dirname "$0")/WEB-INF/seed.sql"
