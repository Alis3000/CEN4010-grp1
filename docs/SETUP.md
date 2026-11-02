# Geek Text — Spring Boot Starter

Shared starting project for the Geek Text API. Each teammate implements
their assigned feature in their own branch.

## Requirements

- Java 21
- IntelliJ IDEA or another Java IDE
- Access to the team's running Aiven MySQL service

The Maven wrapper is included; a separate Maven installation is not required.

## Database configuration

Open the project using pom.xml and allow Maven to load.

In IntelliJ, open Run → Edit Configurations → GeekTextApplication.
Add these environment variables using your own database account:

| Variable | Value |
|---|---|
| DB_URL | jdbc:mysql://HOST:PORT/geek_text?sslMode=VERIFY_IDENTITY |
| DB_USERNAME | Your assigned Aiven database username |
| DB_PASSWORD | Your assigned database password |
| DB_TRUSTSTORE_URL | file:/C:/path/to/geektext-truststore.p12 |
| DB_TRUSTSTORE_PASSWORD | Your truststore password |

Replace HOST and PORT with the current values from Aiven.
Do not include quotation marks in the environment variable values.

## Create your local truststore

Download the service's CA certificate from Aiven as ca.pem.

In a terminal with Java 21 available, run this command after replacing
the example paths with your own:

```powershell
keytool -importcert -alias aiven-ca -file "C:\path\to\ca.pem" -keystore "C:\path\to\geektext-truststore.p12" -storetype PKCS12
```

Choose a truststore password and confirm the certificate when prompted.
Use that password for DB_TRUSTSTORE_PASSWORD.

The truststore password is separate from your database account password.

## Run the application

Run com.geektext.GeekTextApplication.

The application uses http://localhost:8081.
The starter does not yet contain feature endpoints, so opening the
root address may display a 404 page.

Application startup alone does not confirm a successful database connection.

## Shared database rules

- Use your own assigned database account.
- The Aiven service must be running.
- Do not rerun schema.sql or sample-data.sql on the populated shared database.
- Automatic SQL initialization is disabled in application.properties.
- Coordinate schema changes with the team before applying them.
- Never commit passwords, local run configurations, or truststore files.

## Team development

Create a feature branch from the latest main branch.
Implement your assigned feature, test it, and open a pull request.
Keep shared configuration changes coordinated with the team.
