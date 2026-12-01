package multiplayer;

import exceptions.MultiplayerException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import sistemaDeMovimentacaoGeral.Direction;
import exceptions.MultiplayerConnectionException;
import exceptions.MultiplayerProtocolException;

/** TCP client for LAN lobby voting, directional input and authoritative snapshots. */
public final class LanClient implements AutoCloseable {
    public interface Listener {
        default void onWelcome(int playerId, boolean host) { }
        default void onLobby(String lobbyState) { }
        default void onCountdown(int value, int backgroundRgb, int gridRgb, int foodRgb) { }
        default void onStarted(String ruleset) { }
        default void onSnapshot(String snapshot) { }
        default void onGameOver() { }
        default void onError(String message) { }
        default void onDisconnected() { }
    }

    private static final int MAX_SERVER_MESSAGE_LENGTH = 65_536;
    private static final int CONNECT_TIMEOUT_MILLIS = 5_000;

    private final AtomicBoolean closed = new AtomicBoolean();
    private final Listener listener;
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private volatile int playerId;
    private volatile boolean host;

    public LanClient(Listener listener) {
        if (listener == null) throw new MultiplayerException("A LAN client listener is required.");
        this.listener = listener;
    }

    /** Connects to the host and sends this computer's local snake colors. */
    public void connect(String address, int port, MultiplayerProfile profile) {
        if (closed.get()) throw new MultiplayerException("This LAN client has already been closed.");
        if (socket != null) throw new MultiplayerException("This LAN client is already connected.");
        if (address == null || address.isBlank() || profile == null) {
            throw new MultiplayerException("A host address and player profile are required.");
        }
        if (port < 1024 || port > 65535) {
            throw new MultiplayerException("LAN port must be between 1024 and 65535.");
        }
        Socket connection = new Socket();
        try {
            connection.connect(new InetSocketAddress(address.trim(), port), CONNECT_TIMEOUT_MILLIS);
            connection.setTcpNoDelay(true);
            socket = connection;
            input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            output = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            String encodedName = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(profile.name().getBytes(StandardCharsets.UTF_8));
            send("HELLO|" + encodedName + "|" + profile.headRgb() + "|"
                    + profile.bodyRgb() + "|" + profile.outlineRgb());
            Thread reader = new Thread(this::readLoop, "snake-lan-client");
            reader.setDaemon(true);
            reader.start();
        } catch (IOException exception) {
            closeConnection(connection);
            throw new MultiplayerConnectionException("Could not connect to " + address + ":" + port
                    + ". Check the host IP and local network.", exception);
        } catch (RuntimeException exception) {
            closeConnection(connection);
            close();
            throw exception;
        }
    }

    /** Reads validated server messages and forwards them to the active Swing screen. */
    private void readLoop() {
        try {
            String line;
            while (!closed.get() && (line = readBoundedLine(input)) != null) {
                String[] fields = line.split("\\|", -1);
                switch (fields[0]) {
                    case "WELCOME" -> {
                        if (fields.length != 3) throw new MultiplayerProtocolException("Malformed welcome packet.");
                        playerId = Integer.parseInt(fields[1]);
                        host = Boolean.parseBoolean(fields[2]);
                        listener.onWelcome(playerId, host);
                    }
                    case "LOBBY" -> listener.onLobby(line);
                    case "COUNTDOWN" -> {
                        if (fields.length != 5) throw new MultiplayerProtocolException("Malformed countdown packet.");
                        listener.onCountdown(Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                                Integer.parseInt(fields[3]), Integer.parseInt(fields[4]));
                    }
                    case "STARTED" -> {
                        if (fields.length != 2) throw new MultiplayerProtocolException("Malformed match-start packet.");
                        listener.onStarted(fields[1]);
                    }
                    case "SNAP" -> listener.onSnapshot(line);
                    case "OVER" -> listener.onGameOver();
                    case "ERROR" -> listener.onError(fields.length > 1 ? fields[1] : "UNKNOWN");
                    default -> listener.onError("UNKNOWN_SERVER_MESSAGE");
                }
            }
        } catch (IOException | RuntimeException exception) {
            if (!closed.get()) listener.onError("Connection lost: " + exception.getMessage());
        } finally {
            if (!closed.get()) listener.onDisconnected();
            close();
        }
    }

    /** Closes a partially established socket when its handshake cannot be completed. */
    private static void closeConnection(Socket connection) {
        try { connection.close(); } catch (IOException ignored) { }
    }

    /**
     * Reads one bounded server frame and rejects oversized messages before
     * they can consume unbounded memory in the client.
     */
    private static String readBoundedLine(BufferedReader reader) throws IOException {
        StringBuilder line = new StringBuilder(256);
        int value;
        while ((value = reader.read()) != -1) {
            if (value == '\n') return line.toString();
            if (value == '\r') continue;
            if (line.length() >= MAX_SERVER_MESSAGE_LENGTH) {
                throw new MultiplayerProtocolException("Server message exceeds the allowed size.");
            }
            line.append((char) value);
        }
        return line.length() == 0 ? null : line.toString();
    }

    public int getPlayerId() { return playerId; }
    public boolean isHost() { return host; }

    /** Submits one vote for a supported multiplayer ruleset. */
    public void vote(MultiplayerRuleset ruleset) {
        if (ruleset == null) throw new MultiplayerException("A multiplayer vote is required.");
        send("VOTE|" + ruleset.name());
    }

    /** Sends a requested direction; the server validates reverse turns. */
    public void setDirection(Direction direction) {
        if (direction == null) throw new MultiplayerException("A movement direction is required.");
        send("DIR|" + direction.name());
    }

    /** Requests the first match start; the server accepts this command from the host only. */
    public void startMatch() { send("START"); }

    /** Requests a new round after game over; only the host connection is authorized. */
    public void restartMatch() { send("RESTART"); }

    private synchronized void send(String message) {
        if (closed.get() || output == null) throw new MultiplayerException("The LAN connection is not active.");
        output.println(message);
        if (output.checkError()) throw new MultiplayerConnectionException("Could not send data to the LAN host.");
    }

    @Override public void close() {
        if (!closed.compareAndSet(false, true)) return;
        if (socket != null) {
            try { socket.close(); } catch (IOException ignored) { }
        }
    }
}