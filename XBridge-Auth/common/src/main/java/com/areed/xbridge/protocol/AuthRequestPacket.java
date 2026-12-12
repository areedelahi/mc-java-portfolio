package com.areed.xbridge.protocol;

import com.areed.xbridge.XBridgeConstants;

import java.io.*;

public record AuthRequestPacket(int protocolVersion, byte[] nonce, byte[] publicKey) {

    public static AuthRequestPacket create(byte[] publicKey) {
        return new AuthRequestPacket(
                XBridgeConstants.PROTOCOL_VERSION,
                XBridgeProtocol.generateNonce(),
                publicKey
        );
    }

    public byte[] serialize() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = XBridgeProtocol.newOutput(baos);
        out.writeByte(XBridgeConstants.PACKET_AUTH_REQUEST);
        out.writeByte(protocolVersion);
        out.write(nonce);
        out.writeInt(publicKey.length);
        out.write(publicKey);
        out.flush();
        return baos.toByteArray();
    }

    public static AuthRequestPacket deserialize(byte[] data) throws IOException {
        DataInputStream in = XBridgeProtocol.toInput(data);
        in.readByte(); 
        int version = in.readUnsignedByte();
        byte[] nonce = new byte[XBridgeConstants.NONCE_LENGTH];
        in.readFully(nonce);
        int keyLength = in.readInt();
        byte[] publicKey = new byte[keyLength];
        in.readFully(publicKey);
        return new AuthRequestPacket(version, nonce, publicKey);
    }
}
