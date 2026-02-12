
/**
 * This class does the logging of the actions performed by the
 * system. 
 */
import java.util.ArrayList;
import java.util.List;
import java.util.logging.*;

public class LoggingManager {
    // logger to log actions, console handler so it can be hidden,
    // log buffer for showing hidden logs

    private Logger logger;
    private ConsoleHandler consoleHandler;
    private List<String> logBuffer;

    public LoggingManager() {
        logger = Logger.getLogger(getClass().getName());
        logBuffer = new ArrayList<>();
        setupLogger();
    }

    private void setupLogger() {
        try {
            if (logger.getHandlers().length == 0) {
                FileHandler fileHandler = new FileHandler("application.log", true);
                fileHandler.setFormatter(new SimpleFormatter());
                logger.addHandler(fileHandler);

                consoleHandler = new ConsoleHandler();
                consoleHandler.setLevel(Level.OFF);
                logger.addHandler(consoleHandler);
            }

            logger.setUseParentHandlers(false);
            logger.setLevel(Level.ALL);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // basic event loger, which loges the level and adds a message
    // corresponding to the log

    public void logEvent(Level level, String message) {
        String logMessage = level + ": " + message;
        logBuffer.add(logMessage);
        logger.log(level, message);
    }

    // method that shows the hidden logs to the user.
    public void showConsoleLogs() {
        if (consoleHandler != null) {
            consoleHandler.setLevel(Level.ALL);

            // Replay buffered logs
            for (String logMessage : logBuffer) {
                System.out.println(logMessage);
            }
        }
    }
}