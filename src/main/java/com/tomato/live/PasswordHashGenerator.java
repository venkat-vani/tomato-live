import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "Tomato@2026";
        String hash = encoder.encode(password);

        System.out.println("Generated hash: " + hash);
    }
}