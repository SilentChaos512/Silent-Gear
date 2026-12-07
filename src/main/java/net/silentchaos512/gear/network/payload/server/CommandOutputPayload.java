package net.silentchaos512.gear.network.payload.server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.silentchaos512.gear.SilentGear;

public record CommandOutputPayload(
        CommandType commandType,
        boolean includeChildren
) implements CustomPacketPayload {
    public static final Type<CommandOutputPayload> TYPE = new Type<>(SilentGear.getId("command_output"));

    public static final StreamCodec<FriendlyByteBuf, CommandOutputPayload> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeEnum(data.commandType);
                buf.writeBoolean(data.includeChildren);
            },
            buf -> {
                var commandType = buf.readEnum(CommandType.class);
                var includeChildren = buf.readBoolean();
                return new CommandOutputPayload(commandType, includeChildren);
            }
    );

    public static CommandOutputPayload materials(boolean includeChildren) {
        return new CommandOutputPayload(CommandType.MATERIALS, includeChildren);
    }

    public static CommandOutputPayload parts() {
        return new CommandOutputPayload(CommandType.PARTS, false);
    }

    public static CommandOutputPayload traits() {
        return new CommandOutputPayload(CommandType.TRAITS, true);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum CommandType {
        MATERIALS, PARTS, TRAITS;
    }
}
