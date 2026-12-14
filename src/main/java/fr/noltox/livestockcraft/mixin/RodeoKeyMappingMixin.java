package fr.noltox.livestockcraft.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import fr.noltox.livestockcraft.client.RodeoKeyMappings;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if fabric {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
//?}

@Mixin(KeyMapping.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@SuppressWarnings("PMD.UnusedPrivateMethod")
public class RodeoKeyMappingMixin {

	@Inject(method = "set", at = @At("HEAD"), cancellable = true)
	private static void livestockcraft$onKeyState(InputConstants.Key input, boolean down, CallbackInfo ci) {
		if (RodeoKeyMappings.onKeyState(input, down)) {
			ci.cancel();
		}
	}

	@Inject(method = "click", at = @At("HEAD"), cancellable = true)
	private static void livestockcraft$onClick(InputConstants.Key input, CallbackInfo ci) {
		if (RodeoKeyMappings.consumesClick(input)) {
			ci.cancel();
		}
	}

	@Inject(method = "same", at = @At("HEAD"), cancellable = true)
	private void livestockcraft$allowSharedRodeoInputs(KeyMapping other, CallbackInfoReturnable<Boolean> cir) {
		boolean rodeo = RodeoKeyMappings.CATEGORY.equals(((KeyMapping) (Object) this).getCategory());
		boolean otherRodeo = RodeoKeyMappings.CATEGORY.equals(other.getCategory());
		if (rodeo != otherRodeo) {
			cir.setReturnValue(false);
		}
	}

	//? if fabric {
	// Vanilla's input lookup stores only one mapping per key on Fabric. Leave rodeo bindings in the
	// options and name lookup, and dispatch them separately so they cannot replace vanilla controls.
	@WrapOperation(method = "<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V",
		at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 1))
	private @Nullable Object livestockcraft$skipRodeoInputRegistration(Map<?, ?> map, Object key, Object value, Operation<Object> original) {
		return livestockcraft$registerOrdinaryInput(map, key, value, original);
	}

	@WrapOperation(method = "resetMapping",
		at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
	private static @Nullable Object livestockcraft$skipRodeoInputReset(Map<?, ?> map, Object key, Object value, Operation<Object> original) {
		return livestockcraft$registerOrdinaryInput(map, key, value, original);
	}

	private static @Nullable Object livestockcraft$registerOrdinaryInput(Map<?, ?> map, Object key, Object value,
		Operation<Object> original) {
		return RodeoKeyMappings.CATEGORY.equals(((KeyMapping) value).getCategory()) ? null : original.call(map, key, value);
	}
	//?}
}
