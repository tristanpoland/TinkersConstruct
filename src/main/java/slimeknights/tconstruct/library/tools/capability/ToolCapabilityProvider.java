package slimeknights.tconstruct.library.tools.capability;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Registry for tool item capabilities.
 * Capability providers register themselves here; the result is wired into
 * {@link RegisterCapabilitiesEvent} for each {@link slimeknights.tconstruct.library.tools.item.ModifiableItem}.
 */
public class ToolCapabilityProvider {
  private ToolCapabilityProvider() {}

  /** Registered capability providers, each returns a nullable handler for a given tool */
  private static final List<CapabilityEntry<?, ?>> ENTRIES = new ArrayList<>();

  /**
   * Registers a tool capability.
   * @param capability  The NeoForge item capability to expose
   * @param factory     Returns the handler for the given stack/tool, or null if not applicable
   */
  public static <T> void register(ItemCapability<T, Void> capability,
                                   BiFunction<ItemStack, Supplier<? extends IToolStackView>, T> factory) {
    ENTRIES.add(new CapabilityEntry<>(capability, factory));
  }

  /**
   * Wires all registered tool capabilities into the event for the given item.
   * Call once per tool item inside a {@link RegisterCapabilitiesEvent} handler.
   */
  @SuppressWarnings("unchecked")
  public static void registerFor(RegisterCapabilitiesEvent event, Item item) {
    for (CapabilityEntry<?, ?> entry : ENTRIES) {
      ((CapabilityEntry<Object, Void>) entry).wire(event, item);
    }
  }

  /** Interface matching the old IToolCapabilityProvider, kept for back-compat with add-ons */
  @FunctionalInterface
  public interface IToolCapabilityProvider {
    /** Returns the capability value for this tool, or null if not applicable */
    @Nullable
    <T> T getCapability(IToolStackView tool, ItemCapability<T, Void> cap);
  }

  private record CapabilityEntry<T, C>(
    ItemCapability<T, C> capability,
    BiFunction<ItemStack, Supplier<? extends IToolStackView>, T> factory
  ) {
    void wire(RegisterCapabilitiesEvent event, Item item) {
      event.registerItem(capability, (stack, ctx) -> {
        Supplier<IToolStackView> toolSupplier = () -> ToolStack.from(stack);
        return factory.apply(stack, toolSupplier);
      }, item);
    }
  }
}
