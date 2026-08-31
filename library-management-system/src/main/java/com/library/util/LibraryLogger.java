package com.library.util;

import java.util.logging.*;

/**
 * Centralized logger configuration for the Library Management System.
 * Uses java.util.logging — no external dependencies needed.
 *
 * Call LibraryLogger.getLogger() from any class to obtain the shared logger.
 */
public class LibraryLogger {

    private static final String LOGGER_NAME = "com.library";
    private static final Logger LOGGER;

    static {
        LOGGER = Logger.getLogger(LOGGER_NAME);
        LOGGER.setUseParentHandlers(false); // suppress default console handler

        // Console handler with a clean single-line format
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.ALL);
        consoleHandler.setFormatter(new SimpleFormatter() {
            private static final String FORMAT = "[%1$tF %1$tT] [%2$s] %3$s %n";

            @Override
            public synchronized String format(LogRecord record) {
                return String.format(FORMAT,
                        record.getMillis(),
                        record.getLevel().getLocalizedName(),
                        record.getMessage()
                );
            }
        });

        LOGGER.addHandler(consoleHandler);
        LOGGER.setLevel(Level.ALL);
    }

    private LibraryLogger() { /* utility class */ }

    public static Logger getLogger() {
        return LOGGER;
    }
}
