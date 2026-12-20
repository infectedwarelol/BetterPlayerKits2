package pk.ajneb97.managers;

import pk.ajneb97.model.internal.UpdateCheckerResult;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateCheckerManager {

    public static final String RELEASES_URL = "https://github.com/infectedwarelol/BetterPlayerKits2/releases";
    private static final String LATEST_RELEASE_API_URL = "https://api.github.com/repos/infectedwarelol/BetterPlayerKits2/releases/latest";
    private static final Pattern TAG_NAME_PATTERN = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern VERSION_NUMBER_PATTERN = Pattern.compile("\\d+(?:\\.\\d+)*");
    private static final Pattern JAR_ASSET_URL_PATTERN = Pattern.compile("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.jar)\"");
    private static final int TIMEOUT_MILLIS = 3000;
    private static final Duration DOWNLOAD_TIMEOUT = Duration.ofMinutes(2);
    private static final int MINIMUM_JAR_SIZE = 1024;

    public enum DownloadStatus { SUCCESS, NO_UPDATE, ALREADY_DOWNLOADED, IN_PROGRESS, FAILED }

    private final String version;
    private final AtomicBoolean downloading = new AtomicBoolean(false);
    private volatile String latestVersion;
    private volatile String latestDownloadUrl;
    private volatile String downloadedVersion;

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
                Matcher assetMatcher = JAR_ASSET_URL_PATTERN.matcher(body);
                latestDownloadUrl = assetMatcher.find() ? assetMatcher.group(1) : null;
                latestVersion = remoteVersion;
                return UpdateCheckerResult.noErrors(remoteVersion);
            }
            latestVersion = null;
            latestDownloadUrl = null;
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

    public String getDownloadedVersion() {
        return downloadedVersion;
    }

    public DownloadStatus download(Path target) {
        String versionToDownload = latestVersion;
        String downloadUrl = latestDownloadUrl;
        if (versionToDownload == null || downloadUrl == null) {
            return DownloadStatus.NO_UPDATE;
        }
        if (versionToDownload.equals(downloadedVersion)) {
            return DownloadStatus.ALREADY_DOWNLOADED;
        }
        if (!downloading.compareAndSet(false, true)) {
            return DownloadStatus.IN_PROGRESS;
        }
        Path temporaryFile = null;
        try {
            Files.createDirectories(target.getParent());
            temporaryFile = Files.createTempFile(target.getParent(), "BetterPlayerKits2-", ".part");
            HttpClient client = HttpClient.newBuilder()
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .connectTimeout(Duration.ofMillis(TIMEOUT_MILLIS))
                    .build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(downloadUrl))
                    .timeout(DOWNLOAD_TIMEOUT)
                    .header("User-Agent", "BetterPlayerKits2-UpdateChecker")
                    .build();
            HttpResponse<Path> response = client.send(request,
                    HttpResponse.BodyHandlers.ofFile(temporaryFile));
            if (response.statusCode() != HttpURLConnection.HTTP_OK || !isJarFile(temporaryFile)) {
                return DownloadStatus.FAILED;
            }
            Files.move(temporaryFile, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            temporaryFile = null;
            downloadedVersion = versionToDownload;
            return DownloadStatus.SUCCESS;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return DownloadStatus.FAILED;
        } catch (Exception exception) {
            return DownloadStatus.FAILED;
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (Exception ignored) {
                }
            }
            downloading.set(false);
        }
    }

    private static boolean isJarFile(Path file) throws java.io.IOException {
        if (Files.size(file) < MINIMUM_JAR_SIZE) {
            return false;
        }
        try (InputStream input = Files.newInputStream(file)) {
            byte[] header = input.readNBytes(2);
            return header.length == 2 && header[0] == 'P' && header[1] == 'K';
        }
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
