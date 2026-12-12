package com.areed.xbridge.protocol;

import com.areed.xbridge.XBridgeConstants;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public final class XBridgeProtocol {

    private static final SecureRandom RANDOM = new SecureRandom();

    private XBridgeProtocol() {}

    public static byte[] generateNonce() {
        byte[] nonce = new byte[XBridgeConstants.NONCE_LENGTH];
        RANDOM.nextBytes(nonce);
        return nonce;
    }

    public static byte identifyPacket(byte[] data) {
        if (data == null || data.length == 0) return -1;
        return data[0];
    }

    static void writeString(DataOutputStream out, String value) throws IOException {
        if (value == null) value = "";
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        out.writeShort(bytes.length);
        out.write(bytes);
    }

    static String readString(DataInputStream in) throws IOException {
        int length = in.readUnsignedShort();
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    static DataInputStream toInput(byte[] data) {
        return new DataInputStream(new ByteArrayInputStream(data));
    }

    static DataOutputStream newOutput(ByteArrayOutputStream baos) {
        return new DataOutputStream(baos);
    }
}
