package org.springblade.im.common.agora.media;

public interface PackableEx extends Packable {
    void unmarshal(ByteBuf in);
}
