package slimeknights.tconstruct.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.capability.ToolCapabilityProvider;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.item.CopperCanFluidHandler;
import slimeknights.tconstruct.smeltery.item.TankItemFluidHandler;

/**
 * Centralised {@link RegisterCapabilitiesEvent} handler.
 * Replaces all {@code initCapabilities()} item overrides removed when porting to NeoForge 1.21.
 *
 * Entity attachment types self-register in their respective classes;
 * item/block capabilities are wired here.
 */
@Mod.EventBusSubscriber(modid = TConstruct.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class TinkerCapabilities {
  private TinkerCapabilities() {}

  @SubscribeEvent
  static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
    // ── Tool items ───────────────────────────────────────────────────────
    // Walk all registered items; any ModifiableItem gets the registered tool caps
    // (fluid, energy, inventory — each registered by their respective modifier modules).
    for (Item item : BuiltInRegistries.ITEM) {
      if (item instanceof ModifiableItem) {
        ToolCapabilityProvider.registerFor(event, item);
      }
    }

    // ── Tank blocks as items ─────────────────────────────────────────────
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ctx) -> new TankItemFluidHandler(TinkerSmeltery.searedTank.get(), stack),
      TinkerSmeltery.searedTank.get());
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ctx) -> new TankItemFluidHandler(TinkerSmeltery.searedLantern.get(), stack),
      TinkerSmeltery.searedLantern.get());
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ctx) -> new TankItemFluidHandler(TinkerSmeltery.searedGaugeBlock.get(), stack),
      TinkerSmeltery.searedGaugeBlock.get());
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ctx) -> new TankItemFluidHandler(TinkerSmeltery.scorchedTank.get(), stack),
      TinkerSmeltery.scorchedTank.get());
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ctx) -> new TankItemFluidHandler(TinkerSmeltery.scorchedLantern.get(), stack),
      TinkerSmeltery.scorchedLantern.get());

    // ── Copper can ───────────────────────────────────────────────────────
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ctx) -> new CopperCanFluidHandler(stack),
      TinkerSmeltery.copperCan.get());
  }
}
