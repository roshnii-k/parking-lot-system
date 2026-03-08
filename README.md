Parking Lot Management System
=================================

This is a simple Java Swing application for managing a parking lot.

Connecting to a SQL database
----------------------------

This project includes a minimal JDBC helper (`src/DBConnection.java`) and optional database persistence in `src/ParkingLotDataManager.java`.

By default the project uses SQLite with a local file `parking_lot.db`. To enable database use:

1. Download a JDBC driver jar. For SQLite, get `sqlite-jdbc-<version>.jar` from https://github.com/xerial/sqlite-jdbc/releases.
2. Place the jar in the project root (next to `compile.bat`).
3. Edit `db.properties` if you need a different URL or credentials. For SQLite the default `db.properties` already contains:

   url=jdbc:sqlite:parking_lot.db

4. Compile and run with the driver on the classpath. Example (PowerShell):

   javac -cp .;sqlite-jdbc-<version>.jar -d bin src\\*.java
   java -cp bin;sqlite-jdbc-<version>.jar TestDBConnection

5. To enable DB persistence in the app, open `src/ParkingLotDataManager.java` and set `USE_DATABASE = true`.

Notes:
- For MySQL or PostgreSQL, change `db.properties` to the appropriate `driver`, `url`, `user`, and `password` and add the corresponding connector jar to the classpath.
- The current implementation doesn't set vehicle entry timestamps when loading from the DB because `Vehicle` lacks a setter for `entryTime`; add a setter if you need faithful restoration of entry times.
