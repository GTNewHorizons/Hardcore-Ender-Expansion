package chylex.hee.api.message.utils;

import chylex.hee.system.logging.Log;

public final class MessageLogger {

    private static final String PREFIX_STATE = "[HEE-IMC] [STATE] ";
    private static final String PREFIX_RUN = "[HEE-IMC] [RUN] ";
    private static final String PREFIX_ERROR = "[HEE-IMC] [ERROR] ";
    private static final String PREFIX_OK = "[HEE-IMC] [OK] ";
    private static final String PREFIX_WARN = "[HEE-IMC] [WARN] ";
    private static final String PREFIX_FAIL = "[HEE-IMC] [FAIL] ";

    public static void logState(String message, Object... data) {
        Log.info(PREFIX_STATE + message, data);
    }

    public static void logRun(String message, Object... data) {
        Log.info(PREFIX_RUN + message, data);
    }

    public static void logError(String message, Object... data) {
        Log.error(PREFIX_ERROR + message, data);
    }

    public static void logOk(String message, Object... data) {
        Log.info(PREFIX_OK + message, data);
    }

    public static void logWarn(String message, Object... data) {
        Log.info(PREFIX_WARN + message, data);
    }

    public static void logFail(String message, Object... data) {
        Log.info(PREFIX_FAIL + message, data);
    }

    private MessageLogger() {}
}
