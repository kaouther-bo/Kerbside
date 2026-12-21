# Kerbside: smart waste management (Servlet + JSP + SQLite)

Requires Java 17+, Maven 3.8+, Tomcat 10.1 or 11 (Jakarta EE).

Build:  mvn clean package   ->  target/kerbside.war
Run:    deploy the WAR to Tomcat (NetBeans: Run), open http://localhost:8080/kerbside

Database: SQLite file created automatically at ~/.kerbside/kerbside.db
          (change with -Dkerbside.db=/path/to/file.db)
First account you register becomes the administrator.

Sensor API: POST /api/readings   header X-API-Key: <bin key>   body {"fill": 0-100}

Demo data script: `sqlite3 ~/.kerbside/kerbside.db < seed.sql`

Sample data: on an empty dashboard click "Load sample data" (12 bins, 10 days of readings and pickups,
placed around your browser location). Admins can delete all data from the Bins page.

AI assistant: add the key in Settings (admin), or put GEMINI_API_KEY=your-key in a file named .env next to kerbside.db (default ~/.kerbside/.env), or set the GEMINI_API_KEY environment variable.
Map tiles and road routing use public OpenStreetMap/OSRM demo servers; use your own provider in production.
