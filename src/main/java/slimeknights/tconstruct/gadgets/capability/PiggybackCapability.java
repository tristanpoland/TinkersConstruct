package slimeknights.tconstruct.gadgets.capability;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;

/** Exposes {@link PiggybackHandler} on the player. */
public class PiggybackCapability {
  private PiggybackCapability() {}

  public static final EntityCapability<PiggybackHandler, Void> PIGGYBACK =
    EntityCapability.createVoid(TConstruct.getResource("piggyback"), PiggybackHandler.class);

  public static void register(IEventBus bus) {
    bus.addListener(PiggybackCapability::onRegisterCapabilities);
  }

  private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
    event.registerEntity(PIGGYBACK, EntityType.PLAYER,
      (entity, ctx) -> new PiggybackHandler((Player) entity));
  }

  /** Gets the piggyback handler for the given player, or null if not available */
  @Nullable
  public static PiggybackHandler get(Player player) {
    return player.getCapability(PIGGYBACK);
  }
}
