package olivier.morel;

import olivier.morel.service.LookForIoCs;

import java.io.IOException;
import java.util.logging.*;

public class Main {

    public static Logger logger = Logger.getLogger("olivier.morel.notepadPlusPlusIoCs");

    public static void main(String[] args) {

        // Gestionnaire d'exceptions par défaut
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            logger.severe("An exception : " + throwable.getMessage());
        });
        int argsLength = args.length;
        String logLevelArg = null;
        if (argsLength == 0) {
            logger.severe("Arguments : log level (SEVERE default, INFO), path : / is default");
            logLevelArg="SEVERE";
        } else {
            logLevelArg = args[0];
        }
        configureLogger(logLevelArg);
        logger.info("notepadPlusPlusIoCs running");
        (new LookForIoCs(logger)).scanFiles(argsLength<2?"/":args[1]);
    }

    private static void configureLogger(String logLevelArg) {
        Level level = Level.SEVERE;
        try {
            level = Level.parse(logLevelArg);
        } catch (IllegalArgumentException levelArgumentException) {
            logger.severe(String.format("bad log level argument : %s, using log level SEVERE", levelArgumentException.getMessage()));
        }
        logger.setLevel(level);
        try {
            // true ajoute les logs à la fin du fichier s'il existe sinon le créé.
            FileHandler fileHandler = new FileHandler("notepadPlusPlusIoCs.log", true);
            SimpleFormatter formatter = new SimpleFormatter();
            fileHandler.setFormatter(formatter);
            logger.addHandler(fileHandler);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Can't create log file : ", e);
        }
    }
}