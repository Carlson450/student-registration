# Student Registration (JavaFX + MySQL)

1. Start MySQL (XAMPP). Create the database once:
   `C:\xampp\mysql\bin\mysql.exe -u root -e "source <full path with forward slashes>/schema.sql"`
2. Open this folder (the one with pom.xml) in IntelliJ, reload Maven.
3. Run `com.chuka.registration.Launcher` (not RegistrationApp).

Connection settings (URL, user, password) are the three constants at the top of `DBConnection.java`.
XAMPP's root user has no password, so PASSWORD is an empty string.
