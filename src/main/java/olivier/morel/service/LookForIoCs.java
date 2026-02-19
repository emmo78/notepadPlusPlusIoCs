package olivier.morel.service;

import olivier.morel.data.FilenameShas;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Logger;

public class LookForIoCs {

    private static Logger logger;

    public LookForIoCs(Logger logger) {
        LookForIoCs.logger = logger;
    }

    public void scanFiles(String pathString) {
        Path pathStart = getPath(pathString);
        final int[] numFiles = {0};
        try {
            Files.walkFileTree(pathStart, new SimpleFileVisitor<Path>() {

                @Override
                public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
                    numFiles[0]++;
                    if (Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
                        String fileName = path.getFileName().toString().toLowerCase();
                        logger.info(String.format("Visit : %s", fileName));
                        FilenameShas filenameShas = FilenameShas.getByFilename(fileName);
                        if (filenameShas != null) {
                            logger.info(String.format("filename found : %s, check sha 256",filenameShas.getFilename()));
                            String ioCsSha = filenameShas.getSha();
                            String fileSha = "";
                            try {
                                fileSha = calculateSHA256(path);
                            } catch (NoSuchAlgorithmException e) {
                                logger.severe(String.format("No algorithm SHA 256 found : %s", e.getMessage()));
                            }
                            if (ioCsSha.equals(fileSha)) {
                                logger.severe(String.format("ALERT Absolute path : %s", path));
                                logger.severe(String.format("ALERT SHA 256 file %1$s, IoCs %2$s", fileSha, ioCsSha));
                            };
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path path, IOException exc) {
                    logger.severe(exc.toString());
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            logger.severe(String.format("Error %s", e.getMessage()));
        }
        logger.info(numFiles[0] + " files visited");
    }

    private Path getPath(String stringPath) {
        try {
            return Path.of(stringPath).normalize().toAbsolutePath();
        } catch (InvalidPathException p) {
            logger.severe(p.getMessage());
            throw new IllegalArgumentException("Invalid Path : "+ p.getMessage());
        }
    }

    private String calculateSHA256(Path filePath) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            logger.severe(String.format("Erreur de lecture du fichier %s", e.getMessage()));
        }
        byte[] hashBytes = digest.digest();
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
