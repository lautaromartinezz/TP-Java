package util;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class AppLogger {

	private AppLogger() {
	}

	public static void error(Class<?> clazz, String message, Throwable throwable) {
		logger(clazz).log(Level.SEVERE, message, throwable);
	}

	public static void warn(Class<?> clazz, String message, Throwable throwable) {
		logger(clazz).log(Level.WARNING, message, throwable);
	}

	public static void warn(Class<?> clazz, String message) {
		logger(clazz).warning(message);
	}

	public static void info(Class<?> clazz, String message) {
		logger(clazz).info(message);
	}

	public static void debug(Class<?> clazz, String message) {
		logger(clazz).fine(message);
	}

	private static Logger logger(Class<?> clazz) {
		return Logger.getLogger(clazz.getName());
	}
}
