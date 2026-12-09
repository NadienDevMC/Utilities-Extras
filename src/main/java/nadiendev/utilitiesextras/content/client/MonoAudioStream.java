package nadiendev.utilitiesextras.content.client;

import net.minecraft.client.sounds.AudioStream;
import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;

/** Mezcla un stream estéreo de 16 bits a mono para que OpenAL lo posicione en el tocadiscos. */
public class MonoAudioStream implements AudioStream {

    private final AudioStream source;
    private final AudioFormat format;

    public MonoAudioStream(AudioStream source) {
        this.source = source;
        AudioFormat original = source.getFormat();
        this.format = original.getChannels() != 2 ? original : new AudioFormat(original.getEncoding(),
                original.getSampleRate(), original.getSampleSizeInBits(), 1, original.getFrameSize() / 2,
                original.getFrameRate(), original.isBigEndian());
    }

    @Override
    public AudioFormat getFormat() {
        return format;
    }

    @Override
    public ByteBuffer read(int size) throws IOException {
        if (source.getFormat().getChannels() != 2) {
            return source.read(size);
        }
        ShortBuffer stereo = source.read(size * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        int frames = stereo.remaining() / 2;
        ByteBuffer mono = BufferUtils.createByteBuffer(frames * 2);
        for (int i = 0; i < frames; i++) {
            mono.putShort((short) ((stereo.get() + stereo.get()) / 2));
        }
        mono.flip();
        return mono;
    }

    @Override
    public void close() throws IOException {
        source.close();
    }
}
