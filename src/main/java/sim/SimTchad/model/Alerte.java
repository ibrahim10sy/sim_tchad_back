package sim.SimTchad.model;

import jakarta.persistence.Column;
import lombok.Data;


@Data
public class Alerte {


    private String id;

    @Column(nullable = true)
    private String sujet;

    @Column(nullable = true)
    private String email;

    @Column(length = 2000, nullable = false)
    private String message;

    private String dateAjout;

    // Constructeur par défaut
    public Alerte() {
    }

    public Alerte(String email, String message, String sujet){
     this.email = email;
     this.message = message;
     this.sujet = sujet;
    }

  public Alerte(String email, String message){

    this.email = email;
    this.message = message;

  }

}

