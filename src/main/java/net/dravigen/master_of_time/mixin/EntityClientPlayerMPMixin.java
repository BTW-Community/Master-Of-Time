package net.dravigen.master_of_time.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dravigen.master_of_time.MasterOfTimeAddon.*;

@Mixin(EntityClientPlayerMP.class)
public abstract class EntityClientPlayerMPMixin extends EntityPlayerSP {
	
	@Unique
	private boolean iKeyPressed = false;
	@Unique
	private boolean dKeyPressed = false;
	@Unique
	private float prevSpeed = 1;
	
	public EntityClientPlayerMPMixin(Minecraft par1Minecraft, World par2World, Session par3Session, int par4) {
		super(par1Minecraft, par2World, par3Session, par4);
	}
	
	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void keyBindInputUpdate(CallbackInfo ci) {
		if (step) {
			worldSpeedModifier = prevSpeed;
			step = false;
		}
		
		if (this.mc.isSingleplayer() && MinecraftServer.getServer() != null) {
			if (this.mc.currentScreen == null) {
				if (reset_time_speed_key.isPressed()) {
					setTickSpeed(1, this);
					this.sendChatToPlayer(ChatMessageComponent.createFromTranslationKey("mot.reset"));
				}
				
				if (upSpeedKey.isPressed() && !iKeyPressed) {
					iKeyPressed = true;
					
					setTickSpeed(upSpeedValue, this);
					sendTickRateMsg(this, worldSpeedModifier);
				}
				
				if (this.getData(PLAYER_OP)) {
					if (freeze_time_speed_key.isPressed()) {
						setTickSpeed(0, this);
						
						this.sendChatToPlayer(ChatMessageComponent.createFromTranslationKey("mot.freeze"));
					}
					
					if (downSpeedKey.isPressed() && !iKeyPressed) {
						iKeyPressed = true;
						setTickSpeed(downSpeedValue, this);
						
						sendTickRateMsg(this, worldSpeedModifier);
					}
					
					if (step_time_key.isPressed() && worldSpeedModifier == 0 && MinecraftServer.getServer() != null) {
						prevSpeed = 0;
						worldSpeedModifier = 1;
						step = true;
						this.sendChatToPlayer(ChatMessageComponent.createFromTranslationKey("mot.step"));
					}
				}
				
				if (!upSpeedKey.isPressed() && !downSpeedKey.isPressed()) {
					iKeyPressed = false;
				}
			}
		}
	}
}

