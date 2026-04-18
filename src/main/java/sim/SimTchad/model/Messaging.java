package sim.SimTchad.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.*;

@Data
public class Messaging {

    private String id;

    private String campaignTitle;

    private String messageContent;

    private String projectName;

    private List<String> recipients;
}
