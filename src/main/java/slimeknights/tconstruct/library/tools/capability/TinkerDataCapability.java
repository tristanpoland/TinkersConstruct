package slimeknights.tconstruct.library.tools.capability;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import slimeknights.mantle.registration.object.IdAwareObject;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Stores transient modifier data on living entities (armor stat cache, etc.).
 * Non-persistent — rebuilt each time from equipment change events.
 */
public class TinkerDataCapability {
  private TinkerDataCapability() {}

  static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
    DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, TConstruct.MOD_ID);

  /** Attachment type — non-serialized, data is rebuilt from equipment events */
  public static final DeferredHolder<AttachmentType<?>, AttachmentType<Holder>> CAPABILITY =
    ATTACHMENT_TYPES.register("modifier_data", () -> AttachmentType.builder(Holder::new).build());

  /** Call from the mod constructor — registers the DeferredRegister on the mod bus. */
  public static void register(IEventBus bus) {
    ATTACHMENT_TYPES.register(bus);
  }

  /**
   * Called from {@link slimeknights.tconstruct.common.TinkerCapabilities}.
   * No entity factory registration required — data attachments are accessed via
   * {@code entity.getData(CAPABILITY.get())} without explicit factory wiring.
   */
  static void register(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
    // Data attachments don't need RegisterCapabilitiesEvent registration.
    // This method exists so TinkerCapabilities can call it symmetrically with other caps.
  }

  /** Gets the modifier data holder from an entity. Always returns a value. */
  public static Holder getData(LivingEntity entity) {
    return entity.getData(CAPABILITY.get());
  }


  /* Keys */

  /** Generic key for an arbitrary data type */
  @SuppressWarnings("unused")
  @RequiredArgsConstructor(staticName = "of")
  public static class TinkerDataKey<T> implements IdAwareObject {
    @Getter
    private final ResourceLocation id;

    @Override
    public String toString() {
      return "TinkerDataKey{" + id + '}';
    }
  }

  /** Key that can create a default instance when absent */
  public static class ComputableDataKey<T> extends TinkerDataKey<T> implements Function<TinkerDataKey<?>, T> {
    private final Supplier<T> constructor;

    private ComputableDataKey(ResourceLocation name, Supplier<T> constructor) {
      super(name);
      this.constructor = constructor;
    }

    public static <T> ComputableDataKey<T> of(ResourceLocation name, Supplier<T> constructor) {
      return new ComputableDataKey<>(name, constructor);
    }

    @Override
    public T apply(TinkerDataKey<?> key) {
      return constructor.get();
    }
  }


  /* Holder */

  public static class Holder {
    private final Map<TinkerDataKey<?>, Object> data = new IdentityHashMap<>();

    public <T> void put(TinkerDataKey<T> key, T value) {
      data.put(key, value);
    }

    public void add(TinkerDataKey<Float> key, float value) {
      float newValue = get(key, 0f) + value;
      if (newValue == 0) {
        data.remove(key);
      } else {
        data.put(key, newValue);
      }
    }

    public void remove(TinkerDataKey<?> key) {
      data.remove(key);
    }

    @SuppressWarnings("unchecked")
    public <S, T extends S> S get(TinkerDataKey<T> key, S defaultValue) {
      return (T) data.getOrDefault(key, defaultValue);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T> T get(TinkerDataKey<T> key) {
      return (T) data.get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T computeIfAbsent(TinkerDataKey<T> key, Function<TinkerDataKey<?>, T> constructor) {
      return (T) data.computeIfAbsent(key, constructor);
    }

    public <T, U extends TinkerDataKey<T> & Function<TinkerDataKey<?>, T>> T computeIfAbsent(U key) {
      return computeIfAbsent(key, key);
    }

    public boolean contains(TinkerDataKey<?> key) {
      return data.containsKey(key);
    }
  }
}
