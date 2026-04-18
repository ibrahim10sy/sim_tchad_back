package sim.SimTchad.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SmsRequest(
        @NotEmpty String campaignTitle,
        @NotEmpty String projectName,
        @NotEmpty String messageContent,
        @NotEmpty List<String> recipients) {

}