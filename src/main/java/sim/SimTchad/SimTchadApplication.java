package sim.SimTchad;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.*;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class SimTchadApplication {
	public static void main(String[] args) {
		SpringApplication.run(SimTchadApplication.class, args);
	}

}
