package sim.SimTchad.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.Messages;
import sim.SimTchad.repository.MessageRepository;

import org.springframework.http.HttpStatus;

import java.util.Optional;
import org.springframework.http.ResponseEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.web.multipart.MultipartFile;

@Service
public class MessageService {

    @Autowired
    MessageRepository mRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    FileUploade fileUpload;

    public Messages createMessage(Messages m, MultipartFile audioFile) throws Exception {

        if (audioFile != null) {
            String imageLocation = "/sim";
            try {
                Path imageRootLocation = Paths.get(imageLocation);
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                String audioName = UUID.randomUUID().toString() + "_" + audioFile.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(audioName);
                Files.copy(audioFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
                String onlineImagePath = fileUpload.uploadAudioToFTP(imagePath, audioName);

                m.setAudio(audioName);
            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage());
            }
        }

        m.setDateAjout(codeGenerator.genereateDate());
        return mRepository.save(m);
    }

    public Messages updateMessage(Messages message, Long id, MultipartFile audioFile) throws Exception {
        // Message messages = mRepository.findById(id).;
        Messages m = mRepository.findByIdMessage(id);

        m.setText(message.getText());
        m.setPhoneNumber(message.getPhoneNumber());
        m.setOffre(message.getOffre());
        m.setDemande(message.getDemande());

        if (audioFile != null) {
            String imageLocation = "/sim";
            try {
                Path imageRootLocation = Paths.get(imageLocation);
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                String audioName = UUID.randomUUID().toString() + "_" + audioFile.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(audioName);
                Files.copy(audioFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
                String onlineImagePath = fileUpload.uploadAudioToFTP(imagePath, audioName);

                m.setAudio(audioName);
            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage());
            }
        }
        return mRepository.save(m);
    }

    public Messages getById(Long id) {
        Messages m = mRepository.findByIdMessage(id);

        if (m == null) {
            new IllegalStateException("Message non trouvé ");
        }
        return m;
    }

    public List<Messages> getAllMessage() {
        List<Messages> messageList = mRepository.findAll();
        return messageList;
    }

    public String deleteMessage(Long id) {
        Messages m = mRepository.findByIdMessage(id);
        mRepository.delete(m);
        return "Supprimé avec success";
    }
}
