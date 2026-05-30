package com.studentnotes.clipboard;

import javafx.application.Platform;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import javax.imageio.ImageIO;

/**
 * Watches the system clipboard every 300ms on a background thread.
 * Calls the provided callbacks on the JavaFX thread when new content arrives.
 */
public class ClipboardListener {

    public interface ClipboardCallback {
        void onText(String text);
        void onImage(byte[] pngBytes, String suggestedFilename);
    }

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "clipboard-watcher");
                t.setDaemon(true);
                return t;
            });

    private ScheduledFuture<?> task;
    private Clipboard clipboard;
    private String lastText = "";
    private long lastImageHash = -1;
    private boolean enabled = false;
    private ClipboardCallback callback;
    private int imageCounter = 0;

    public ClipboardListener(ClipboardCallback callback) {
        this.callback = callback;
        this.clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled && (task == null || task.isCancelled())) {
            startWatching();
        }
    }

    public boolean isEnabled() { return enabled; }

    private void startWatching() {
        task = scheduler.scheduleAtFixedRate(this::checkClipboard, 0, 300, TimeUnit.MILLISECONDS);
    }

    private void checkClipboard() {
        if (!enabled) return;
        try {
            Transferable contents = clipboard.getContents(null);
            if (contents == null) return;

            // Check for image first
            if (contents.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                BufferedImage img = (BufferedImage) contents.getTransferData(DataFlavor.imageFlavor);
                long hash = imageHash(img);
                if (hash != lastImageHash) {
                    lastImageHash = hash;
                    lastText = ""; // reset text so re-copy of same text works later
                    byte[] png = toPng(img);
                    if (png != null) {
                        String filename = "img_" + (++imageCounter) + "_" + System.currentTimeMillis() + ".png";
                        Platform.runLater(() -> callback.onImage(png, filename));
                    }
                }
                return; // don't also check text if image is present
            }

            // Check for text
            if (contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                String text = (String) contents.getTransferData(DataFlavor.stringFlavor);
                if (text != null && !text.equals(lastText) && !text.isBlank()) {
                    lastText = text;
                    lastImageHash = -1;
                    Platform.runLater(() -> callback.onText(text));
                }
            }

        } catch (Exception e) {
            // Clipboard read failures are common and non-fatal; ignore silently
        }
    }

    private long imageHash(BufferedImage img) {
        // Quick hash using a few pixel samples + dimensions
        long h = ((long) img.getWidth() << 32) | img.getHeight();
        int step = Math.max(1, img.getWidth() / 8);
        for (int x = 0; x < img.getWidth(); x += step) {
            h = h * 31 + img.getRGB(x, img.getHeight() / 2);
        }
        return h;
    }

    private byte[] toPng(BufferedImage img) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", bos);
            return bos.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    public void shutdown() {
        if (task != null) task.cancel(false);
        scheduler.shutdownNow();
    }
}
