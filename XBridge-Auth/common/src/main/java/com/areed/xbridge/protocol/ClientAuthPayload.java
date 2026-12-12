package com.areed.xbridge.protocol;

import java.io.*;

public record ClientAuthPayload(String xstsToken, String userHash, String skinUrl) {

    public byte[] serialize() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = XBridgeProtocol.newOutput(baos);
        XBridgeProtocol.writeString(out, xstsToken);
        XBridgeProtocol.writeString(out, userHash);
        XBridgeProtocol.writeString(out, skinUrl);
        out.flush();
        return baos.toByteArray();
    }

    public static ClientAuthPayload deserialize(byte[] data) throws IOException {
        DataInputStream in = XBridgeProtocol.toInput(data);
        String xstsToken = XBridgeProtocol.readString(in);
        String userHash = XBridgeProtocol.readString(in);
        String skinUrl = XBridgeProtocol.readString(in);
        return new ClientAuthPayload(xstsToken, userHash, skinUrl);
    }
}
