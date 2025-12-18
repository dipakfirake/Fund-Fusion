# FundFusion Backend (Spring Boot, H2)

Run with `mvn spring-boot:run` (requires Maven/JDK 21 as configured in `pom.xml`). API runs on port `8081` by default.
H2 console: http://localhost:8081/h2-console

## Eclipse / Spring Tools Suite (STS) — Recommended

- Prerequisites:
	- Install Eclipse or Spring Tools (STS) that supports Java 21.
	- Install a JDK 21 on your machine and add it to Eclipse: `Window > Preferences > Java > Installed JREs`.
	- Ensure Maven (M2E) plugin is present (STS bundles it).
	- Install Lombok into Eclipse if you see annotation errors (see Troubleshooting below).

- Import project into Eclipse/STS:
	1. `File > Import... > Maven > Existing Maven Projects`.
	2. Select root folder: `fundfusion-backend/fundfusion-backend`.
 3. Click `Finish` and wait for dependency download.

- Run the application from STS/Eclipse:
	- Right-click the main class `com.fundfusion.FundFusionApplication` > `Run As > Java Application`.
	- Or run Maven goal: Right-click project > `Run As > Maven build...` and use goal `spring-boot:run`.

## VS Code (alternative)

- Install: `Java Extension Pack`, `Spring Boot Extension Pack`, and `Lombok Annotations Support`.
- Open the folder `fundfusion-backend/fundfusion-backend` in VS Code.
- Use the integrated terminal or the Spring Boot dashboard to run:

```powershell
cd "d:\AAAAAA_PGDAC\WJT\MINI PROJ\fundfusion-fullstack\fundfusion-backend\fundfusion-backend"
mvn -U clean package -DskipTests
mvn spring-boot:run
```

## Common Build/Run Commands

```powershell
# Build (skip tests for faster feedback)
cd "d:\AAAAAA_PGDAC\WJT\MINI PROJ\fundfusion-fullstack\fundfusion-backend\fundfusion-backend"
mvn -U clean package -DskipTests

# Run
mvn spring-boot:run
```

## Troubleshooting

- Lombok shows errors in Eclipse:
	- Run the Lombok installer: download `lombok.jar` and run `java -jar lombok.jar`, then point it at your Eclipse installation. Alternatively enable annotation processing: `Project > Properties > Java Compiler > Annotation Processing`.

- Java version mismatch / unsupported:
	- If Eclipse complains about Java version, install JDK 21 and set it in `Installed JREs` and `Project > Properties > Java Build Path > Libraries`.
	- As a last resort, change `<java.version>` in `pom.xml` to match your installed JDK (not recommended unless you know compatibility).

- Port conflicts:
	- If port 8081 is in use, change `server.port` in `src/main/resources/application.properties`.

- Database connection issues (MySQL):
	- By default the project uses H2 for quick local testing. To switch to MySQL, add JDBC URL/user/password in `application.properties` and ensure `mysql-connector-j` dependency is present.

## Notes

- The project `pom.xml` currently sets `spring-boot-starter-parent` to `3.3.3` and `java.version` to `21`. I will follow the stable versions present in the `pom.xml` unless you ask to upgrade.

If you want, I can now:
- Run a local Maven build here to confirm compilation (I may be blocked if JDK 21 is not available in this environment).
- Walk through installing Lombok in Eclipse step-by-step.
- Generate an Eclipse `.project`/`.classpath` if you prefer direct import without Maven (not recommended).
