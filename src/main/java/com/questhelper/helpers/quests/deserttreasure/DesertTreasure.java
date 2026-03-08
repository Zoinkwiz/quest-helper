/*
 * Copyright (c) 2020, Zoinkwiz
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.questhelper.helpers.quests.deserttreasure;

import com.questhelper.bank.banktab.BankSlotIcons;
import com.questhelper.collections.ItemCollections;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.ComplexRequirement;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.Conditions;
import com.questhelper.requirements.conditional.NpcCondition;
import com.questhelper.requirements.item.ItemOnTileRequirement;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.item.TeleportItemRequirement;
import com.questhelper.requirements.npc.NpcInteractingRequirement;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.quest.QuestRequirement;
import com.questhelper.requirements.util.LogicType;
import com.questhelper.requirements.util.Operation;
import com.questhelper.requirements.var.VarbitRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import com.questhelper.rewards.ExperienceReward;
import com.questhelper.rewards.ItemReward;
import com.questhelper.rewards.QuestPointReward;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.*;
import net.runelite.api.NullItemID;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;

import java.util.*;
import static com.questhelper.requirements.util.LogicHelper.or;

public class DesertTreasure extends BasicQuestHelper
{
	//Items Recommended
	ItemRequirement combatGear, magicCombatGear, rangedCombatGear, food, prayerPotions, restorePotions, energyOrStaminas, digTele,
		canifisTeleport, bedabinTeleport, pollnivneachTeleport, waterfallTeleport, banditCampTeleport,
		draynorTeleport, trollheimTeleport, pyramidTeleport;

	//Items Required
	ItemRequirement coins650, magicLogs12, steelBars6, moltenGlass6, ashes, charcoal, bloodRune, bones, silverBar, garlicPowder, spice, sweetTreat, spikedBoots,
		climbingBoots, faceMask, tinderbox, manyLockpicks, etchings, translation, warmKey, smokeDiamond, shadowDiamond, iceDiamond, bloodDiamond, iceGloves,
		waterSpellOrMelee, cross, ringOfVisibility, antipoison, silverPot, silverPot2, potOfBlood, potWithGarlic, potWithSpice, potComplete, fireSpells,
		spikedBootsEquipped, iceDiamondHighlighted, bloodDiamondHighlighted, smokeDiamondHighlighted,
		shadowDiamondHighlighted;

	Requirement gotBloodDiamond, hadSmokeDiamond, gotIceDiamond, killedDamis, inSmokeDungeon, inFareedRoom, litTorch1, litTorch2, litTorch3, inDraynorSewer,
		litTorch4, unlockedFareedDoor, killedFareed, talkedToRasolo, unlockedCrossChest, gotRing, inShadowDungeon, damis1Nearby, damis2Nearby, talkedToMalak,
		askedAboutKillingDessous, dessousNearby, killedDessous, gaveSweetTreat, talkedToTrollChild, killedTrolls, inTrollArea, inPath, killedKamil, onIcePath,
		onIceBridge, smashedIce1, freedTrolls, placedBlood, placedIce, placedSmoke, placedShadow, inFloor1, inFloor2, inFloor3, inFloor4, inAzzRoom;

	DetailedQuestStep talkToArchaeologist, talkToExpert, talkToExpertAgain, bringTranslationToArchaeologist, talkToArchaeologistAgainAfterTranslation,
		buyDrink, talkToBartender, talkToEblis, bringItemsToEblis, talkToEblisAtMirrors, enterSmokeDungeon, lightTorch1, lightTorch2, lightTorch3,
		lightTorch4, openChest, useWarmKey, enterFareedRoom, killFareed, talkToRasolo, giveSweetTreatToTroll, talkToMalak, askAboutKillingDessous,
		talkToRuantun, blessPot, talkToMalakWithPot, addSpice, addPowder, addPowderToFinish, usePotOnGrave, killDessous, talkToMalakForDiamond,
		getCross, returnCross, enterShadowDungeon, waitForDamis, killDamis1, killDamis2, pickUpShadowDiamond, talkToChildTroll, enterIceGate, enterTrollCave,
		killKamil, climbOnToLedge, goThroughPathGate, breakIce1, breakIce2, talkToTrolls, talkToChildTrollAfterFreeing, placeBlood, placeShadow,
		placeSmoke, placeIce, enterPyramid, goDownFromFirstFloor, goDownFromSecondFloor, goDownFromThirdFloor, enterMiddleOfPyramid, talkToAzz;

	ObjectStep enterSewer;

	NpcStep killIceTrolls;

	ConditionalStep getSmokeDiamond, getBloodDiamond, getIceDiamond, getShadowDiamond, getDiamonds;

	//Zones
	Zone smokeDungeon, fareedRoom, shadowDungeon, draynorSewer, trollArea, path1, path2, icePath, iceBridge, floor1, floor2, floor3, floor4, azzRoom;

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupConditions();
		setupSteps();
		Map<Integer, QuestStep> steps = new HashMap<>();

		steps.put(0, talkToArchaeologist);
		steps.put(1, talkToExpert);
		steps.put(2, talkToExpertAgain);
		steps.put(3, talkToExpertAgain);
		steps.put(4, bringTranslationToArchaeologist);
		steps.put(5, talkToArchaeologistAgainAfterTranslation);
		steps.put(6, buyDrink);
		steps.put(7, talkToBartender);
		steps.put(8, talkToEblis);
		steps.put(9, bringItemsToEblis);
		steps.put(10, talkToEblisAtMirrors);

		getSmokeDiamond = new ConditionalStep(this, enterSmokeDungeon);
		getSmokeDiamond.addStep(new Conditions(inFareedRoom), killFareed);
		getSmokeDiamond.addStep(new Conditions(inSmokeDungeon, unlockedFareedDoor), enterFareedRoom);
		getSmokeDiamond.addStep(new Conditions(inSmokeDungeon, warmKey), useWarmKey);
		getSmokeDiamond.addStep(new Conditions(inSmokeDungeon, litTorch1, litTorch2, litTorch3, litTorch4), openChest);
		getSmokeDiamond.addStep(new Conditions(inSmokeDungeon, litTorch1, litTorch2, litTorch3), lightTorch4);
		getSmokeDiamond.addStep(new Conditions(inSmokeDungeon, litTorch1, litTorch2), lightTorch3);
		getSmokeDiamond.addStep(new Conditions(inSmokeDungeon, litTorch1), lightTorch2);
		getSmokeDiamond.addStep(inSmokeDungeon, lightTorch1);

		getSmokeDiamond.setLockingCondition(killedFareed);

		getShadowDiamond = new ConditionalStep(this, talkToRasolo);
		getShadowDiamond.addStep(damis2Nearby, killDamis2);
		getShadowDiamond.addStep(damis1Nearby, killDamis1);
		getShadowDiamond.addStep(inShadowDungeon, waitForDamis);
		getShadowDiamond.addStep(gotRing, enterShadowDungeon);
		getShadowDiamond.addStep(unlockedCrossChest, returnCross);
		getShadowDiamond.addStep(talkedToRasolo, getCross);
		getShadowDiamond.setLockingCondition(killedDamis);

		getBloodDiamond = new ConditionalStep(this, talkToMalak);
		getBloodDiamond.addStep(killedDessous, talkToMalakForDiamond);
		getBloodDiamond.addStep(dessousNearby, killDessous);
		getBloodDiamond.addStep(potComplete, usePotOnGrave);
		getBloodDiamond.addStep(potWithGarlic, addSpice);
		getBloodDiamond.addStep(potWithSpice, addPowderToFinish);
		getBloodDiamond.addStep(potOfBlood, addPowder);
		getBloodDiamond.addStep(silverPot2, talkToMalakWithPot);
		getBloodDiamond.addStep(silverPot, blessPot);
		getBloodDiamond.addStep(new Conditions(askedAboutKillingDessous, inDraynorSewer), talkToRuantun);
		getBloodDiamond.addStep(askedAboutKillingDessous, enterSewer);
		getBloodDiamond.addStep(talkedToMalak, askAboutKillingDessous);
		getBloodDiamond.setLockingCondition(gotBloodDiamond);

		getIceDiamond = new ConditionalStep(this, giveSweetTreatToTroll);
		getIceDiamond.addStep(new Conditions(onIceBridge, freedTrolls), talkToTrolls);
		getIceDiamond.addStep(new Conditions(freedTrolls), talkToChildTrollAfterFreeing);
		getIceDiamond.addStep(new Conditions(onIceBridge, killedKamil, smashedIce1), breakIce2);
		getIceDiamond.addStep(new Conditions(onIceBridge, killedKamil), breakIce1);
		getIceDiamond.addStep(new Conditions(onIcePath, killedKamil), goThroughPathGate);
		getIceDiamond.addStep(new Conditions(inPath, killedKamil), climbOnToLedge);
		getIceDiamond.addStep(inPath, killKamil);
		getIceDiamond.addStep(new Conditions(killedTrolls, inTrollArea), enterTrollCave);
		getIceDiamond.addStep(inTrollArea, killIceTrolls);
		getIceDiamond.addStep(talkedToTrollChild, enterIceGate);
		getIceDiamond.addStep(gaveSweetTreat, talkToChildTroll);
		getIceDiamond.setLockingCondition(gotIceDiamond);

		ConditionalStep pickUpDiamonds = new ConditionalStep(this, pickUpShadowDiamond);
		Conditions diamondNearby = or(new ItemOnTileRequirement(shadowDiamond));

		getDiamonds = new ConditionalStep(this, getSmokeDiamond);
		getDiamonds.addStep(diamondNearby, pickUpDiamonds);
		getDiamonds.addStep(new Conditions(hadSmokeDiamond, killedDamis, gotBloodDiamond), getIceDiamond);
		getDiamonds.addStep(new Conditions(hadSmokeDiamond, killedDamis), getBloodDiamond);
		getDiamonds.addStep(killedFareed, getShadowDiamond);

		steps.put(11, getDiamonds);

		ConditionalStep placeDiamonds = new ConditionalStep(this, placeBlood);
		placeDiamonds.addStep(new Conditions(placedBlood, placedSmoke, placedIce), placeShadow);
		placeDiamonds.addStep(new Conditions(placedBlood, placedSmoke), placeIce);
		placeDiamonds.addStep(placedBlood, placeSmoke);

		steps.put(12, placeDiamonds);

		ConditionalStep finishQuest = new ConditionalStep(this, enterPyramid);
		finishQuest.addStep(inAzzRoom, talkToAzz);
		finishQuest.addStep(inFloor4, enterMiddleOfPyramid);
		finishQuest.addStep(inFloor3, goDownFromThirdFloor);
		finishQuest.addStep(inFloor2, goDownFromSecondFloor);
		finishQuest.addStep(inFloor1, goDownFromFirstFloor);

		steps.put(13, finishQuest);
		steps.put(14, finishQuest);

		return steps;
	}

	@Override
	protected void setupRequirements()
	{
		coins650 = new ItemRequirement("Coins", ItemCollections.COINS, 650);
		magicLogs12 = new ItemRequirement("Magic logs (can be noted)", ItemID.MAGIC_LOGS, 12);
		magicLogs12.addAlternates(ItemID.Cert.MAGIC_LOGS);
		steelBars6 = new ItemRequirement("Steel bar (can be noted)", ItemID.STEEL_BAR, 6);
		steelBars6.addAlternates(ItemID.Cert.STEEL_BAR);
		moltenGlass6 = new ItemRequirement("Molten glass (can be noted)", ItemID.MOLTEN_GLASS, 6);
		moltenGlass6.addAlternates(ItemID.Cert.MOLTEN_GLASS);
		ashes = new ItemRequirement("Ashes", ItemID.ASHES);
		charcoal = new ItemRequirement("Charcoal", ItemID.CHARCOAL);
		bloodRune = new ItemRequirement("Blood rune", ItemID.BLOODRUNE);
		bones = new ItemRequirement("Bones", ItemID.BONES);
		silverBar = new ItemRequirement("Silver bar", ItemID.SILVER_BAR);
		garlicPowder = new ItemRequirement("Garlic powder", ItemID.FD_CRUSHED_GARLIC);
		garlicPowder.setHighlightInInventory(true);
		garlicPowder.setTooltip("Use a pestle and mortar on a garlic to make powder");
		spice = new ItemRequirement("Spice", ItemID.SPICESPOT);
		spice.setHighlightInInventory(true);

		sweetTreat = new ItemRequirement("Sweet Treat, e.g. Cake", ItemCollections.TROLL_CHILD_SWEET_TREAT);
		sweetTreat.setDisplayMatchedItemName(true);
		sweetTreat.setHighlightInInventory(true);

		spikedBoots = new ItemRequirement("Spiked boots", ItemID.DEATH_SPIKEDBOOTS).isNotConsumed();
		spikedBoots.setTooltip("Bring Dunstan in Burthorpe climbing boots and an iron bar to make these");

		spikedBootsEquipped = spikedBoots.equipped();

		climbingBoots = new ItemRequirement("Climbing boots", ItemCollections.CLIMBING_BOOTS).isNotConsumed();
		faceMask = new ItemRequirement("Facemask (or other face covering)", ItemID.SLAYER_FACEMASK).equipped().isNotConsumed();
		faceMask.setTooltip("Slayer mask and gas mask can also be used.");
		faceMask.addAlternates(ItemID.SLAYER_FACEMASK, ItemID.SLAYER_HELM, ItemID.SLAYER_HELM_I, ItemID.SW_SLAYER_HELM_I, ItemID.GASMASK);
		faceMask.setDisplayMatchedItemName(true);

		tinderbox = new ItemRequirement("Tinderbox", ItemID.TINDERBOX).isNotConsumed();
		manyLockpicks = new ItemRequirement("Many lockpicks", ItemID.LOCKPICK, -1);
		etchings = new ItemRequirement("Etchings", ItemID.FOUR_DIAMONDS_ETCHINGS);
		etchings.setTooltip("You can get another from the Archaeologist in the Bedabin Camp");
		translation = new ItemRequirement("Translation", ItemID.FOUR_DIAMONDS_TRANSLATION_PRIMER);
		translation.setTooltip("You can get another from the Archaeological expert in the Exam Centre");

		warmKey = new ItemRequirement("Warm key", ItemID.FD_FIREKEY);
		warmKey.setHighlightInInventory(true);

		smokeDiamond = new ItemRequirement("Smoke diamond", ItemID.FD_DIAMOND_FIRE);
		smokeDiamond.setTooltip("You can get another from the room you killed Fareed in inside the Smoke Dungeon");
		shadowDiamond = new ItemRequirement("Shadow diamond", ItemID.FD_DARK_DIAMOND);
		shadowDiamond.setTooltip("You can get another from the east room of the Shadow Dungeon");

		iceDiamond = new ItemRequirement("Ice diamond", ItemID.FD_ICEDIAMOND);
		iceDiamond.setTooltip("You can get another from the Troll Child north of Trollheim");
		bloodDiamond = new ItemRequirement("Blood diamond", ItemID.FD_BLOOD_DIAMOND);
		bloodDiamond.setTooltip("You can get another from Malak in Canifis");

		smokeDiamondHighlighted = new ItemRequirement("Smoke diamond", ItemID.FD_DIAMOND_FIRE).highlighted();
		smokeDiamondHighlighted.setTooltip("You can get another from the room you killed Fareed in inside the Smoke Dungeon");
		shadowDiamondHighlighted = new ItemRequirement("Shadow diamond", ItemID.FD_DARK_DIAMOND).highlighted();
		shadowDiamondHighlighted.setTooltip("You can get another from the east room of the Shadow Dungeon");

		iceDiamondHighlighted = new ItemRequirement("Ice diamond", ItemID.FD_ICEDIAMOND).highlighted();
		iceDiamondHighlighted.setTooltip("You can get another from the Troll Child north of Trollheim");
		bloodDiamondHighlighted = new ItemRequirement("Blood diamond", ItemID.FD_BLOOD_DIAMOND).highlighted();
		bloodDiamondHighlighted.setTooltip("You can get another from Malak in Canifis");

		iceGloves = new ItemRequirement("Ice gloves/smiths gloves(i)", ItemID.ICE_GLOVES).equipped().isNotConsumed();
		iceGloves.setTooltip("to be able to wield a weapon against Fareed if not using water spells with runes only");
		iceGloves.addAlternates(ItemID.SMITHING_UNIFORM_GLOVES_ICE);

		waterSpellOrMelee = new ItemRequirement("Magic combat gear with water spells or melee gear", -1, -1);
		waterSpellOrMelee.setDisplayItemId(ItemID.WATERRUNE);

		cross = new ItemRequirement("Gilded cross", ItemID.FD_SWORD_CROSS);
		cross.setTooltip("You can get another from the chest in the south of the Bandit Camp");

		ringOfVisibility = new ItemRequirement("Ring of visibility", ItemID.FD_RING_VISIBILITY, 1, true).isNotConsumed();
		ringOfVisibility.setTooltip("You can get another from Rasolo south of Baxtorian Falls");

		antipoison = new ItemRequirement("Antipoisons", ItemCollections.ANTIPOISONS);

		silverPot = new ItemRequirement("Silver pot", ItemID.FD_SILVER_POT);
		silverPot2 = new ItemRequirement("Blessed pot", ItemID.FD_SILVER_POT_BLESSED);
		potOfBlood = new ItemRequirement("Blessed pot", ItemID.FD_SILVER_POT_BLOOD_BLESSED);
		potOfBlood.setHighlightInInventory(true);
		potWithGarlic = new ItemRequirement("Blessed pot", ItemID.FD_SILVER_POT_BLOOD_GARLIC_BLESSED);
		potWithGarlic.setHighlightInInventory(true);
		potWithSpice = new ItemRequirement("Blessed pot", ItemID.FD_SILVER_POT_BLOOD_SPICED_BLESSED);
		potWithSpice.setHighlightInInventory(true);

		potComplete = new ItemRequirement("Blessed pot", ItemID.FD_SILVER_POT_BLOOD_GARLIC_SPICED_BLESSED);
		potComplete.setHighlightInInventory(true);

		fireSpells = new ItemRequirement("Fire spells", -1, -1);
		fireSpells.setDisplayItemId(ItemID.FIRERUNE);

		combatGear = new ItemRequirement("Decent combat gear", -1, -1);
		combatGear.setDisplayItemId(BankSlotIcons.getCombatGear());
		magicCombatGear = new ItemRequirement("Magic combat gear", -1, -1);
		magicCombatGear.setDisplayItemId(BankSlotIcons.getMagicCombatGear());
		rangedCombatGear = new ItemRequirement("Ranged combat gear", -1, -1);
		rangedCombatGear.setDisplayItemId(BankSlotIcons.getRangedCombatGear());
		food = new ItemRequirement("Food", ItemCollections.GOOD_EATING_FOOD, -1);
		digTele = new ItemRequirement("Digsite pendant/teleport", ItemCollections.DIGSITE_PENDANTS);
		digTele.addAlternates(ItemID.TELEPORTSCROLL_DIGSITE);
		prayerPotions = new ItemRequirement("Prayer potions", ItemCollections.PRAYER_POTIONS);
		restorePotions = new ItemRequirement("Restore potions", ItemCollections.RESTORE_POTIONS);
		restorePotions.addAlternates(ItemCollections.SUPER_RESTORE_POTIONS);
		energyOrStaminas = new ItemRequirement("Energy/Stamina potions", ItemCollections.RUN_RESTORE_ITEMS);

		// Teleports
		canifisTeleport = new TeleportItemRequirement("Teleport to Canifis. Fairy Ring (CKS), Fenkenstrain's teleport", ItemCollections.FAIRY_STAFF);
		canifisTeleport.addAlternates(ItemID.TELETAB_FENK);
		bedabinTeleport = new TeleportItemRequirement("Teleport to Bedabin Camp. Fairy Ring (BIQ), Camulet", ItemCollections.FAIRY_STAFF);
		bedabinTeleport.addAlternates(ItemID.CAMULET);
		pollnivneachTeleport = new TeleportItemRequirement("Teleport to Pollnivneach. Pollnivneach house teleport", ItemID.NZONE_TELETAB_POLLNIVNEACH);
		waterfallTeleport = new TeleportItemRequirement("Teleport to the Waterfall. Skills necklace (Fishing Guild [1]), Games necklace (Barbarian Outpost [2])", ItemCollections.SKILLS_NECKLACES);
		waterfallTeleport.addAlternates(ItemCollections.GAMES_NECKLACES);
		banditCampTeleport = new TeleportItemRequirement("Teleport to Bandit Camp (desert). Fairy Ring (BIQ), Camulet", ItemCollections.FAIRY_STAFF);
		banditCampTeleport.addAlternates(ItemID.CAMULET);
		draynorTeleport = new TeleportItemRequirement("Teleport to Draynor Village. Amulet of Glory (Draynor Village [3]), Draynor Manor Teleport", ItemCollections.AMULET_OF_GLORIES);
		draynorTeleport.addAlternates(ItemID.TELETAB_DRAYNOR);
		trollheimTeleport = new TeleportItemRequirement("Teleport to Trollheim. Trollheim teleport, Ghommal's hilt (any tier)", ItemID.NZONE_TELETAB_TROLLHEIM);
		trollheimTeleport.addAlternates(ItemCollections.GHOMMALS_HILT);
		pyramidTeleport = new TeleportItemRequirement("Teleport to Jaldraocht Pyramid. Camulet, Pollnivneach house teleport", ItemID.CAMULET);
		pyramidTeleport.addAlternates(ItemID.NZONE_TELETAB_POLLNIVNEACH);
	}

	@Override
	protected void setupZones()
	{
		smokeDungeon = new Zone(new WorldPoint(3199, 9345, 0), new WorldPoint(3328, 9412, 0));
		fareedRoom = new Zone(new WorldPoint(3305, 9360, 0), new WorldPoint(3326, 9393, 0));
		shadowDungeon = new Zone(new WorldPoint(2624, 5051, 0), new WorldPoint(2757, 5125, 0));
		draynorSewer = new Zone(new WorldPoint(3078, 9641, 0), new WorldPoint(3129, 9699, 0));
		trollArea = new Zone(new WorldPoint(2839, 3716, 0), new WorldPoint(2868, 3741, 0));
		path1 = new Zone(new WorldPoint(2872, 3714, 0), new WorldPoint(2903, 3771, 0));
		path2 = new Zone(new WorldPoint(2817, 3748, 0), new WorldPoint(2892, 3869, 0));
		icePath = new Zone(new WorldPoint(2830, 3785, 1), new WorldPoint(2870, 3825, 1));
		iceBridge = new Zone(new WorldPoint(2823, 3807, 2), new WorldPoint(2855, 3812, 2));
		floor1 = new Zone(new WorldPoint(2893, 4944, 3), new WorldPoint(2931, 4973, 3));
		floor2 = new Zone(new WorldPoint(2823, 4936, 2), new WorldPoint(2874, 4977, 2));

		floor3 = new Zone(new WorldPoint(2758, 4935, 1), new WorldPoint(2811, 4980, 1));
		floor4 = new Zone(new WorldPoint(3186, 9269, 0), new WorldPoint(3266, 9339, 0));
		azzRoom = new Zone(new WorldPoint(3227, 9310, 0), new WorldPoint(3239, 9323, 0));
	}

	public void setupConditions()
	{
		// Given all items, 392 = 1;
		killedDamis = new VarbitRequirement(VarbitID.FD_SHADOWWARRIOR_QUEST, 5);
		hadSmokeDiamond = new Conditions(true, smokeDiamond);
		gotIceDiamond = new Conditions(true, iceDiamond);
		gotBloodDiamond = new VarbitRequirement(VarbitID.FDVW_SUBQUEST, 4);
		inSmokeDungeon = new ZoneRequirement(smokeDungeon);
		inFareedRoom = new ZoneRequirement(fareedRoom);
		litTorch1 = new VarbitRequirement(VarbitID.FD_TORCH_COUNT1, 1);
		litTorch2 = new VarbitRequirement(VarbitID.FD_TORCH_COUNT2, 1);
		litTorch3 = new VarbitRequirement(VarbitID.FD_TORCH_COUNT4, 1);
		litTorch4 = new VarbitRequirement(VarbitID.FD_TORCH_COUNT3, 1);
		unlockedFareedDoor = new VarbitRequirement(VarbitID.FD_FIREWARGATE, 1);
		killedFareed = new VarbitRequirement(VarbitID.FD_KILLED_FIREWARRIOR, 1);
		talkedToRasolo = new VarbitRequirement(VarbitID.FD_SHADOWWARRIOR_QUEST, 2);
		gotRing = new VarbitRequirement(VarbitID.FD_SHADOWWARRIOR_QUEST, 3, Operation.GREATER_EQUAL);

		unlockedCrossChest = new VarbitRequirement(VarbitID.FD_BANDITCHEST_DISARMED, 1);

		inShadowDungeon = new ZoneRequirement(shadowDungeon);

		damis1Nearby = new NpcInteractingRequirement(NpcID.FD_DAMIS_NORMAL);
		damis2Nearby = new NpcInteractingRequirement(NpcID.FD_DAMIS_TOUGHER);
		// 385 0->1, in Damis spawn area?

		talkedToMalak = new VarbitRequirement(VarbitID.FDVW_SUBQUEST, 1);
		askedAboutKillingDessous = new VarbitRequirement(VarbitID.FDVW_SUBQUEST, 2);

		inDraynorSewer = new ZoneRequirement(draynorSewer);

		dessousNearby = new NpcCondition(NpcID.BLOODDIAMOND_VAMPIREWARRIOR);

		killedDessous = new VarbitRequirement(VarbitID.FDVW_SUBQUEST, 3);

		gaveSweetTreat = new VarbitRequirement(VarbitID.FD_ICEWARRIOR_SUBQUEST, 1);
		talkedToTrollChild = new VarbitRequirement(VarbitID.FD_ICEWARRIOR_SUBQUEST, 2, Operation.GREATER_EQUAL);
		// Killed kamil also results in 377 0->1
		killedKamil = new VarbitRequirement(VarbitID.FD_ICEWARRIOR_SUBQUEST, 3, Operation.GREATER_EQUAL);
		freedTrolls = new VarbitRequirement(VarbitID.FD_ICEWARRIOR_SUBQUEST, 4);
		gotIceDiamond = new VarbitRequirement(VarbitID.FD_ICEWARRIOR_SUBQUEST, 5);

		killedTrolls = new VarbitRequirement(VarbitID.FD_ICEWARRIOR_TROLLSKILLED, 5);

		inTrollArea = new ZoneRequirement(trollArea);
		inPath = new ZoneRequirement(path1, path2);
		onIcePath = new ZoneRequirement(icePath);
		onIceBridge = new ZoneRequirement(iceBridge);

		smashedIce1 = new VarbitRequirement(VarbitID.FD_ICEWARRIOR_DADFREE, 1);

		placedSmoke = new VarbitRequirement(VarbitID.FD_COLUMN_FIRE, 1);
		placedShadow = new VarbitRequirement(VarbitID.FD_COLUMN_SHADOW, 1);
		placedIce = new VarbitRequirement(VarbitID.FD_COLUMN_ICE, 1);
		placedBlood = new VarbitRequirement(VarbitID.FD_COLUMN_BLOOD, 1);

		inFloor1 = new ZoneRequirement(floor1);
		inFloor2 = new ZoneRequirement(floor2);
		inFloor3 = new ZoneRequirement(floor3);
		inFloor4 = new ZoneRequirement(floor4);
		inAzzRoom = new ZoneRequirement(azzRoom);
	}

	public void setupSteps()
	{
		var pathSmokeDungeonTorch1 = List.of(
			new WorldPoint(3205, 9379, 0),
			new WorldPoint(3212, 9377, 0),
			new WorldPoint(3216, 9374, 0),
			new WorldPoint(3219, 9373, 0),
			new WorldPoint(3223, 9384, 0),
			new WorldPoint(3228, 9388, 0),
			new WorldPoint(3228, 9393, 0),
			new WorldPoint(3237, 9401, 0),
			new WorldPoint(3272, 9399, 0),
			new WorldPoint(3275, 9393, 0),
			new WorldPoint(3272, 9386, 0),
			new WorldPoint(3273, 9379, 0),
			new WorldPoint(3282, 9378, 0),
			new WorldPoint(3277, 9366, 0),
			new WorldPoint(3272, 9363, 0),
			new WorldPoint(3278, 9352, 0),
			new WorldPoint(3291, 9361, 0),
			new WorldPoint(3293, 9375, 0),
			new WorldPoint(3302, 9386, 0),
			new WorldPoint(3302, 9397, 0),
			new WorldPoint(3305, 9400, 0),
			new WorldPoint(3320, 9400, 0),
			new WorldPoint(3323, 9398, 0)
		);

		var pathSmokeDungeonTorch2 = List.of(
			new WorldPoint(3323, 9398, 0),
			new WorldPoint(3320, 9400, 0),
			new WorldPoint(3305, 9400, 0),
			new WorldPoint(3302, 9397, 0),
			new WorldPoint(3302, 9386, 0),
			new WorldPoint(3300, 9383, 0),
			new WorldPoint(3301, 9378, 0),
			new WorldPoint(3303, 9376, 0),
			new WorldPoint(3300, 9355, 0),
			new WorldPoint(3308, 9351, 0),
			new WorldPoint(3319, 9352, 0),
			new WorldPoint(3321, 9355, 0)
		);

		var pathSmokeDungeonTorch3 = List.of(
			new WorldPoint(3321, 9355, 0),
			new WorldPoint(3319, 9352, 0),
			new WorldPoint(3308, 9351, 0),
			new WorldPoint(3300, 9355, 0),
			new WorldPoint(3302, 9367, 0),
			new WorldPoint(3297, 9372, 0),
			new WorldPoint(3292, 9372, 0),
			new WorldPoint(3291, 9361, 0),
			new WorldPoint(3278, 9352, 0),
			new WorldPoint(3272, 9363, 0),
			new WorldPoint(3277, 9366, 0),
			new WorldPoint(3282, 9378, 0),
			new WorldPoint(3273, 9379, 0),
			new WorldPoint(3272, 9386, 0),
			new WorldPoint(3275, 9393, 0),
			new WorldPoint(3272, 9399, 0),
			new WorldPoint(3237, 9401, 0),
			new WorldPoint(3227, 9396, 0),
			new WorldPoint(3218, 9399, 0),
			new WorldPoint(3212, 9403, 0),
			new WorldPoint(3210, 9401, 0),
			new WorldPoint(3207, 9395, 0)
		);

		var pathSmokeDungeonTorch4 = List.of(
			new WorldPoint(3207, 9395, 0),
			new WorldPoint(3210, 9401, 0),
			new WorldPoint(3212, 9403, 0),
			new WorldPoint(3218, 9399, 0),
			new WorldPoint(3227, 9396, 0),
			new WorldPoint(3228, 9393, 0),
			new WorldPoint(3228, 9388, 0),
			new WorldPoint(3223, 9384, 0),
			new WorldPoint(3219, 9373, 0),
			new WorldPoint(3216, 9361, 0),
			new WorldPoint(3211, 9351, 0),
			new WorldPoint(3204, 9350, 0)
		);

		var pathSmokeDungeonChest = List.of(
			new WorldPoint(3204, 9350, 0),
			new WorldPoint(3215, 9350, 0),
			new WorldPoint(3223, 9347, 0),
			new WorldPoint(3227, 9354, 0),
			new WorldPoint(3237, 9363, 0),
			new WorldPoint(3248, 9364, 0)
		);

		var pathSmokeDungeonFareed = List.of(
			new WorldPoint(3248, 9364, 0),
			new WorldPoint(3236, 9364, 0),
			new WorldPoint(3235, 9372, 0),
			new WorldPoint(3238, 9379, 0),
			new WorldPoint(3238, 9391, 0),
			new WorldPoint(3232, 9397, 0),
			new WorldPoint(3237, 9401, 0),
			new WorldPoint(3272, 9399, 0),
			new WorldPoint(3275, 9393, 0),
			new WorldPoint(3272, 9386, 0),
			new WorldPoint(3273, 9379, 0),
			new WorldPoint(3282, 9378, 0),
			new WorldPoint(3277, 9366, 0),
			new WorldPoint(3272, 9363, 0),
			new WorldPoint(3278, 9352, 0),
			new WorldPoint(3291, 9361, 0),
			new WorldPoint(3292, 9372, 0),
			new WorldPoint(3297, 9372, 0),
			new WorldPoint(3302, 9373, 0),
			new WorldPoint(3304, 9375, 0)
		);

		var pathShadowDungeonDamis = List.of(
			new WorldPoint(2629, 5072, 0),
			new WorldPoint(2637, 5068, 0),
			new WorldPoint(2638, 5065, 0),
			new WorldPoint(2648, 5064, 0),
			new WorldPoint(2654, 5062, 0),
			new WorldPoint(2658, 5066, 0),
			new WorldPoint(2663, 5065, 0),
			new WorldPoint(2665, 5062, 0),
			new WorldPoint(2670, 5060, 0),
			new WorldPoint(2678, 5060, 0),
			new WorldPoint(2681, 5070, 0),
			new WorldPoint(2680, 5079, 0),
			new WorldPoint(2676, 5086, 0),
			new WorldPoint(2676, 5089, 0),
			new WorldPoint(2678, 5090, 0),
			new WorldPoint(2681, 5091, 0),
			new WorldPoint(2681, 5097, 0),
			new WorldPoint(2678, 5099, 0),
			new WorldPoint(2678, 5113, 0),
			new WorldPoint(2683, 5113, 0),
			new WorldPoint(2688, 5110, 0),
			new WorldPoint(2692, 5110, 0),
			new WorldPoint(2693, 5100, 0),
			new WorldPoint(2695, 5095, 0),
			new WorldPoint(2695, 5090, 0),
			new WorldPoint(2692, 5088, 0),
			new WorldPoint(2692, 5078, 0),
			new WorldPoint(2693, 5075, 0),
			new WorldPoint(2692, 5071, 0),
			new WorldPoint(2693, 5066, 0),
			new WorldPoint(2693, 5061, 0),
			new WorldPoint(2701, 5061, 0),
			new WorldPoint(2705, 5065, 0),
			new WorldPoint(2710, 5065, 0),
			new WorldPoint(2712, 5061, 0),
			new WorldPoint(2721, 5061, 0),
			new WorldPoint(2721, 5067, 0),
			new WorldPoint(2719, 5070, 0),
			new WorldPoint(2721, 5071, 0),
			new WorldPoint(2725, 5072, 0),
			new WorldPoint(2730, 5072, 0),
			new WorldPoint(2734, 5074, 0),
			new WorldPoint(2743, 5105, 0),
			new WorldPoint(2746, 5108, 0),
			new WorldPoint(2745, 5114, 0),
			new WorldPoint(2742, 5115, 0),
			new WorldPoint(2738, 5114, 0),
			new WorldPoint(2739, 5112, 0)
		);

		talkToArchaeologist = new NpcStep(this, NpcID.FOURDIAMONDS_INDIANA_VIS, new WorldPoint(3177, 3043, 0), "WARNING - IMPORTANT NOTE: At any point a Diamond of Azzanadra is in your inventory, a level 95 Stranger may appear and attack you with a poisoned dragon dagger.\n\n"+
										  "Talk to the Archaeologist in the Bedabin Camp. You can use the flying carpet service from the Shantay Pass to get here.");
		talkToArchaeologist.addDialogStep("Do you have any quests?");
		talkToArchaeologist.addDialogStep("Yes.");
		talkToArchaeologist.addDialogStep("Yes, I'll help you.");
		talkToArchaeologist.addTeleport(bedabinTeleport);

		talkToExpert = new NpcStep(this, NpcID.ARCHAEOLOGICAL_EXPERT, new WorldPoint(3359, 3334, 0),
			"Talk to the Terry Balando in the Exam Centre found south-east of Varrock, directly south of the Digsite.", etchings);
		talkToExpert.addDialogStep("Ask about the Desert Treasure quest.");
		talkToExpert.addTeleport(digTele);

		talkToExpertAgain = new NpcStep(this, NpcID.ARCHAEOLOGICAL_EXPERT, new WorldPoint(3359, 3334, 0),
			"Talk to the Terry Balando again.");
		talkToExpertAgain.addDialogStep("Ask about the Desert Treasure quest.");

		bringTranslationToArchaeologist = new NpcStep(this, NpcID.FOURDIAMONDS_INDIANA_VIS, new WorldPoint(3177, 3043, 0),
			"Bring the translation to the Archaeologist in the Bedabin Camp.", translation);
		bringTranslationToArchaeologist.addDialogStep("Don't read book");
		talkToArchaeologistAgainAfterTranslation = new NpcStep(this, NpcID.FOURDIAMONDS_INDIANA_VIS, new WorldPoint(3177, 3043, 0), "Talk to the Archaeologist again.");
		talkToArchaeologistAgainAfterTranslation.addDialogStep("Help him");
		talkToArchaeologistAgainAfterTranslation.addTeleport(bedabinTeleport);
		buyDrink = new NpcStep(this, NpcID.FOURDIAMONDS_BARTENDER, new WorldPoint(3159, 2978, 0), "Unequip any god-related items you have on, or else you'll be attacked by bandits. Go buy a drink from the pub in the Bandit Camp, then talk to the Bartender again.", coins650);
		buyDrink.addDialogStep("Buy a drink");
		buyDrink.addDialogStep("Buy a beer");
		talkToBartender = new NpcStep(this, NpcID.FOURDIAMONDS_BARTENDER, new WorldPoint(3159, 2978, 0), "Talk to the bartender in the Bandit Camp again.");
		talkToBartender.addDialogStep("I heard about four diamonds...");

		talkToEblis = new NpcStep(this, NpcID.FD_ELDER_VILLAGE, new WorldPoint(3184, 2989, 0), "Talk to Eblis in the east of the Bandit Camp.");
		talkToEblis.addDialogStep("Tell me of The four diamonds of Azzanadra");
		talkToEblis.addDialogStep("Yes");

		bringItemsToEblis = new GiveItems(this, NpcID.FD_ELDER_VILLAGE, new WorldPoint(3184, 2989, 0), "Use the items on Eblis " +
			"in the east of the Bandit Camp. Items can be noted.", ashes, bloodRune, bones,
			charcoal, moltenGlass6, magicLogs12, steelBars6);
		bringItemsToEblis.addText("DO NOT WEAR A ZAMORAK ITEM WHEN GIVING HIM THE ITEMS OR HE WILL NOT MAKE THE GLASSES.");

		talkToEblisAtMirrors = new NpcStep(this, NpcID.FD_ELDER_BY_MIRRORS, new WorldPoint(3214, 2954, 0), "Talk to Eblis at the mirrors south east of the Bandit Camp.");

		enterSmokeDungeon = new ObjectStep(this, ObjectID.SWORD_HAUNTED_WELL, new WorldPoint(3310, 2962, 0),
			"Enter the smokey well west of Pollnivneach. You'll need to run a lot, so bring energy/stamina potions if you can.", tinderbox, faceMask, iceGloves, waterSpellOrMelee);
		enterSmokeDungeon.addTeleport(pollnivneachTeleport);
		lightTorch1 = new ObjectStep(this, ObjectID._4D_STANDING_TORCH1, new WorldPoint(3323, 9398, 0),
			"Light all the torches in the corners of the dungeon. This is timed, so try to do it as fast as possible. Start with the north east torch, and work your way to the south west.", tinderbox.highlighted());
		lightTorch1.addIcon(ItemID.TINDERBOX);
		lightTorch1.setLinePoints(pathSmokeDungeonTorch1);

		lightTorch2 = new ObjectStep(this, ObjectID._4D_STANDING_TORCH2, new WorldPoint(3321, 9355, 0),
			"Light all the torches in the corners of the dungeon. This is timed, so try to do it as fast as possible. Start with the north east torch, and work your way to the south west.", tinderbox.highlighted());
		lightTorch2.addIcon(ItemID.TINDERBOX);
		lightTorch2.setLinePoints(pathSmokeDungeonTorch2);

		lightTorch3 = new ObjectStep(this, ObjectID._4D_STANDING_TORCH4, new WorldPoint(3207, 9395, 0),
			"Light all the torches in the corners of the dungeon. This is timed, so try to do it as fast as possible. Start with the north east torch, and work your way to the south west.", tinderbox.highlighted());
		lightTorch3.addIcon(ItemID.TINDERBOX);
		lightTorch3.setLinePoints(pathSmokeDungeonTorch3);

		lightTorch4 = new ObjectStep(this, ObjectID._4D_STANDING_TORCH3, new WorldPoint(3204, 9350, 0),
			"Light all the torches in the corners of the dungeon. This is timed, so try to do it as fast as possible. Start with the north east torch, and work your way to the south west.", tinderbox.highlighted());
		lightTorch4.addIcon(ItemID.TINDERBOX);
		lightTorch4.setLinePoints(pathSmokeDungeonTorch4);

		lightTorch1.addSubSteps(lightTorch2, lightTorch3, lightTorch4);

		openChest = new ObjectStep(this, ObjectID.FD_FIREDUNGEON_SHUTCHEST, new WorldPoint(3248, 9364, 0), "Open the chest in the middle of the dungeon.");
		openChest.setLinePoints(pathSmokeDungeonChest);

		useWarmKey = new ObjectStep(this, ObjectID.FD_FW_METALGATECLOSED_R, new WorldPoint(3305, 9376, 0),
			"Use the warm key on the gate in the east of the dungeon. Be prepared to fight Fareed. If you aren't wearing ice gloves he'll unequip your weapon.", warmKey, iceGloves, waterSpellOrMelee);
		useWarmKey.addIcon(ItemID.FD_FIREKEY);
		useWarmKey.setLinePoints(pathSmokeDungeonFareed);
		useWarmKey.addText("If you leave the fight before killing Fareed, you will NOT need to get the key again.");

		enterFareedRoom = new ObjectStep(this, ObjectID.FD_FW_METALGATECLOSED_R, new WorldPoint(3305, 9376, 0),
			"Enter the gate in the east of the dungeon. Be prepared to fight Fareed. If you aren't wearing ice gloves he'll unequip your weapon.", iceGloves, waterSpellOrMelee);
		enterFareedRoom.addText("If you leave the fight before killing Fareed, you will NOT need to get the key again.");
		useWarmKey.addSubSteps(enterFareedRoom);
		killFareed = new NpcStep(this, NpcID.FIREDIAMOND_FIREWARRIOR, new WorldPoint(3315, 9375, 0), "Kill Fareed. Either use melee with ice gloves, or water spells. Recall that the mysterious stranger can appear and attack you whilst you're holding the diamond.", iceGloves, waterSpellOrMelee);
		killFareed.addText("Fareed is weakest to water spells and Protection from Melee prayers should be used if he is in melee distance.");
		killFareed.addText("Fareed has a magic attack that is only used in melee distance, so Magic defence is recommended in addition to Protection from Melee.");

		talkToRasolo = new NpcStep(this, NpcID.SHADOW_WARRIOR_RASOOL, new WorldPoint(2531, 3420, 0), "Talk to Rasolo south of Baxtorian Falls.");
		talkToRasolo.addDialogStepWithExclusion("Yes", "Ask about the Diamonds of Azzanadra");
		talkToRasolo.addDialogStep("Ask about the Diamonds of Azzanadra");
		talkToRasolo.addTeleport(waterfallTeleport);

		getCross = new ObjectStep(this, ObjectID.FD_BANDIT_SHUTCHEST, new WorldPoint(3169, 2967, 0), "Bring antipoison, food, and as many lockpicks as you can to the Bandit Camp, and try opening the chest in the south of the Bandit Camp. Keep trying until you succeed.", manyLockpicks, antipoison);
		getCross.addTeleport(banditCampTeleport);

		talkToMalak = new NpcStep(this, NpcID.FOURDIAMONDS_VAMPIRE_LORD, new WorldPoint(3496, 3479, 0), "Talk to Malak in the pub in Canifis.");
		talkToMalak.addDialogStep("I am looking for a special Diamond...");
		talkToMalak.addDialogStep("Yes");
		talkToMalak.addTeleport(canifisTeleport);

		askAboutKillingDessous = new NpcStep(this, NpcID.FOURDIAMONDS_VAMPIRE_LORD, new WorldPoint(3496, 3479, 0), "Ask Malek in the pub in Canifis how to kill Dessous.");
		askAboutKillingDessous.addDialogStep("How can I kill Dessous?");

		returnCross = new NpcStep(this, NpcID.SHADOW_WARRIOR_RASOOL, new WorldPoint(2531, 3420, 0), "Return the cross to Rasolo south of Baxtorian Falls.", cross);
		returnCross.addTeleport(waterfallTeleport);
		enterShadowDungeon = new ObjectStep(this, ObjectID.FD_SHADOWLADDER1, new WorldPoint(2547, 3421, 0),
			"Equip the Ring of Visibility, then go down the ladder in the area east of Rasolo. It's recommended you bring combat gear to safe spot Damis.", ringOfVisibility);
		enterShadowDungeon.addTeleport(waterfallTeleport);
		waitForDamis = new DetailedQuestStep(this, new WorldPoint(2745, 5115, 0), "Go to the far eastern room of the dungeon, and wait for Damis to spawn.");
		waitForDamis.setLinePoints(pathShadowDungeonDamis);

		killDamis1 = new NpcStep(this, NpcID.FD_DAMIS_NORMAL, new WorldPoint(2745, 5115, 0), "Kill both phases of Damis. You can safespot him by attacking a bat or rat and keeping it between the two of you.");
		killDamis2 = new NpcStep(this, NpcID.FD_DAMIS_TOUGHER, new WorldPoint(2745, 5115, 0), "Kill both phases of Damis. You can safespot him by attacking a bat or rat and keeping it between the two of you.");
		killDamis1.addSubSteps(killDamis2);
		killDamis1.addText("Damis only attacks with melee in both forms, and his second form rapidly drains prayer with his attacks.");
		killDamis2.addText("Damis only attacks with melee in both forms, and his second form rapidly drains prayer with his attacks.");

		pickUpShadowDiamond = new DetailedQuestStep(this, "Pick up the shadow diamond. Recall that the mysterious stranger can appear and attack you whilst you're holding the diamond.", shadowDiamond);

		enterSewer = new ObjectStep(this, ObjectID.VAMPIRE_TRAP1, new WorldPoint(3084, 3272, 0), "Bring a silver bar to Ruantun in Draynor Sewer.", silverBar);
		enterSewer.addAlternateObjects(ObjectID.VAMPIRE_TRAP2);
		enterSewer.addDialogStep("Actually, I don't need to know anything.");
		enterSewer.addTeleport(draynorTeleport);
		talkToRuantun = new NpcStep(this, NpcID.MALAK, new WorldPoint(3112, 9690, 0), "Bring a silver bar to Ruantun in Draynor Sewer.", silverBar);
		talkToRuantun.addSubSteps(enterSewer);

		blessPot = new NpcStep(this, NpcID.HIGH_PRIEST_OF_ENTRANA, new WorldPoint(2851, 3350, 0), "Travel to Entrana with the silver pot and have the High Priest enchant it.", silverPot);
		talkToMalakWithPot = new NpcStep(this, NpcID.FOURDIAMONDS_VAMPIRE_LORD, new WorldPoint(3496, 3479, 0), "Bring the blessed pot to Malak in the pub in Canifis. He'll bite you for a small bit of damage.", silverPot2);
		talkToMalakWithPot.addTeleport(canifisTeleport);
		addSpice = new DetailedQuestStep(this, "Use the spice on the blessed pot.", potWithGarlic, spice);
		addPowder = new DetailedQuestStep(this, "Add the garlic powder to the blessed pot.", potOfBlood, garlicPowder);
		addPowderToFinish = new DetailedQuestStep(this, "Add the garlic powder to the blessed pot.", potWithSpice, garlicPowder);
		addPowder.addSubSteps(addPowderToFinish);

		usePotOnGrave = new ObjectStep(this, ObjectID.VAMPIRE_BIG_GRAVE_NOBLOOD, new WorldPoint(3570, 3402, 0),
			"Use the blessed pot on the vampyre tomb in the graveyard south east of Canifis. Be prepared to fight Dessous.", List.of(potComplete), List.of(magicCombatGear, rangedCombatGear));
		usePotOnGrave.addIcon(ItemID.FD_SILVER_POT_BLOOD_GARLIC_SPICED_BLESSED);
		usePotOnGrave.addText("Dying or leaving the fight early will require you to to fill up a new pot.");
		killDessous = new NpcStep(this, NpcID.BLOODDIAMOND_VAMPIREWARRIOR, new WorldPoint(3570, 3403, 0), "Kill Dessous.", null, List.of(magicCombatGear, rangedCombatGear));
		killDessous.addText("Dessous is weakest to magic or ranged attacks overall, but does have a weakness to stab attacks.");
		killDessous.addText("If you attack Dessous from far away he will teleport to you, and if he does this 3 times he will end the fight.");
		killDessous.addText("Dessous has 2 attacks: a fast and accurate melee attack and a half magic/half ranged bat attack that always hits for double 5s.");
		killDessous.addText("He will detect your protection prayers and switch his attacks accordingly. Because his melee attack is stronger, it is recommended to pray Protect from Melee.");
		killDessous.addText("If you are able to switch prayers between Melee and Ranged every single tick, he will teleport around but not attack, allowing you to kill him without him attacking.");

		talkToMalakForDiamond = new NpcStep(this, NpcID.FOURDIAMONDS_VAMPIRE_LORD, new WorldPoint(3496, 3479, 0), "Return to Malak in Canifis to get the Blood Diamond. Recall that the mysterious stranger can appear and attack you whilst you're holding the diamond.");
		talkToMalakForDiamond.addTeleport(canifisTeleport);
		giveSweetTreatToTroll = new NpcStep(this, NpcID.FOURDIAMONDS_TROLL_CHILD_CRYING, new WorldPoint(2835, 3740, 0),
			"Use a sweet treat on the Troll Child north of Trollheim.", sweetTreat, climbingBoots.equipped(), spikedBoots);
		giveSweetTreatToTroll.addIcon(ItemID.CAKE);
		giveSweetTreatToTroll.addTeleport(trollheimTeleport);
		talkToChildTroll = new NpcStep(this, NpcID.FOURDIAMONDS_TROLL_CHILD_OKAY, new WorldPoint(2835, 3740, 0), "Talk to the Troll Child north of Trollheim.");
		talkToChildTroll.addDialogStep("Yes");

		enterIceGate = new ObjectStep(this, ObjectID.ICEGATE_LEFT, new WorldPoint(2838, 3740, 0), "Enter the ice gate east of the troll child.", List.of(fireSpells, spikedBoots), List.of(restorePotions));
		enterIceGate.addText("Make sure you're prepared for combat, and for your stats to be continually drained once you pass through the gate.");
		enterIceGate.addText("While on this path your run energy and special attack energy will be reduced to 0, your stats will be periodicially drained, and you will periodically take damage.");
		killIceTrolls = new NpcStep(this, NpcID.TROLLRESCUE_ICETROLL_MELEE1, new WorldPoint(2854, 3733, 0), "Kill 5 ice trolls.", true);
		killIceTrolls.addAlternateNpcs(NpcID.TROLLRESCUE_ICETROLL_MELEE2, NpcID.TROLLRESCUE_ICETROLL_MELEE3, NpcID.TROLLRESCUE_ICETROLL_MELEE4, NpcID.TROLLRESCUE_ICETROLL_MELEE5, NpcID.TROLLRESCUE_ICETROLL_MELEE6, NpcID.TROLLRESCUE_ICETROLL_MELEE7);
		killIceTrolls.addText("Ice trolls with higher levels have stronger offensives but weaker defences, so can be killed faster if praying Protect from Melee.");
		killIceTrolls.addText("These 5 trolls do not have to be killed in one go, so you are able to leave and return without losing any progress.");
		enterTrollCave = new ObjectStep(this, ObjectID.TROLLRESCUE_TROLL_CAVE_ENTRANCE, new WorldPoint(2869, 3719, 0), "Continue along the path through the cave to the east.");

		killKamil = new NpcStep(this, NpcID.ICEDIAMOND_ICEWARRIOR, new WorldPoint(2863, 3757, 0),
			"Continue along the path until you find Kamil, praying Protect from Melee due to wolves.", List.of(fireSpells, magicCombatGear), List.of(food, prayerPotions));
		killKamil.addText("Kamil is weakest to fire spells overall, therefore using Magic is recommended. However, he is immune to all other non-fire magic damage and effects.");
		killKamil.addText("It is recommended to use a fire spell well below your max Magic level, due to the constant draining effect in the arena.");
		killKamil.addText("Kamil has 2 attacks: a strong melee attack and a magic attack that always hits for 5 and freezes you.");
		killKamil.addText("Stay in melee distance and pray Protect from Melee regardless of attack style. If you are not in melee distance, he uses his magic attack very often, keeping you stunned.");

		climbOnToLedge = new ObjectStep(this, ObjectID.TROLLRESCUE_BLANKMODEL, new WorldPoint(2837, 3804, 0),
			"Equip the spiked boots, then continue along the path until you reach an ice ledge. Climb up it.", spikedBootsEquipped);
		goThroughPathGate = new ObjectStep(this, ObjectID.ICEGATE_RIGHT_SMALL, new WorldPoint(2854, 3811, 1),
			"Follow the Ice Path up to the top and enter the gate there.");
		breakIce1 = new NpcStep(this, NpcID.FD_TROLLBLOCK1, new WorldPoint(2826, 3808, 2),
			"Break the ice surrounding the trolls at the end of the path. Fire spells are effective for this.", fireSpells);
		breakIce2 = new NpcStep(this, NpcID.FD_TROLLBLOCK2, new WorldPoint(2826, 3812, 2),
			"Break the ice surrounding the trolls at the end of the path. Fire spells are effective for this.", fireSpells);
		talkToTrolls = new NpcStep(this, NpcID.FD_TROLL_MUM, new WorldPoint(2826, 3812, 2),
			"Talk to the troll parents at the end of the Ice Path.");
		talkToChildTrollAfterFreeing = new NpcStep(this, NpcID.FOURDIAMONDS_TROLL_CHILD_OKAY, new WorldPoint(2835, 3740, 0),
			"Talk to the Troll Child north of Trollheim to get the ice diamond. Recall that the mysterious stranger can appear and attack you whilst you're holding the diamond.");

		placeBlood = new ObjectStep(this, ObjectID.DESERT_TREASURE_OBLIX1, new WorldPoint(3221, 2910, 0),
			"Place all the diamonds in the obelisks around the pyramid south east of the Bandit Camp. Note a " +
				"mysterious stranger can appear and attack you whilst you're holding the diamonds.",
			bloodDiamondHighlighted, smokeDiamond,
			iceDiamond,	shadowDiamond);
		placeBlood.addIcon(ItemID.FD_BLOOD_DIAMOND);
		placeBlood.addTeleport(pyramidTeleport);

		placeSmoke = new ObjectStep(this, ObjectID.DESERT_TREASURE_OBLIX2, new WorldPoint(3245, 2910, 0),
			"Place all the diamonds in the obelisks around the pyramid south east of the Bandit Camp. Note a " +
				"mysterious stranger can appear and attack you whilst you're holding the diamonds.",
			smokeDiamondHighlighted, iceDiamond, shadowDiamond);
		placeSmoke.addIcon(ItemID.FD_DIAMOND_FIRE);

		placeIce = new ObjectStep(this, ObjectID.DESERT_TREASURE_OBLIX3, new WorldPoint(3245, 2886, 0),
			"Place all the diamonds in the obelisks around the pyramid south east of the Bandit Camp. Note a " +
				"mysterious stranger can appear and attack you whilst you're holding the diamonds.", iceDiamondHighlighted, shadowDiamond);
		placeIce.addIcon(ItemID.FD_ICEDIAMOND);

		placeShadow = new ObjectStep(this, ObjectID.DESERT_TREASURE_OBLIX4, new WorldPoint(3221, 2886, 0),
			"Place all the diamonds in the obelisks around the pyramid south east of the Bandit Camp. Note a " +
				"mysterious stranger can appear and attack you whilst you're holding the diamonds.",
			shadowDiamondHighlighted);
		placeShadow.addIcon(ItemID.FD_DARK_DIAMOND);

		placeBlood.addSubSteps(placeSmoke, placeShadow, placeIce);

		enterPyramid = new ObjectStep(this, ObjectID.DESERT_LADDERTOP, new WorldPoint(3233, 2897, 0),
				"Bring any energy/stamina potions you have, some food, and enter the pyramid south east of the Bandit Camp.", energyOrStaminas, food, antipoison);

		goDownFromFirstFloor = new ObjectStep(this, ObjectID.DESERT_LADDERTOP3_2, new WorldPoint(2909, 4964, 3), "Go down to the bottom of the pyramid. " +
				"You may randomly fall out of the pyramid as you traverse it and need to start again.");
		goDownFromSecondFloor = new ObjectStep(this, ObjectID.DESERT_LADDERTOP2_1, new WorldPoint(2846, 4973, 2), "Go down to the bottom of the pyramid.");
		goDownFromThirdFloor = new ObjectStep(this, ObjectID.DESERT_LADDERTOP1_0, new WorldPoint(2784, 4941, 1), "Go down to the bottom of the pyramid.");

		goDownFromFirstFloor.addSubSteps(goDownFromSecondFloor, goDownFromThirdFloor);

		enterMiddleOfPyramid = new ObjectStep(this, ObjectID.DT_ANCIENT_TEMPLE_DOOR_OPEN, new WorldPoint(3234, 9324, 0), "Enter the central room of the bottom floor.");

		talkToAzz = new NpcStep(this, NpcID.AZZANADRA_REAL, new WorldPoint(3232, 9317, 0), "Talk to Azzanadra to finish the quest!");
	}

	@Override
	public List<ItemRequirement> getItemRequirements()
	{
		return Arrays.asList(coins650, magicLogs12, steelBars6, moltenGlass6, ashes, charcoal,
			bloodRune, bones, silverBar, garlicPowder, spice, sweetTreat, spikedBoots, climbingBoots, faceMask, tinderbox, iceGloves, manyLockpicks);
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		return Arrays.asList(combatGear, magicCombatGear, food, prayerPotions, energyOrStaminas, restorePotions, digTele,
			bedabinTeleport.quantity(2), pollnivneachTeleport, waterfallTeleport.quantity(2),
			banditCampTeleport.quantity(2), canifisTeleport.quantity(3), draynorTeleport,
			trollheimTeleport, pyramidTeleport);
	}


	@Override
	public List<String> getCombatRequirements()
	{
		ArrayList<String> reqs = new ArrayList<>();
		reqs.add("Dessous (level 139)");
		reqs.add("Kamil (level 154)");
		reqs.add("Fareed (level 167)");
		reqs.add("Damis (level 103, then level 174 in second phase)");
		reqs.add("5 ice trolls (level 120-124)");
		return reqs;
	}

	@Override
	public QuestPointReward getQuestPointReward()
	{
		return new QuestPointReward(3);
	}

	@Override
	public List<ExperienceReward> getExperienceRewards()
	{
		return Collections.singletonList(new ExperienceReward(Skill.MAGIC, 20000));
	}

	@Override
	public List<ItemReward> getItemRewards()
	{
		return Collections.singletonList(new ItemReward("Ring of Visibility", ItemID.FD_RING_VISIBILITY, 1));
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return Arrays.asList(
				new UnlockReward("Ability to use Ancient Magicks."),
				new UnlockReward("Ability to purchase an Ancient Staff."),
				new UnlockReward("Access to Smoke Dungeon."));
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		List<PanelDetails> allSteps = new ArrayList<>();
		allSteps.add(new PanelDetails("Starting off",
			Arrays.asList(talkToArchaeologist, talkToExpert, talkToExpertAgain,
				bringTranslationToArchaeologist, talkToArchaeologistAgainAfterTranslation, buyDrink, talkToBartender, talkToEblis, bringItemsToEblis),
			Arrays.asList(coins650, ashes, bloodRune, bones, charcoal, moltenGlass6, magicLogs12, steelBars6),
			Arrays.asList(digTele, bedabinTeleport)));

		PanelDetails smokeDiamondPanel = new PanelDetails("Smoke diamond",
			Arrays.asList(enterSmokeDungeon, lightTorch1, openChest, useWarmKey, killFareed),
			Arrays.asList(faceMask, tinderbox, iceGloves, waterSpellOrMelee, energyOrStaminas),
			Collections.singletonList(pollnivneachTeleport));
		smokeDiamondPanel.setLockingStep(getSmokeDiamond);

		PanelDetails shadowDiamondPanel = new PanelDetails("Shadow diamond",
			Arrays.asList(talkToRasolo, getCross, returnCross, enterShadowDungeon, waitForDamis, killDamis1, pickUpShadowDiamond),
			Arrays.asList(manyLockpicks, antipoison, combatGear, food),
			Arrays.asList(magicCombatGear, waterfallTeleport.quantity(2), banditCampTeleport));
		shadowDiamondPanel.setLockingStep(getShadowDiamond);

		PanelDetails bloodDiamondPanel = new PanelDetails("Blood diamond",
			Arrays.asList(talkToMalak, askAboutKillingDessous, talkToRuantun, blessPot, talkToMalakWithPot,
				addPowder, addSpice, usePotOnGrave, killDessous, talkToMalakForDiamond),
			Arrays.asList(silverBar, spice, garlicPowder, combatGear, food),
			Arrays.asList(magicCombatGear, rangedCombatGear, canifisTeleport.quantity(3), draynorTeleport));
		bloodDiamondPanel.setLockingStep(getBloodDiamond);

		PanelDetails iceDiamondPanel = new PanelDetails("Ice diamond",
			Arrays.asList(giveSweetTreatToTroll, talkToChildTroll, enterIceGate, killIceTrolls, enterTrollCave, killKamil, climbOnToLedge, goThroughPathGate, breakIce1,
				breakIce2, talkToTrolls, talkToChildTrollAfterFreeing),
			Arrays.asList(sweetTreat, spikedBoots, combatGear, magicCombatGear, food, restorePotions, prayerPotions, energyOrStaminas, fireSpells),
                Collections.singletonList(trollheimTeleport));
		iceDiamondPanel.setLockingStep(getIceDiamond);

		PanelDetails finishingPanel = new PanelDetails("Freeing Azzanadra",
			Arrays.asList(placeBlood, enterPyramid, goDownFromFirstFloor, enterMiddleOfPyramid, talkToAzz),
			Arrays.asList(smokeDiamond, shadowDiamond, bloodDiamond, iceDiamond),
			Arrays.asList(pyramidTeleport, energyOrStaminas, food, prayerPotions, antipoison));

		allSteps.add(smokeDiamondPanel);
		allSteps.add(shadowDiamondPanel);
		allSteps.add(bloodDiamondPanel);
		allSteps.add(iceDiamondPanel);
		allSteps.add(finishingPanel);
		return allSteps;
	}

	@Override
	public List<Requirement> getGeneralRequirements()
	{
		ArrayList<Requirement> req = new ArrayList<>();
		req.add(new QuestRequirement(QuestHelperQuest.THE_DIG_SITE, QuestState.FINISHED));
		req.add(new QuestRequirement(QuestHelperQuest.TEMPLE_OF_IKOV, QuestState.FINISHED));
		req.add(new QuestRequirement(QuestHelperQuest.THE_TOURIST_TRAP, QuestState.FINISHED));
		req.add(new QuestRequirement(QuestHelperQuest.TROLL_STRONGHOLD, QuestState.FINISHED));
		req.add(new QuestRequirement(QuestHelperQuest.PRIEST_IN_PERIL, QuestState.FINISHED));
		req.add(new QuestRequirement(QuestHelperQuest.WATERFALL_QUEST, QuestState.FINISHED));
		req.add(new SkillRequirement(Skill.THIEVING, 53));
		req.add(new SkillRequirement(Skill.MAGIC, 50));
		req.add(new SkillRequirement(Skill.FIREMAKING, 50, true));
		req.add(new ComplexRequirement(LogicType.OR, "10 Slayer for face mask, or started Plague City for" +
			" Gas mask", new SkillRequirement(Skill.SLAYER, 10, false),
			new QuestRequirement(QuestHelperQuest.PLAGUE_CITY, QuestState.IN_PROGRESS)));
		return req;
	}
}
