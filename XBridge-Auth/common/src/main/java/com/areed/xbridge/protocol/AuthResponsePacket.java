package com.areed.xbridge.protocol;

import com.areed.xbridge.XBridgeConstants;

import java.io.*;

public record AuthResponsePacket(
        int protocolVersion,
        byte[] nonce,
        byte[] encryptedPayload
) {

    public byte[] serialize() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = XBridgeProtocol.newOutput(baos);
        out.writeByte(XBridgeConstants.PACKET_AUTH_RESPONSE);
        out.writeByte(protocolVersion);
        out.write(nonce);
        out.writeInt(encryptedPayload.length);
        out.write(encryptedPayload);
        out.flush();
        return baos.toByteArray();
    }

    public static AuthResponsePacket deserialize(byte[] data) throws IOException {
        DataInputStream in = XBridgeProtocol.toInput(data);
        in.readByte(); 
        int version = in.readUnsignedByte();
        byte[] nonce = new byte[XBridgeConstants.NONCE_LENGTH];
        in.readFully(nonce);
        int payloadLength = in.readInt();
        byte[] encryptedPayload = new byte[payloadLength];
        in.readFully(encryptedPayload);
        return new AuthResponsePacket(version, nonce, encryptedPayload);
    }
}
