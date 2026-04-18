package sim.SimTchad.service;

import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;

import sim.SimTchad.config.GreenApiConfig;

@Service
public class SendMessage {
    
    @Autowired
    GreenApiConfig greenApiConfig;
    

    
public String sendMessages(String numero, String msg) throws Exception {
    String apiKey = greenApiConfig.getApiId();
    String apiToken = greenApiConfig.getApiToken();

    var restTemplate = new RestTemplate();
    var requestUrl = new StringBuilder();
    requestUrl
            .append("https://api.greenapi.com")
            .append("/waInstance")
            .append(apiKey)
            .append("/sendMessage/")
            .append(apiToken);

    var headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // Utiliser une structure de données, comme une Map, pour stocker les valeurs dynamiques
    Map<String, String> requestBody = new HashMap<>();
    requestBody.put("chatId", numero + "@c.us");
    requestBody.put("message", msg);

    // Convertir la structure de données en JSON
    var jsonBody = new ObjectMapper().writeValueAsString(requestBody);

    var requestEntity = new HttpEntity<>(jsonBody, headers);

    var response = restTemplate.exchange(requestUrl.toString(), HttpMethod.POST, requestEntity, String.class);

    if (response.getStatusCode() == HttpStatus.OK) {
    try{
    
    }catch(Exception e){
        throw new Exception("Erreur lors de l'enregistrement");
        }
    } else {
        // Si le statut n'est pas 200, vous pouvez imprimer le statut et le corps de la réponse pour le débogage.
        System.out.println("Échec de l'envoi du message. Statut : " + response.getStatusCode());
        System.out.println("Réponse du serveur : " + response.getBody());
        // Ajoutez ici le code pour effectuer une autre opération en cas d'échec.
    }

    return "Message envoyé avec succès";
}

public String sendFile(String numero, byte[] fileBytes, String filename, String msg) throws Exception {
    String apiKey = greenApiConfig.getApiId();
    String apiToken = greenApiConfig.getApiToken();

    URI requestUri = UriComponentsBuilder
            .fromUriString("https://7103.media.greenapi.com")
            .pathSegment("waInstance" + apiKey, "sendFileByUpload", apiToken)
            .build()
            .toUri();

    var headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);

    var body = new LinkedMultiValueMap<String, Object>();
    body.add("chatId", numero + "@c.us");
    body.add("file", new ByteArrayResource(fileBytes) {
        @Override
        public String getFilename() {
            return filename;
        }
    });
    body.add("caption", msg);

    var requestEntity = new HttpEntity<>(body, headers);
    var restTemplate = new RestTemplate();

    ResponseEntity<String> response = restTemplate.exchange(requestUri, HttpMethod.POST, requestEntity, String.class);

    if (response.getStatusCode() == HttpStatus.OK) {
        return "Message envoyé avec succès";
    } else {
        throw new Exception("Échec de l'envoi du fichier. Statut : " + response.getStatusCode() +
                            "\nRéponse du serveur : " + response.getBody());
    }
}

public String sendFileToGroup(String numero, byte[] fileBytes, String filename, String msg) throws Exception {
    String apiKey = greenApiConfig.getApiId();
    String apiToken = greenApiConfig.getApiToken();

    URI requestUri = UriComponentsBuilder
            .fromUriString("https://7103.media.greenapi.com")
            .pathSegment("waInstance" + apiKey, "sendFileByUpload", apiToken)
            .build()
            .toUri();

    var headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);

    var body = new LinkedMultiValueMap<String, Object>();
    body.add("chatId", numero);
    // body.add("chatId", numero + "@g.us");
    body.add("file", new ByteArrayResource(fileBytes) {
        @Override
        public String getFilename() {
            return filename;
        }
    });
    body.add("caption", msg);

    var requestEntity = new HttpEntity<>(body, headers);
    var restTemplate = new RestTemplate();

    ResponseEntity<String> response = restTemplate.exchange(requestUri, HttpMethod.POST, requestEntity, String.class);

    if (response.getStatusCode() == HttpStatus.OK) {
        return "Message envoyé avec succès";
    } else {
        throw new Exception("Échec de l'envoi du fichier. Statut : " + response.getStatusCode() +
                            "\nRéponse du serveur : " + response.getBody());
    }
}



}
