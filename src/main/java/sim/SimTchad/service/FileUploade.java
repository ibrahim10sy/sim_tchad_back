package sim.SimTchad.service;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.SftpException;

import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;

@Service
public class FileUploade {

    private static final String SFTP_SERVER = "78.138.58.212";
    private static final int SFTP_PORT = 22;
    private static final String SFTP_USER = "simftp";
    private static final String SFTP_PASSWORD = "ftpUser1**";
    int retryCount = 3;

    private Session createSession() throws JSchException {
        JSch jsch = new JSch();
        Session session = jsch.getSession(SFTP_USER, SFTP_SERVER, SFTP_PORT);
        session.setPassword(SFTP_PASSWORD);
        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);
        session.connect(10000);
        return session;
    }

    public String uploadFileToFTP(Path filePath, String fileName) throws Exception {
        int retries = retryCount;

        while (retries > 0) {
            Session session = null;
            ChannelSftp sftp = null;
            try {
                session = createSession();
                Channel channel = session.openChannel("sftp");
                channel.connect();
                sftp = (ChannelSftp) channel;

                String remoteFilePath = "/sim-files/" + fileName;
                try (InputStream inputStream = new FileInputStream(filePath.toFile())) {
                    sftp.put(inputStream, remoteFilePath);
                }

                return "sftp://" + SFTP_USER + "@" + SFTP_SERVER + remoteFilePath;
            } catch (JSchException | SftpException e) {
                retries--;
                if (retries == 0) throw new Exception("Erreur lors de la connexion SFTP : " + e.getMessage(), e);
            } finally {
                if (sftp != null && sftp.isConnected()) sftp.exit();
                if (session != null && session.isConnected()) session.disconnect();
            }
        }
        throw new Exception("Échec du téléchargement après plusieurs tentatives.");
    }

    public byte[] getFileByName(String fileName) throws IOException {
        int retries = retryCount;
        while (retries > 0) {
            Session session = null;
            ChannelSftp sftp = null;
            try {
                session = createSession();
                Channel channel = session.openChannel("sftp");
                channel.connect();
                sftp = (ChannelSftp) channel;

                String remoteFilePath = "/sim-files/" + fileName;
                try (InputStream inputStream = sftp.get(remoteFilePath)) {
                    return inputStream.readAllBytes();
                }
            } catch (JSchException | SftpException e) {
                retries--;
                if (retries == 0) throw new IOException("Erreur lors de la récupération SFTP : " + e.getMessage(), e);
            } finally {
                if (sftp != null && sftp.isConnected()) sftp.exit();
                if (session != null && session.isConnected()) session.disconnect();
            }
        }
        throw new IOException("Échec de récupération du fichier après plusieurs tentatives.");
    }

    // Méthodes similaires pour les images ou audios : 
    public String uploadImageToFTP(Path imagePath, String imageName) throws Exception {
        int retries = retryCount;
        while (retries > 0) {
            Session session = null;
            ChannelSftp sftp = null;
            try {
                session = createSession();
                Channel channel = session.openChannel("sftp");
                channel.connect();
                sftp = (ChannelSftp) channel;

                String remoteFilePath = "/sim-images/" + imageName;
                try (InputStream inputStream = new FileInputStream(imagePath.toFile())) {
                    sftp.put(inputStream, remoteFilePath);
                }

                return "sftp://" + SFTP_USER + "@" + SFTP_SERVER + remoteFilePath;
            } catch (JSchException | SftpException e) {
                retries--;
                if (retries == 0) throw new Exception("Erreur lors du transfert SFTP : " + e.getMessage(), e);
            } finally {
                if (sftp != null && sftp.isConnected()) sftp.exit();
                if (session != null && session.isConnected()) session.disconnect();
            }
        }
        throw new Exception("Échec du transfert après plusieurs tentatives.");
    }

    public byte[] getImageByName(String fileName) throws IOException {
        int retries = retryCount;
        while (retries > 0) {
            Session session = null;
            ChannelSftp sftp = null;
            try {
                session = createSession();
                Channel channel = session.openChannel("sftp");
                channel.connect();
                sftp = (ChannelSftp) channel;

                String remoteFilePath = "/sim-images/" + fileName;
                try (InputStream inputStream = sftp.get(remoteFilePath)) {
                    return inputStream.readAllBytes();
                }
            } catch (JSchException | SftpException e) {
                retries--;
                if (retries == 0) throw new IOException("Erreur lors de la récupération SFTP : " + e.getMessage(), e);
            } finally {
                if (sftp != null && sftp.isConnected()) sftp.exit();
                if (session != null && session.isConnected()) session.disconnect();
            }
        }
        throw new IOException("Échec de récupération après plusieurs tentatives.");
    }

    public String uploadAudioToFTP(Path filePath, String fileName) throws Exception {
        int retries = retryCount;
        while (retries > 0) {
            Session session = null;
            ChannelSftp sftp = null;
            try {
                session = createSession();
                Channel channel = session.openChannel("sftp");
                channel.connect();
                sftp = (ChannelSftp) channel;

                String remoteFilePath = "/sim-marches/sim-audio/" + fileName;
                try (InputStream inputStream = new FileInputStream(filePath.toFile())) {
                    sftp.put(inputStream, remoteFilePath);
                }

                return "sftp://" + SFTP_USER + "@" + SFTP_SERVER + remoteFilePath;
            } catch (JSchException | SftpException e) {
                retries--;
                if (retries == 0) throw new Exception("Erreur lors du transfert audio SFTP : " + e.getMessage(), e);
            } finally {
                if (sftp != null && sftp.isConnected()) sftp.exit();
                if (session != null && session.isConnected()) session.disconnect();
            }
        }
        throw new Exception("Échec du transfert audio après plusieurs tentatives.");
    }

    public byte[] getAudioByName(String fileName) throws IOException {
        int retries = retryCount;
        while (retries > 0) {
            Session session = null;
            ChannelSftp sftp = null;
            try {
                session = createSession();
                Channel channel = session.openChannel("sftp");
                channel.connect();
                sftp = (ChannelSftp) channel;

                String remoteFilePath = "/sim-marches/sim-audio/" + fileName;
                try (InputStream inputStream = sftp.get(remoteFilePath)) {
                    return inputStream.readAllBytes();
                }
            } catch (JSchException | SftpException e) {
                retries--;
                if (retries == 0) throw new IOException("Erreur lors de la récupération audio SFTP : " + e.getMessage(), e);
            } finally {
                if (sftp != null && sftp.isConnected()) sftp.exit();
                if (session != null && session.isConnected()) session.disconnect();
            }
        }
        throw new IOException("Échec de récupération audio après plusieurs tentatives.");
    }
}