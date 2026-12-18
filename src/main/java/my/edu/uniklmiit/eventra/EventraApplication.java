package my.edu.uniklmiit.eventra;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EventraApplication {
    @Bean Clock clock() { return Clock.systemUTC(); }

    public static void main(String[] args) {
        SpringApplication.run(EventraApplication.class, args);
    }
}
