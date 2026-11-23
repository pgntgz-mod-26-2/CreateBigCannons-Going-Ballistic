package org.hectoris919.CBCGoingBallistic.client;

import net.createmod.ponder.api.client.registration.PonderPlugin;
import net.createmod.ponder.api.client.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class GoingBallisticPonderPlugin implements PonderPlugin {
	public static final String PONDER_NAMESPACE = "cbc_going_ballistic";
	private static final Identifier POWDER_CHARGE_ID = Identifier.parse("createbigcannons:powder_charge");

	@Override
	public @NotNull String getModId() { return PONDER_NAMESPACE; }

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
		helper.forComponents(POWDER_CHARGE_ID)
				.addStoryBoard(
						"powder_charge/going_ballistic",
						GoingBallisticPowderChargeScenes::powderChargeBallistics
				);
	}
}
