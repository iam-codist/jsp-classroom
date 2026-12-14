#!/bin/sh
mysql "$@" < "$(dirname "$0")/WEB-INF/seed.sql"
