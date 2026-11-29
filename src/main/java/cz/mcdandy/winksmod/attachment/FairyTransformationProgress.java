package cz.mcdandy.winksmod.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FairyTransformationProgress(int ticks) {
    public static final FairyTransformationProgress DEFAULT = new FairyTransformationProgress(0);

    public static final MapCodec<FairyTransformationProgress> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.intRange(0, 9 * 60 * 20).fieldOf("ticks").forGetter(FairyTransformationProgress::ticks)
    ).apply(i, FairyTransformationProgress::new));
}
