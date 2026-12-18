# Product management

Java 21 console application with PostgreSQL storage. List products, search by name,
filter by category, look up a SKU or ID, change price and stock, delete with
confirmation, count products, or add a batch in a single transaction.

## Run locally

1. Install JDK 21, Maven 3.9 and PostgreSQL. Open this folder's `pom.xml` as a Maven project in IntelliJ.
2. Create a database called `product_db`. Open that database in pgAdmin and execute
   `src/main/resources/schema.sql` in the Query Tool.
3. Set `DB_PASSWORD` in the IntelliJ run configuration for Main or in your shell.
   The defaults are `DB_USER=postgres` and `DB_URL=jdbc:postgresql://localhost:5432/product_db`.
4. Run `Main.java` or use the following command from the project directory.

```sh
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=Main
```

Run `mvn test` for the isolated H2 tests. They use PostgreSQL compatibility mode
and require no database credentials.
