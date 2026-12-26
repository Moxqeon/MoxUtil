package org.moxqeon.util;

import java.io.*;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

public final class ZipUtil {
    private ZipUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static byte[] zip(byte[] data) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (DeflaterOutputStream dos = new DeflaterOutputStream(new BufferedOutputStream(bos))) {
            dos.write(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return bos.toByteArray();
    }

    public static byte[] unzip(byte[] data) {
        try (InflaterInputStream iis = new InflaterInputStream(new BufferedInputStream(new ByteArrayInputStream(data)))) {
            return iis.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
