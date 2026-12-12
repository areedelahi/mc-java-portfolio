package com.areed.xbridge.protocol;

import com.areed.xbridge.XBridgeConstants;

import java.io.*;

public record AuthResultPacket(byte statusCode, String message, String assignedUuid) {

    public static AuthResultPacket success(String assignedUuid) {
        return new AuthResultPacket(
                XBridgeConstants.AUTH_SUCCESS,
                XBridgeConstants.getResultMessage(XBridgeConstants.AUTH_SUCCESS),
                assignedUuid
        );
    }

    public static AuthResultPacket failure(byte code, String message) {
        return new AuthResultPacket(code, message, "");
    }

    public static AuthResultPacket failure(byte code) {
        return new AuthResultPacket(code, XBridgeConstants.getResultMessage(code), "");
    }

    public byte[] serialize() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = XBridgeProtocol.newOutput(baos);
        out.writeByte(XBridgeConstants.PACKET_AUTH_RESULT);
        out.writeByte(statusCode);
        XBridgeProtocol.writeString(out, message);
        if (statusCode == XBridgeConstants.AUTH_SUCCESS) {
            XBridgeProtocol.writeString(out, assignedUuid);
        }
        out.flush();
        return baos.toByteArray();
    }

    public static AuthResultPacket deserialize(byte[] data) throws IOException {
        DataInputStream in = XBridgeProtocol.toInput(data);
        in.readByte(); 
        byte code = in.readByte();
        String message = XBridgeProtocol.readString(in);
        String uuid = "";
        if (code == XBridgeConstants.AUTH_SUCCESS) {
            uuid = XBridgeProtocol.readString(in);
        }
        return new AuthResultPacket(code, message, uuid);
    }

    public boolean isSuccess() {
        return statusCode == XBridgeConstants.AUTH_SUCCESS;
    }
}
