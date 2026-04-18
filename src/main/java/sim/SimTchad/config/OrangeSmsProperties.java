package sim.SimTchad.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "orange.sms")
@Getter 
@Setter
public class OrangeSmsProperties {
    private String username;
    private String password;
    private String authUrl;
    private String sendUrl;
    /** délai en ms entre deux refresh forcés */
    private long tokenRefreshDelay = 3_300_000;
}