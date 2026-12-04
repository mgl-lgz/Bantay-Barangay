package cachemebaby.example.demo.account;

import java.util.List;

/** Sample credentials are activated only by the local demo profile. */
public record DemoLogins(long id, String role, String email, String password) {
    public static final List<DemoLogins> ALL =
            List.of(
                    new DemoLogins(2, "Resident", "andreibarican@demo.com", "AndreiDemo2!"),
                    new DemoLogins(3, "Resident", "glennguinoban@demo.com", "GlennDemo3!"),
                    new DemoLogins(5, "SK officer", "endreacastillo@demo.com", "EndreaDemo5!"),
                    new DemoLogins(4, "BESU coordinator", "liambuendia@demo.com", "LiamDemo4!"),
                    new DemoLogins(1, "Admin", "noahserrano@demo.com", "NoahDemo1!"));
}
