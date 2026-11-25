package com.agrdesign.patternforge.image;

import com.agrdesign.patternforge.engine.TileResult;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * The only place that touches {@code java.awt}/ImageIO. Decodes uploads, crops
 * the requested region to a flat ARGB raster for the engine, and encodes the
 * result back to PNG. Keeping it isolated means the engine stays pure.
 */
public final class ImageIoSupport {

    private ImageIoSupport() {}

    public static BufferedImage decode(byte[] bytes) throws IOException {
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
        if (img == null) {
            throw new IOException("Unsupported or corrupt image");
        }
        return img;
    }

    /** Crop (x, y, w, h), clamped to the image bounds, into a flat ARGB array. */
    public static Region crop(BufferedImage img, int x, int y, int w, int h) {
        int iw = img.getWidth(), ih = img.getHeight();
        if (x < 0 || y < 0 || w <= 0 || h <= 0 || x + w > iw || y + h > ih) {
            throw new IllegalArgumentException("Region out of image bounds");
        }
        int[] argb = new int[w * h];
        img.getRGB(x, y, w, h, argb, 0, w);
        return new Region(w, h, argb);
    }

    public static byte[] encodePng(TileResult tile) throws IOException {
        BufferedImage out = new BufferedImage(tile.width(), tile.height(), BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0, 0, tile.width(), tile.height(), tile.argb(), 0, tile.width());
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(out, "png", baos);
        return baos.toByteArray();
    }

    /** A cropped region as a flat ARGB raster. */
    public record Region(int width, int height, int[] argb) {}
}
