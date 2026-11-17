
package io.kyrixen.tinyblox.utils;

import java.io.IOException;
import java.io.InputStream;

public class OggAudioReader {

    // Prevent instancing the reader
    private OggAudioReader() {}


    // Get audio duration
    public static float getDuration(InputStream input) {

        long lastAudioPos = -1;
        int audioSps = 0;

        try {

            while(true) {

                int first = input.read();
                if(first == -1) break;

                // Check if it is ogg
                if(first != 'O' || input.read() != 'g' || input.read() != 'g' || input.read() != 'S') throw new IOException("Invalid OGG page");

                // Read version
                int version = input.read();
                if(version != 0) throw new IOException("Unsupported OGG version");

                // Read header
                int headerType = input.read();

                long audioPosition = readOggLong(input);

                // Skip unimportant stuff
                skipData(input, 12);

                int segmentCount = input.read();
                if(segmentCount < 0) throw new IOException("Unexpected EOF");

                int positionDataSize = 0;
                int[] segments = new int[segmentCount];

                for(int i = 0; i < segmentCount; i++) {
                    segments[i] = input.read();
                    if(segments[i] < 0) throw new IOException("Unexpected EOF");
                    positionDataSize += segments[i];
                }

                // Read Vorbis header
                if(audioSps == 0 && (headerType & 0x02) != 0) {

                    byte[] pack = new byte[Math.min(positionDataSize, 64)];
                    int read = readData(input, pack);

                    if(read >= 30 && pack[0] == 1 && pack[1] == 'v' && pack[2] == 'o' && pack[3] == 'r' && pack[4] == 'b' && pack[5] == 'i' && pack[6] == 's') {
                        audioSps = (pack[12] & 0xFF) | ((pack[13] & 0xFF) << 8) | ((pack[14] & 0xFF) << 16) | ((pack[15] & 0xFF) << 24);
                    }

                    skipData(input, positionDataSize - read);

                } else skipData(input, positionDataSize);

                // -1 means this page has no completed pack granule
                if(audioPosition >= 0) lastAudioPos = audioPosition;

            }

            if(audioSps <= 0 || lastAudioPos < 0) throw new IOException("Could not determine OGG duration");

        } catch(IOException e) { Logger.LOGGER.warn("AUDIO_READER", "Couldnt get audio file duration: " + e); return 0f; }

        return (float) lastAudioPos / audioSps;

    }

    
    private static long readOggLong(InputStream input) throws IOException {

        long result = 0;

        for (int i = 0; i < 8; i++) {
            int value = input.read();
            if (value < 0) throw new IOException("Unexpected EOF");

            result |= (long) value << (i * 8);
        }

        return result;
    }

    private static void skipData(InputStream input, int amount) throws IOException {

        while(amount > 0) {
            
            long skipped = input.skip(amount);
            if(skipped <= 0) {
                if(input.read() == -1) throw new IOException("Unexpected EOF");
                skipped = 1;
            }

            amount -= (int) skipped;
        
        }
    
    }

    private static int readData(InputStream input, byte[] buffer) throws IOException {

        int total = 0;

        while(total < buffer.length) {
            int read = input.read(buffer, total, buffer.length - total);
            if(read == -1) break;
            total += read;
        }

        return total;
    
    }

}
