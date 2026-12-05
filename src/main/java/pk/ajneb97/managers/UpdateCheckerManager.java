package pk.ajneb97.managers;

import pk.ajneb97.model.internal.UpdateCheckerResult;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateCheckerManager {

    public static final String RELEASES_URL = "https://github.com/infectedwarelol/BetterPlayerKits2/releases";
    private static final String LATEST_RELEASE_API_URL = "https://api.github.com/repos/infectedwarelol/BetterPlayerKits2/releases/latest";
    private static final Pattern TAG_NAME_PATTERN = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern VERSION_NUMBER_PATTERN = Pattern.compile("\\d+(?:\\.\\d+)*");
    private static final int TIMEOUT_MILLIS = 3000;

    private final String version;
    private volatile String latestVersion;

    public UpdateCheckerManager(String version) {
        this.version = version;
    }

    public UpdateCheckerResult check() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(LATEST_RELEASE_API_URL).toURL().openConnection();
            connection.setConnectTimeout(TIMEOUT_MILLIS);
            connection.setReadTimeout(TIMEOUT_MILLIS);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "BetterPlayerKits2-UpdateChecker");

            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return UpdateCheckerResult.error();
            }

            String body;
            try (InputStream input = connection.getInputStream()) {
                body = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }

            Matcher tagMatcher = TAG_NAME_PATTERN.matcher(body);
            if (!tagMatcher.find()) {
                return UpdateCheckerResult.error();
            }
            String remoteVersion = extractVersionNumber(tagMatcher.group(1));
            String localVersion = extractVersionNumber(version);
            if (remoteVersion == null || localVersion == null) {
                return UpdateCheckerResult.error();
            }

            if (compareVersions(remoteVersion, localVersion) > 0) {
                latestVersion = remoteVersion;
                return UpdateCheckerResult.noErrors(remoteVersion);
            }
            latestVersion = null;
            return UpdateCheckerResult.noErrors(null);
        } catch (Exception ignored) {
            return UpdateCheckerResult.error();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public String getLatestVersion() {
        return latestVersion;
    }

    private static String extractVersionNumber(String rawVersion) {
        if (rawVersion == null) {
            return null;
        }
        Matcher matcher = VERSION_NUMBER_PATTERN.matcher(rawVersion);
        return matcher.find() ? matcher.group() : null;
    }

    private static int compareVersions(String first, String second) {
        String[] firstParts = first.split("\\.");
        String[] secondParts = second.split("\\.");
        int length = Math.max(firstParts.length, secondParts.length);
        for (int index = 0; index < length; index++) {
            long firstPart = index < firstParts.length ? Long.parseLong(firstParts[index]) : 0L;
            long secondPart = index < secondParts.length ? Long.parseLong(secondParts[index]) : 0L;
            if (firstPart != secondPart) {
                return Long.compare(firstPart, secondPart);
            }
        }
        return 0;
    }
}
