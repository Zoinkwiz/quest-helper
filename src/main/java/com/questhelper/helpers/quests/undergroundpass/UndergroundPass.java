/*
 * Copyright (c) 2020, Zoinkwiz <https://github.com/Zoinkwiz>
 * Copyright (c) 2020, llamositopia <https://github.com/llamositopia>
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
package com.questhelper.helpers.quests.undergroundpass;

import com.google.common.collect.ImmutableMap;
import com.questhelper.bank.banktab.BankSlotIcons;
import com.questhelper.collections.ItemCollections;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.Conditions;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.item.ItemRequirements;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.quest.QuestRequirement;
import com.questhelper.requirements.util.LogicType;
import com.questhelper.requirements.var.VarbitRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import com.questhelper.rewards.ExperienceReward;
import com.questhelper.rewards.ItemReward;
import com.questhelper.rewards.QuestPointReward;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.*;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;

import java.util.*;

public class UndergroundPass extends BasicQuestHelper
{
	private static final int ORB_OF_LIGHT1 = ObjectID.CAVEORB4;
	private static final int ORB_OF_LIGHT2 = ObjectID.CAVEORB3;
	private static final int ORB_OF_LIGHT3 = ObjectID.CAVEORB2;

	//Items Required
	ItemRequirement rope1, rope2, ropeHighlight, bow, arrows, arrowsHighlight, spade, spadeHighlight, plank,
		plankHighlight, bucket, tinderbox, tinderboxHighlight, combatEquipment, robeTopEquipped, robeBottomEquipped,
		agilityPotions, oilyCloth, oilyClothHighlight, fireArrow, litArrow, litArrowEquipped, dollOfIbanHighlighted,
		orb1, orb2, orb3, orb4, railing, railingHighlight, unicornHorn, badgeJerro, badgeCarl, badgeHarry,
		badgeJerroHighlight, badgeCarlHighlight, badgeHarryHighlight, unicornHornHighlight, klanksGauntlets,
		witchsCat, amuletHolthion, amuletHolthionHighlight, amuletDoomion, amuletDoomionHighlight, amuletOthanian,
		amuletOthanianHighlight, dollOfIban, bucketHighlight, brew, klanksGauntletsEquipped, robeTop, robeBottom,
		ibansAshes, ibansDove, ibansShadow;

	//Items Recommended
	ItemRequirement food, staminaPotions, coins, telegrabRunes;

	Requirement inCastleFloor2, inWestArdougne, isBeforeRockslide1, isBeforeRockslide2, isBeforeRockslide3,
		isBeforeBridge, isNorthEastOfBridge, isBeforeThePit, isAfterThePit, isBeforeTheGrid, isAtTheGrid, isAfterTheGrid, isInTrapCorridor,
		isInWellArea, isBeforePlank2, isBeforePlank3,
		isAtOrb1, isAtOrb3, isOnOrb3Path1, isOnOrb3Path2, isOnOrb3Path3, isOnOrb3Path4, haveOrb1, haveOrb2, haveOrb3, haveOrb4, isInsideCell, isBeforeLedge, isAfterMaze,
		isInUnicornArea, isInUnicornArea2, haveUnicornHorn, isInKnightsArea, haveBadgeJerro,
		haveBadgeCarl, haveBadgeHarry, isBeforeIbansDoor, isInDwarfCavern, haveKlanksGauntlets, isInFinalArea,
		dollImbued, pouredBrew, dollAshed, kalragKilled, doveSmeared, clothInBag, isInFallArea, isInGridPit, isInUndergroundSection2,
		usedOrb1, usedOrb2, usedOrb3, usedOrb4, destroyedAllOrbs, isInUndergroundSection3, isInMaze, usedHorn, usedBadgeJerro,
		usedBadgeCarl, usedBadgeHarry, givenWitchCat, isInTemple, isInPostIbanArea;

	DetailedQuestStep goToArdougneCastleFloor2, talkToKingLathas, goDownCastleStairs, enterWestArdougne, talkToKoftik,
		enterTheDungeon, climbOverRockslide1, climbOverRockslide2, climbOverRockslide3, talkToKoftikAtBridge,
		useClothOnArrow, lightArrow, walkNorthEastOfBridge, shootBridgeRope, collectPlank, searchBagForCloth,
		crossThePit, climbOverRockslide4, climbOverRockslide5, pullLeverAfterGrid, passTraps,
		plankRock1, plankRock2, plankRock3, collectOrb1, collectOrb2,
		plankOrb3Rock1, plankOrb3Rock2, plankOrb3Rock3, plankOrb3Rock4, plankOrb3Rock5,
		collectOrb3, collectOrb4, orbsToFurnace, climbDownWell, pickCellLock, digMud, crossLedge, navigateMaze,
		goThroughPipe, searchUnicornCage, useRailingOnBoulder, searchUnicornCageAgain, leaveUnicornArea,
		walkToKnights, killJerro, killCarl, killHarry, useBadgeJerroOnWell, useBadgeHarryOnWell, useBadgeCarlOnWell,
		useUnicornHornOnWell, openIbansDoor, descendCave, talkToNiloof, talkToKlankForGauntlets, goBackUpToIbansCavern,
		pickUpWitchsCat, useCatOnDoor, searchWitchsChest, killHolthion, killDoomion, killOthainian,
		searchDoomionsChest, returnToDwarfs, pickUpBucket, pickUpTinderbox, useBucketOnBrew, useBrewOnTomb, useTinderboxOnTomb,
		killKalrag, ascendToHalfSoulless, searchCage, killDisciple, enterTemple, useDollOnWell, talkToKoftikAfterTemple,
		talkToKingLathasAfterTemple, leaveFallArea, climbOutOfGridPit, useAshOnDoll, useShadowOnDoll, useDoveOnDoll, goUpToLathasToFinish;

	ConditionalStep goTalkToKlankForGauntlets;
	PuzzleWrapperStep crossTheGrid;

	//Zones
	Zone castleFloor2, westArdougne, beforeRockslide1, beforeRockslide2, beforeRockslide3, beforeBridge,
		northEastOfBridge, westOfBridge, beforeThePit, afterThePit, beforeTheGrid, atTheGrid, afterTheGrid,
		trapCorridor, wellArea, beforePlank2, beforePlank3,
		atOrb1, atOrb3, orb3Path1, orb3Path2, orb3Path3, orb3Path4, insideCell, beforeLedge, afterMaze, afterMazeShortcut, inUnicornArea, inUnicornArea2, inKnightsArea1,
		inKnightsArea2, inKnightsArea3, beforeIbansDoor, inDwarfCavern, inFinalArea, inTemple, inFallArea, inGridPit,
		inUndergroundSection2P1, inUndergroundSection2P2, inUndergroundSection2P3, inUndergroundSection2P4,
		inUndergroundSection3, inMaze1, inMaze2, inPostIbanArea;

	@Override
	protected void setupRequirements()
	{
		rope1 = new ItemRequirement("Rope", ItemID.ROPE);
		rope2 = new ItemRequirement("Rope, multiple in case you fail an agility check", ItemID.ROPE);
		ropeHighlight = new ItemRequirement("Rope", ItemID.ROPE);
		ropeHighlight.setHighlightInInventory(true);
		bow = new ItemRequirement("Bow (not crossbow)", ItemCollections.BOWS).isNotConsumed();
		bow.addAlternates(ItemID.VENATOR_BOW, ItemID.VENATOR_BOW_ORNAMENT);
		arrows = new ItemRequirement("Arrows (metal, unpoisoned)", ItemCollections.METAL_ARROWS);
		arrowsHighlight = arrows.highlighted();
		spade = new ItemRequirement("Spade", ItemID.SPADE).isNotConsumed();
		spadeHighlight = spade.highlighted();
		plank = new ItemRequirement("Plank", ItemID.WOODPLANK);
		plank.canBeObtainedDuringQuest();
		plankHighlight = new ItemRequirement("Plank", ItemID.WOODPLANK);
		plankHighlight.setHighlightInInventory(true);
		bucket = new ItemRequirement("Bucket", ItemID.BUCKET_EMPTY);
		bucket.canBeObtainedDuringQuest();
		bucketHighlight = new ItemRequirement("Bucket", ItemID.BUCKET_EMPTY);
		bucketHighlight.setHighlightInInventory(true);
		bucketHighlight.setTooltip("You can grab a bucket from the southwest corner of the large dwarf encampment building.");
		tinderbox = new ItemRequirement("Tinderbox", ItemID.TINDERBOX).isNotConsumed();
		tinderbox.canBeObtainedDuringQuest();
		tinderboxHighlight = tinderbox.highlighted();
		combatEquipment = new ItemRequirement("Combat Equipment", -1, -1).isNotConsumed();
		combatEquipment.setDisplayItemId(BankSlotIcons.getCombatGear());
		food = new ItemRequirement("Food", -1, -1);
		food.setDisplayItemId(ItemID.SHARK);
		staminaPotions = new ItemRequirement("Stamina Potions", ItemCollections.STAMINA_POTIONS);
		coins = new ItemRequirement("Coins (to buy food, 75 ea)", ItemCollections.COINS, 750);
		agilityPotions = new ItemRequirement("Agility Potions", ItemCollections.AGILITY_POTIONS);
		telegrabRunes = new ItemRequirements("Telegrab Runes", new ItemRequirement("Air rune", ItemID.AIRRUNE),
			new ItemRequirement("Law rune", ItemID.LAWRUNE));
		oilyCloth = new ItemRequirement("Oily Cloth", ItemID.DAMP_CLOTH);
		oilyCloth.setTooltip("You can get another by searching the equipment by the fireplace beside Koftik.");
		oilyClothHighlight = new ItemRequirement("Oily Cloth", ItemID.DAMP_CLOTH);
		oilyClothHighlight.setHighlightInInventory(true);
		fireArrow = new ItemRequirement("Fire Arrow", ItemID.UNLITARROW);
		fireArrow.setHighlightInInventory(true);
		fireArrow.addAlternates(ItemID.IRON_UNLITARROW, ItemID.STEEL_UNLITARROW, ItemID.MITHRIL_UNLITARROW, ItemID.ADAMANT_UNLITARROW, ItemID.RUNE_UNLITARROW);
		litArrow = new ItemRequirement("Lit Arrow", ItemID.LITARROW);
		litArrow.addAlternates(ItemID.IRON_LITARROW, ItemID.STEEL_LITARROW, ItemID.MITHRIL_LITARROW, ItemID.ADAMANT_LITARROW, ItemID.RUNE_LITARROW);
		litArrowEquipped = new ItemRequirement("Lit Arrow", ItemID.LITARROW, 1, true);
		litArrowEquipped.addAlternates(ItemID.IRON_LITARROW, ItemID.STEEL_LITARROW, ItemID.MITHRIL_LITARROW, ItemID.ADAMANT_LITARROW, ItemID.RUNE_LITARROW);
		orb1 = new ItemRequirement("Orb of light", ItemID.CAVEORB4);
		orb2 = new ItemRequirement("Orb of light", ItemID.CAVEORB3);
		orb3 = new ItemRequirement("Orb of light", ItemID.CAVEORB2);
		orb4 = new ItemRequirement("Orb of light", ItemID.CAVEORB1);
		railing = new ItemRequirement("Railing", ItemID.CAVERAILING);
		railingHighlight = railing.highlighted();
		unicornHorn = new ItemRequirement("Unicorn Horn", ItemID.CAVE_UNICORN_HORN);
		unicornHorn.setTooltip("You can get this from the cage in the previous room");
		unicornHornHighlight = unicornHorn.highlighted();
		badgeJerro = new ItemRequirement("Badge (Sir Jerro)", ItemID.PALADINBADGE1);
		badgeJerroHighlight = badgeJerro.highlighted();
		badgeCarl = new ItemRequirement("Badge (Sir Carl)", ItemID.PALADINBADGE2);
		badgeCarlHighlight = badgeCarl.highlighted();
		badgeHarry = new ItemRequirement("Badge (Sir Harry)", ItemID.PALADINBADGE3);
		badgeHarryHighlight = badgeHarry.highlighted();
		klanksGauntlets = new ItemRequirement("Klank's gauntlets", ItemID.KLANKS_GAUNTLETS);
		klanksGauntletsEquipped = new ItemRequirement("Klank's gauntlets", ItemID.KLANKS_GAUNTLETS, 1, true);
		klanksGauntletsEquipped.setTooltip("You can get a pair from Klank in the Dwarf camp");
		witchsCat = new ItemRequirement("Witch's Cat", ItemID.CAVEWITCHCAT);
		witchsCat.setHighlightInInventory(true);
		amuletHolthion = new ItemRequirement("Amulet of Holthion", ItemID.HOLTHION_AMULET);
		amuletHolthionHighlight = amuletHolthion.highlighted();
		amuletDoomion = new ItemRequirement("Amulet of Doomion", ItemID.DOOMION_AMULET);
		amuletDoomionHighlight = amuletDoomion.highlighted();
		amuletOthanian = new ItemRequirement("Amulet of Othanian", ItemID.OTHAINIAN_AMULET);
		amuletOthanianHighlight = amuletOthanian.highlighted();
		dollOfIban = new ItemRequirement("Doll of Iban", ItemID.IBANDOLL);
		dollOfIbanHighlighted = dollOfIban.highlighted();
		brew = new ItemRequirement("Dwarf brew", ItemID.UPASSDWARFBREW);
		brew.setHighlightInInventory(true);
		robeTop = new ItemRequirement("Zamorak monk top", ItemID.ZAMROBETOP);
		robeBottom = new ItemRequirement("Zamorak monk bottom", ItemID.ZAMROBEBOTTOM);
		robeTopEquipped = new ItemRequirement("Zamorak monk top", ItemID.ZAMROBETOP, 1, true);
		robeBottomEquipped = new ItemRequirement("Zamorak monk bottom", ItemID.ZAMROBEBOTTOM, 1, true);
		ibansAshes = new ItemRequirement("Iban's ashes", ItemID.IBANS_ASHES);
		ibansAshes.setHighlightInInventory(true);
		ibansDove = new ItemRequirement("Iban's dove", ItemID.IBANSDOVE);
		ibansDove.setHighlightInInventory(true);
		ibansShadow = new ItemRequirement("Iban's shadow", ItemID.IBANSSHADOW);
		ibansShadow.setHighlightInInventory(true);
	}

	@Override
	protected void setupZones()
	{
		castleFloor2 = new Zone(new WorldPoint(2568, 3283, 1), new WorldPoint(2591, 3310, 1));
		westArdougne = new Zone(new WorldPoint(2433, 3264, 0), new WorldPoint(2557, 3337, 2));

		// Section 1
		beforeRockslide1 = new Zone(new WorldPoint(2473, 9713, 0), new WorldPoint(2500, 9720, 0));
		beforeRockslide2 = new Zone(new WorldPoint(2471, 9705, 0), new WorldPoint(2481, 9712, 0));
		beforeRockslide3 = new Zone(new WorldPoint(2457, 9704, 0), new WorldPoint(2470, 9711, 0));
		beforeBridge = new Zone(new WorldPoint(2445, 9713, 0), new WorldPoint(2467, 9719, 0));
		northEastOfBridge = new Zone(new WorldPoint(2445, 9719, 0), new WorldPoint(2456, 9727, 0));
		inFallArea = new Zone(new WorldPoint(2440, 9628, 0), new WorldPoint(2486, 9657, 0));

		// Section 2
		inUndergroundSection2P1 = new Zone(new WorldPoint(2431, 9660, 0), new WorldPoint(2443, 9728, 0));
		inUndergroundSection2P2 = new Zone(new WorldPoint(2444, 9660, 0), new WorldPoint(2494, 9703, 0));
		inUndergroundSection2P3 = new Zone(new WorldPoint(2485, 9704, 0), new WorldPoint(2494, 9707, 0));
		inUndergroundSection2P4 = new Zone(new WorldPoint(2380, 9663, 0), new WorldPoint(2430, 9698, 0));
		inUndergroundSection3 = new Zone(new WorldPoint(2365, 9590, 0), new WorldPoint(2430, 9661, 0));
		westOfBridge = new Zone(new WorldPoint(2431, 9684, 0), new WorldPoint(2443, 9728, 0));
		beforeThePit = new Zone(new WorldPoint(2439, 9691, 0), new WorldPoint(2463, 9703, 0));
		afterThePit = new Zone(new WorldPoint(2463, 9691, 0), new WorldPoint(2493, 9709, 0));
		beforeTheGrid = new Zone(new WorldPoint(2482, 9668, 0), new WorldPoint(2494, 9690, 0));
		atTheGrid = new Zone(new WorldPoint(2467, 9672, 0), new WorldPoint(2482, 9684, 0));
		inGridPit = new Zone(new WorldPoint(2391, 9554, 0), new WorldPoint(2401, 9564, 0));
		afterTheGrid = new Zone(new WorldPoint(2466, 9672, 0), new WorldPoint(2466, 9683, 0));
		trapCorridor = new Zone(new WorldPoint(2431, 9668, 0), new WorldPoint(2465, 9690, 0));
		wellArea = new Zone(new WorldPoint(2409, 9663, 0), new WorldPoint(2430, 9680, 0));
		beforePlank2 = new Zone(new WorldPoint(2416, 9682, 0), new WorldPoint(2420, 9684, 0));
		beforePlank3 = new Zone(new WorldPoint(2414, 9686, 0), new WorldPoint(2420, 9688, 0));
		atOrb1 = new Zone(new WorldPoint(2412, 9690, 0), new WorldPoint(2422, 9698, 0));
		// The stretches between the flat rocks on the path to the third orb, from east to west. They include the rocks, which the
		// player stands on while crossing them, so the step doesn't switch to another one in between.
		orb3Path1 = new Zone(new WorldPoint(2404, 9673, 0), new WorldPoint(2408, 9678, 0));
		orb3Path2 = new Zone(new WorldPoint(2401, 9673, 0), new WorldPoint(2403, 9678, 0));
		orb3Path3 = new Zone(new WorldPoint(2396, 9673, 0), new WorldPoint(2400, 9678, 0));
		orb3Path4 = new Zone(new WorldPoint(2393, 9673, 0), new WorldPoint(2395, 9678, 0));
		atOrb3 = new Zone(new WorldPoint(2384, 9674, 0), new WorldPoint(2392, 9679, 0));

		insideCell = new Zone(new WorldPoint(2392, 9650, 0), new WorldPoint(2394, 9654, 0));
		beforeLedge = new Zone(new WorldPoint(2374, 9639, 0), new WorldPoint(2395, 9647, 0));
		inMaze1 = new Zone(new WorldPoint(2369, 9616, 0), new WorldPoint(2415, 9638, 0));
		inMaze2 = new Zone(new WorldPoint(2398, 9639, 0), new WorldPoint(2404, 9646, 0));
		afterMaze = new Zone(new WorldPoint(2416, 9597, 0), new WorldPoint(2432, 9645, 0));
		afterMazeShortcut = new Zone(new WorldPoint(2404, 9615, 0), new WorldPoint(2420, 9624, 0));
		inUnicornArea = new Zone(new WorldPoint(2391, 9586, 0), new WorldPoint(2415, 9612, 0));
		inUnicornArea2 = new Zone(new WorldPoint(2366, 9586, 0), new WorldPoint(2390, 9612, 0));
		inKnightsArea1 = new Zone(new WorldPoint(2369, 9666, 0), new WorldPoint(2379, 9728, 0));
		inKnightsArea2 = new Zone(new WorldPoint(2379, 9693, 0), new WorldPoint(2413, 9728, 0));
		inKnightsArea3 = new Zone(new WorldPoint(2414, 9705, 0), new WorldPoint(2429, 9728, 0));
		beforeIbansDoor = new Zone(new WorldPoint(2367, 9709, 0), new WorldPoint(2386, 9727, 0));

		inFinalArea = new Zone(new WorldPoint(2110, 4544, 1), new WorldPoint(2177, 4739, 1));
		inDwarfCavern = new Zone(new WorldPoint(2304, 9789, 0), new WorldPoint(2365, 9921, 0));

		inTemple = new Zone(new WorldPoint(2132, 4641, 1), new WorldPoint(2143, 4654, 1));
		inPostIbanArea = new Zone(new WorldPoint(2439, 9603, 0), new WorldPoint(2491, 9615, 0));
	}

	private void setupConditions()
	{
		clothInBag = new VarbitRequirement(VarbitID.UPASS_KOFTIK_OUTSIDE, 1);

		inCastleFloor2 = new ZoneRequirement(castleFloor2);
		inWestArdougne = new ZoneRequirement(westArdougne);
		isBeforeRockslide1 = new ZoneRequirement(beforeRockslide1);
		isBeforeRockslide2 = new ZoneRequirement(beforeRockslide2);
		isBeforeRockslide3 = new ZoneRequirement(beforeRockslide3);
		isInFallArea = new ZoneRequirement(inFallArea);
		isBeforeBridge = new ZoneRequirement(beforeBridge);
		isNorthEastOfBridge = new ZoneRequirement(northEastOfBridge);
		isBeforeThePit = new ZoneRequirement(westOfBridge, beforeThePit);
		isAfterThePit = new ZoneRequirement(afterThePit);
		isBeforeTheGrid = new ZoneRequirement(beforeTheGrid);
		isAtTheGrid = new ZoneRequirement(atTheGrid);
		isInGridPit = new ZoneRequirement(inGridPit);
		isAfterTheGrid = new ZoneRequirement(afterTheGrid);
		isInTrapCorridor = new ZoneRequirement(trapCorridor);
		usedOrb1 = new VarbitRequirement(VarbitID.UPASS_CAVEORB_4, 1);
		usedOrb2 = new VarbitRequirement(VarbitID.UPASS_CAVEORB_3, 1);
		usedOrb3 = new VarbitRequirement(VarbitID.UPASS_CAVEORB_2, 1);
		usedOrb4 = new VarbitRequirement(VarbitID.UPASS_CAVEORB_1, 1);
		destroyedAllOrbs = new Conditions(usedOrb1, usedOrb2, usedOrb3, usedOrb4);

		haveOrb1 = new Conditions(LogicType.OR, usedOrb1, orb1);
		haveOrb2 = new Conditions(LogicType.OR, usedOrb2, orb2);
		haveOrb3 = new Conditions(LogicType.OR, usedOrb3, orb3);
		haveOrb4 = new Conditions(LogicType.OR, usedOrb4, orb4);
		isInWellArea = new ZoneRequirement(wellArea);
		isInUndergroundSection2 = new ZoneRequirement(inUndergroundSection2P1, inUndergroundSection2P2, inUndergroundSection2P3, inUndergroundSection2P4);
		isInUndergroundSection3 = new ZoneRequirement(inUndergroundSection3);
		isBeforePlank2 = new ZoneRequirement(beforePlank2);
		isBeforePlank3 = new ZoneRequirement(beforePlank3);
		isAtOrb1 = new ZoneRequirement(atOrb1);
		isOnOrb3Path1 = new ZoneRequirement(orb3Path1);
		isOnOrb3Path2 = new ZoneRequirement(orb3Path2);
		isOnOrb3Path3 = new ZoneRequirement(orb3Path3);
		isOnOrb3Path4 = new ZoneRequirement(orb3Path4);
		isAtOrb3 = new ZoneRequirement(atOrb3);
		isInsideCell = new ZoneRequirement(insideCell);
		isBeforeLedge = new ZoneRequirement(beforeLedge);
		isInMaze = new ZoneRequirement(inMaze1, inMaze2);
		isAfterMaze = new ZoneRequirement(afterMaze, afterMazeShortcut);
		isInUnicornArea = new ZoneRequirement(inUnicornArea);
		isInUnicornArea2 = new ZoneRequirement(inUnicornArea2);
		usedHorn = new VarbitRequirement(VarbitID.UPASS_CAVE_UNICORN, 1);
		haveUnicornHorn = new Conditions(LogicType.OR, unicornHorn, usedHorn);
		isInKnightsArea = new ZoneRequirement(inKnightsArea1, inKnightsArea2, inKnightsArea3);

		usedBadgeJerro = new VarbitRequirement(VarbitID.UPASS_PALADINBADGE_1, 1);
		usedBadgeCarl = new VarbitRequirement(VarbitID.UPASS_PALADINBADGE_2, 1);
		usedBadgeHarry = new VarbitRequirement(VarbitID.UPASS_PALADINBADGE_3, 1);

		haveBadgeCarl = new Conditions(LogicType.OR, badgeCarl, usedBadgeCarl);
		haveBadgeHarry = new Conditions(LogicType.OR, badgeHarry, usedBadgeHarry);
		haveBadgeJerro = new Conditions(LogicType.OR, badgeJerro, usedBadgeJerro);
		isBeforeIbansDoor = new ZoneRequirement(inKnightsArea3, beforeIbansDoor);
		isInFinalArea = new ZoneRequirement(inFinalArea);
		isInDwarfCavern = new ZoneRequirement(inDwarfCavern);
		haveKlanksGauntlets = klanksGauntlets;
		givenWitchCat = new VarbitRequirement(VarbitID.UPASS_GAVECAT, 1);
		dollImbued = new VarbitRequirement(VarbitID.UPASS_SHADOW_ON_DOLL, 1);
		pouredBrew = new VarbitRequirement(VarbitID.UPASS_BREW_TOMB, 1);
		dollAshed = new VarbitRequirement(VarbitID.UPASS_ASHES_ON_DOLL, 1);
		kalragKilled = new VarbitRequirement(VarbitID.UPASS_VENOM_ON_DOLL, 1);
		doveSmeared = new VarbitRequirement(VarbitID.UPASS_DOVE_ON_DOLL, 1);
		isInTemple = new ZoneRequirement(inTemple);
		isInPostIbanArea = new ZoneRequirement(inPostIbanArea);
	}

	public void setupSteps()
	{
		goToArdougneCastleFloor2 = new ObjectStep(this, ObjectID.STAIRS, new WorldPoint(2572, 3296, 0), "Go to the second floor of Ardougne Castle.");
		talkToKingLathas = new NpcStep(this, NpcID.KINGLATHAS_VIS, new WorldPoint(2578, 3293, 1), "Talk to King Lathas.");
		talkToKingLathas.addDialogSteps("I am. What's our plan?", "I'm ready.", "Yes.");
		talkToKingLathas.addSubSteps(goToArdougneCastleFloor2);

		goDownCastleStairs = new ObjectStep(this, ObjectID.STAIRSTOP, new WorldPoint(2572, 3296, 1), "Talk to Koftik in West Ardougne.");
		enterWestArdougne = new ObjectStep(this, ObjectID.ARDOUGNEDOOR_R, new WorldPoint(2558, 3300, 0), "Talk to Koftik in West Ardougne.");
		talkToKoftik = new NpcStep(this, NpcID.CAVEGUIDE_VIS, new WorldPoint(2435, 3314, 0), "Talk to Koftik outside the West Ardougne cave.");
		talkToKoftik.addDialogStep("I'll take my chances.");
		talkToKoftik.addSubSteps(goDownCastleStairs, enterWestArdougne);

		enterTheDungeon = new ObjectStep(this, ObjectID.UPASS_CAVEENTRANCE2, new WorldPoint(2434, 3315, 0), "Enter the dungeon.", rope1, bow, arrows, spade, plank, bucket, tinderbox);
		climbOverRockslide1 = new ObjectStep(this, ObjectID.ROCKSLIDE2_OBSTACLE_UPASS, new WorldPoint(2480, 9713, 0), "Climb-over rockslide.");
		climbOverRockslide2 = new ObjectStep(this, ObjectID.ROCKSLIDE2_OBSTACLE_UPASS, new WorldPoint(2471, 9706, 0), "Climb-over rockslide.");
		climbOverRockslide3 = new ObjectStep(this, ObjectID.ROCKSLIDE2_OBSTACLE_UPASS, new WorldPoint(2458, 9712, 0), "Climb-over rockslide.");
		talkToKoftikAtBridge = new NpcStep(this, NpcID.CAVEGUIDE_VIS, "Talk to Koftik inside the cave.");
		talkToKoftikAtBridge.addSubSteps(enterTheDungeon, climbOverRockslide1, climbOverRockslide2, climbOverRockslide3);

		searchBagForCloth = new ObjectStep(this, ObjectID.UPASS_GEAR, new WorldPoint(2452, 9715, 0), "Search the abandoned equipment for an oily cloth.");
		useClothOnArrow = new DetailedQuestStep(this, "Use the oily cloth on an arrow.", oilyClothHighlight, arrowsHighlight);
		lightArrow = new ObjectStep(this, ObjectID.FIRE, "Use the fire arrow on the fire next to Koftik to light it. You can also use a tinderbox on the arrow.", fireArrow);
		lightArrow.addIcon(ItemID.UNLITARROW);
		walkNorthEastOfBridge = new DetailedQuestStep(this, new WorldPoint(2447, 9722, 0), "Walk to the room north of Koftik.",
			bow, litArrow);
		shootBridgeRope = new ObjectStep(this, ObjectID.OLDBRIDGE_GUIDEROPE, "Wield your bow and the lit arrow, then shoot the guide-rope.", bow.equipped().highlighted(), litArrowEquipped.highlighted());
		shootBridgeRope.addSubSteps(searchBagForCloth, useClothOnArrow, lightArrow, walkNorthEastOfBridge);

		leaveFallArea = new ObjectStep(this, ObjectID.CAVEROCKPILE, new WorldPoint(2443, 9652, 0), "Follow the path west to leave, climbing over the rockslides on the way.", true)
			.addAlternateObjects(ObjectID.ROCKSLIDE2_OBSTACLE_UPASS);
		// The arrow would point at the closest rockslide, which can be one you've already climbed
		leaveFallArea.setHideWorldArrow(true);
		leaveFallArea.setLinePoints(Arrays.asList(
			new WorldPoint(2485, 9648, 0),
			new WorldPoint(2485, 9645, 0),
			new WorldPoint(2483, 9642, 0),
			new WorldPoint(2483, 9635, 0),
			new WorldPoint(2481, 9629, 0),
			new WorldPoint(2476, 9629, 0),
			new WorldPoint(2476, 9636, 0),
			new WorldPoint(2474, 9637, 0),
			new WorldPoint(2470, 9635, 0),
			new WorldPoint(2467, 9637, 0),
			new WorldPoint(2467, 9639, 0),
			new WorldPoint(2471, 9642, 0),
			new WorldPoint(2471, 9646, 0),
			new WorldPoint(2465, 9646, 0),
			new WorldPoint(2460, 9640, 0),
			new WorldPoint(2460, 9633, 0),
			new WorldPoint(2455, 9633, 0),
			new WorldPoint(2452, 9637, 0),
			new WorldPoint(2452, 9640, 0),
			new WorldPoint(2459, 9645, 0),
			new WorldPoint(2459, 9647, 0),
			new WorldPoint(2454, 9647, 0),
			new WorldPoint(2449, 9650, 0),
			new WorldPoint(2444, 9651, 0)
		));
		talkToKoftikAtBridge.addSubSteps(leaveFallArea);

		collectPlank = new DetailedQuestStep(this, new WorldPoint(2435, 9726, 0), "Pick up the plank in the north room.", plank);
		crossThePit = new ObjectStep(this, ObjectID.OBSTICAL_ROCKSWING_NOROPE, new WorldPoint(2463, 9699, 0), "Swing across the pit " +
			"with a rope.", ropeHighlight);
		crossThePit.addIcon(ItemID.ROPE);
		crossThePit.addSubSteps(collectPlank);
		climbOverRockslide4 = new ObjectStep(this, ObjectID.ROCKSLIDE2_OBSTACLE_UPASS, new WorldPoint(2491, 9691, 0), "Climb-over rockslide");
		climbOverRockslide5 = new ObjectStep(this, ObjectID.ROCKSLIDE2_OBSTACLE_UPASS, new WorldPoint(2482, 9679, 0), "Climb-over rockslide");
		GridPathStep gridPathStep = new GridPathStep(this, "Cross the grid to the lever by trial and error. Cells you've crossed safely and the row past the grid " +
			"are marked green, cells you fell through red. Keep health above 15, and remember the path for Regicide.");
		pullLeverAfterGrid = new ObjectStep(this, ObjectID.PORTCULLIS_LEVER_UP, "Pull the lever to raise the gate.");
		climbOutOfGridPit = new ObjectStep(this, ObjectID.UPASS_GRILLTRAP_HAND_HOLDS, "Climb the protruding rocks to get out of the pit.");
		// The wrapper only passes substeps on to the step shown without puzzle solutions
		gridPathStep.addSubSteps(climbOverRockslide4, climbOverRockslide5, climbOutOfGridPit, pullLeverAfterGrid);
		crossTheGrid = gridPathStep.puzzleWrapStepWithDefaultText("Cross the grid to the lever by trial and error. Keep health above 15, and remember the path for Regicide.");
		crossTheGrid.addSubSteps(climbOverRockslide4, climbOverRockslide5, climbOutOfGridPit, pullLeverAfterGrid);

		passTraps = new ObjectStep(this, ObjectID.UPASS_SPEARTRAP, "Either disable or walk past the traps to the west.");

		collectOrb1 = new ObjectStep(this, ORB_OF_LIGHT1, "Take the first orb of light.");
		plankRock1 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2418, 9681, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankRock1.addIcon(ItemID.WOODPLANK);
		plankRock2 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2418, 9685, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankRock2.addIcon(ItemID.WOODPLANK);
		plankRock3 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2416, 9689, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankRock3.addIcon(ItemID.WOODPLANK);
		collectOrb1.addSubSteps(plankRock1, plankRock2, plankRock3);

		collectOrb2 = new ObjectStep(this, ORB_OF_LIGHT2, new WorldPoint(2385, 9685, 0), "Take the second orb of light north west of the well.");
		collectOrb3 = new ObjectStep(this, ORB_OF_LIGHT3, new WorldPoint(2386, 9677, 0), "Take the third orb of light west of the well. Remember to use a plank on the flat rocks to cross them.");
		plankOrb3Rock1 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2408, 9674, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankOrb3Rock1.addIcon(ItemID.WOODPLANK);
		plankOrb3Rock2 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2404, 9675, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankOrb3Rock2.addIcon(ItemID.WOODPLANK);
		plankOrb3Rock3 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2401, 9675, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankOrb3Rock3.addIcon(ItemID.WOODPLANK);
		plankOrb3Rock4 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2396, 9677, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankOrb3Rock4.addIcon(ItemID.WOODPLANK);
		plankOrb3Rock5 = new ObjectStep(this, ObjectID.UPASS_DOUBLE_SPRINGTRAP_TRIGGER, new WorldPoint(2393, 9676, 0), "Use a plank on the flat rock to cross it.", plankHighlight);
		plankOrb3Rock5.addIcon(ItemID.WOODPLANK);
		collectOrb3.addSubSteps(plankOrb3Rock1, plankOrb3Rock2, plankOrb3Rock3, plankOrb3Rock4, plankOrb3Rock5);
		collectOrb4 = new ObjectStep(this, ObjectID.UPASS_LOGTRAP_TRIGGER, new WorldPoint(2382, 9668, 0), "Search the flat rock to remove the trap and take the fourth orb to the south west of the well.");
		collectOrb4.addDialogStep("Yes, I'll give it a go.");
		// The wall traps between the furnace and the well have to be passed again on the way there and back
		orbsToFurnace = new ObjectStep(this, ObjectID.FURNACE_UPASS, new WorldPoint(2455, 9683, 0), "Return to the furnace to the east, and use the orbs on it. " +
			"Either disable or walk past the traps on the way.", true)
			.addAlternateObjects(ObjectID.UPASS_SPEARTRAP);
		climbDownWell = new ObjectStep(this, ObjectID.CAVE_WELL, new WorldPoint(2417, 9675, 0), "Climb down the well. Either disable or walk past the traps on the way.", true)
			.addAlternateObjects(ObjectID.UPASS_SPEARTRAP);

		navigateMaze = new DetailedQuestStep(this, "If you have 50 Thieving, pick the lock of the gate to the south to skip the maze. " +
			"Otherwise, cross the marked stone bridges. If you fall off a bridge, climb back up and try it again.");
		navigateMaze.addHighlightZones(new Zone[]{new Zone(new WorldPoint(2380, 9634, 0)), new Zone(new WorldPoint(2387, 9631, 0)),
			new Zone(new WorldPoint(2392, 9627, 0)), new Zone(new WorldPoint(2399, 9632, 0)), new Zone(new WorldPoint(2406, 9637, 0))});
		pickCellLock = new ObjectStep(this, ObjectID.CAVE_RAILINGS2, new WorldPoint(2393, 9655, 0), "Pick the lock of the gate to enter the cell. Optionally, search the crate near the well for some food.");
		digMud = new ObjectStep(this, ObjectID.UPASS_MUD, new WorldPoint(2393, 9650, 0), "Dig the loose mud.", spadeHighlight);
		digMud.addIcon(ItemID.SPADE);
		crossLedge = new ObjectStep(this, ObjectID.UPASS_LEDGE, new WorldPoint(2374, 9644, 0), "Cross the ledge.");
		goThroughPipe = new ObjectStep(this, ObjectID.UPASS_PIPE6, new WorldPoint(2418, 9605, 0), "Enter the pipe to the next section.");
		navigateMaze.addSubSteps(pickCellLock, digMud, crossLedge, goThroughPipe);

		searchUnicornCage = new ObjectStep(this, ObjectID.CAVE_RAILINGS3, new WorldPoint(2398, 9605, 0), "Search the unicorn cage.");
		useRailingOnBoulder = new NpcStep(this, NpcID.BOULDER_UPASS, new WorldPoint(2397, 9596, 0), "Use the railing on the boulder.", railingHighlight);
		useRailingOnBoulder.addIcon(ItemID.CAVERAILING);

		searchUnicornCageAgain = new ObjectStep(this, ObjectID.UNICORNCAGE_DESTROYED_UPASS, new WorldPoint(2372, 9605, 0), "Search the cage again.");
		leaveUnicornArea = new ObjectStep(this, ObjectID.UPASS_UNICORN_DOORL, new WorldPoint(2375, 9611, 0), "Enter the tunnel.");
		walkToKnights = new TileStep(this, new WorldPoint(2424, 9715, 0), "Travel through the tunnel to find some knights.");
		walkToKnights.addSubSteps(leaveUnicornArea);

		killJerro = new NpcStep(this, NpcID.UPASS_PALADIN1_VIS, new WorldPoint(2425, 9720, 0), "Kill Sir Jerro and take his badge. Optionally: talk to one of the knights first to receive food and potions.", badgeJerro);
		killCarl = new NpcStep(this, NpcID.UPASS_PALADIN2_VIS, new WorldPoint(2425, 9720, 0), "Kill Sir Carl and take his badge.", badgeCarl);
		killHarry = new NpcStep(this, NpcID.UPASS_PALADIN3_VIS, new WorldPoint(2425, 9720, 0), "Kill Sir Harry and take his badge.", badgeHarry);

		useBadgeJerroOnWell = new ObjectStep(this, ObjectID.BLOODWELL_UPASS, new WorldPoint(2374, 9719, 0), "Use the badges and unicorn horn on the well.", badgeJerroHighlight);
		useBadgeJerroOnWell.addIcon(ItemID.PALADINBADGE1);
		useBadgeHarryOnWell = new ObjectStep(this, ObjectID.BLOODWELL_UPASS, new WorldPoint(2374, 9719, 0), "Use the badges and unicorn horn on the well.", badgeHarryHighlight);
		useBadgeHarryOnWell.addIcon(ItemID.PALADINBADGE3);
		useBadgeCarlOnWell = new ObjectStep(this, ObjectID.BLOODWELL_UPASS, new WorldPoint(2374, 9719, 0), "Use the badges and unicorn horn on the well.", badgeCarlHighlight);
		useBadgeCarlOnWell.addIcon(ItemID.PALADINBADGE2);
		useUnicornHornOnWell = new ObjectStep(this, ObjectID.BLOODWELL_UPASS, new WorldPoint(2374, 9719, 0), "Use the badges and unicorn horn on the well.", unicornHornHighlight);
		useUnicornHornOnWell.addIcon(ItemID.CAVE_UNICORN_HORN);
		useBadgeJerroOnWell.addSubSteps(useBadgeHarryOnWell, useBadgeCarlOnWell, useUnicornHornOnWell);
		openIbansDoor = new ObjectStep(this, ObjectID.CAVETEMPLEDOOR2R, new WorldPoint(2369, 9720, 0), "Open the door at the end of the path.");

		descendCave = new ObjectStep(this, ObjectID.CAVEWALLTUNNEL_UPASS_DOWN, new WorldPoint(2150, 4545, 1), "Follow the edge of the cavern down to enter a cave on the south wall.");
		talkToNiloof = new NpcStep(this, NpcID.UPASSDWARF1, new WorldPoint(2313, 9806, 0), "Talk to Niloof.");
		talkToNiloof.addSubSteps(descendCave);

		talkToKlankForGauntlets = new NpcStep(this, NpcID.UPASSDWARF2, "");
		talkToKlankForGauntlets.addDialogStep("What happened to them?");

		goBackUpToIbansCavern = new ObjectStep(this, ObjectID.CAVEWALLTUNNEL_UPASS_UP, new WorldPoint(2336, 9793, 0), "Return up to Iban's Cavern.");

		// The two bridges over the gaps between the south east corner and the rest of the area
		Zone[] witchAreaBridges = {new Zone(new WorldPoint(2156, 4582, 1)), new Zone(new WorldPoint(2147, 4583, 1))};
		pickUpWitchsCat = new NpcStep(this, NpcID.CAVEWITCHCAT_VIS, new WorldPoint(2131, 4602, 1), "Start from the south east corner of the bridges, and go northwest along them and retrieve the witch's cat.");
		pickUpWitchsCat.addSubSteps(goBackUpToIbansCavern);
		pickUpWitchsCat.addHighlightZones(witchAreaBridges);
		pickUpWitchsCat.setLinePoints(Arrays.asList(
			new WorldPoint(2149, 4547, 1),
			new WorldPoint(2172, 4547, 1),
			new WorldPoint(2172, 4582, 1),
			new WorldPoint(2152, 4582, 1),
			new WorldPoint(2152, 4583, 1),
			new WorldPoint(2144, 4583, 1),
			new WorldPoint(2143, 4585, 1),
			new WorldPoint(2143, 4593, 1),
			new WorldPoint(2142, 4595, 1),
			new WorldPoint(2136, 4595, 1),
			new WorldPoint(2136, 4592, 1),
			new WorldPoint(2132, 4592, 1),
			new WorldPoint(2132, 4600, 1)
		));

		useCatOnDoor = new ObjectStep(this, ObjectID.CAVEWITCH_DOOR, new WorldPoint(2158, 4566, 1), "Use the cat on the witch's door in the south east corner of the area to distract her.", witchsCat);
		useCatOnDoor.addIcon(ItemID.CAVEWITCHCAT);
		useCatOnDoor.addHighlightZones(witchAreaBridges);
		searchWitchsChest = new ObjectStep(this, ObjectID.CAVEWITCHCHEST, new WorldPoint(2157, 4564, 1), "Open the witch's door and search the chest inside. You'll need 4 empty inventory slots.", true)
			.addAlternateObjects(ObjectID.CAVEWITCH_DOOR);

		killHolthion = new NpcStep(this, NpcID.HOLTHION_VIS, new WorldPoint(2133, 4555, 1), "Leave the witch's house through the door. From the south east corner of the area, head west then south along the pathways. " +
			"Kill Holthion and pick up his amulet.", amuletHolthion);
		Zone holthionBridge = new Zone(new WorldPoint(2142, 4562, 1));
		killHolthion.addHighlightZones(witchAreaBridges);
		killHolthion.addHighlightZone(holthionBridge);
		killHolthion.setLinePoints(Arrays.asList(
			new WorldPoint(2169, 4582, 1),
			new WorldPoint(2152, 4582, 1),
			new WorldPoint(2151, 4583, 1),
			new WorldPoint(2142, 4582, 1),
			new WorldPoint(2142, 4556, 1),
			new WorldPoint(2137, 4556, 1)
		));

		killDoomion = new NpcStep(this, NpcID.DOOMION_VIS, new WorldPoint(2135, 4566, 1), "Kill Doomion and pick up his amulet.", amuletDoomion);
		killOthainian = new NpcStep(this, NpcID.OTHAINIAN_VIS, new WorldPoint(2123, 4563, 1), "Kill Othainian and pick up his amulet. Without telegrab runes, " +
			"cross the bridge to his island before killing him.", amuletOthanian);
		useShadowOnDoll = new DetailedQuestStep(this, "Use the shadow on the doll.", ibansShadow, dollOfIbanHighlighted);
		searchDoomionsChest = new ObjectStep(this, ObjectID.UPASSSHUTCHEST1, new WorldPoint(2136, 4578, 1), "Search the chest north of Doomion.");
		searchDoomionsChest.addSubSteps(useShadowOnDoll);
		useAshOnDoll = new DetailedQuestStep(this, "Use the ashes on the doll.", ibansAshes, dollOfIbanHighlighted);
		useDoveOnDoll = new DetailedQuestStep(this, "Use the dove on the doll.", ibansDove, dollOfIbanHighlighted);
		returnToDwarfs = new ObjectStep(this, ObjectID.CAVEWALLTUNNEL_UPASS_DOWN, new WorldPoint(2150, 4545, 1), "Return to the dwarf encampment on the lower level.");
		// The way back crosses the same bridges as the way to Holthion
		returnToDwarfs.addHighlightZones(witchAreaBridges);
		returnToDwarfs.addHighlightZone(holthionBridge);
		pickUpBucket = new ItemStep(this, new WorldPoint(2309, 9798, 0), "Pick up a bucket in the large dwarf encampment building.", bucket);
		pickUpTinderbox = new ItemStep(this, new WorldPoint(2324, 9800, 0), "Pick up a tinderbox in the small dwarf encampment building.", tinderbox);
		useBucketOnBrew = new ObjectStep(this, ObjectID.UPASSDWARFBREWBARREL, new WorldPoint(2327, 9799, 0), "Use a bucket on the brew barrel in the small eastern building of the dwarf encampment.", bucketHighlight);
		useBucketOnBrew.addIcon(ItemID.BUCKET_EMPTY);
		useBucketOnBrew.addSubSteps(pickUpBucket, pickUpTinderbox);
		useBrewOnTomb = new ObjectStep(this, ObjectID.IBANTOMB_LEFT, new WorldPoint(2357, 9802, 0), "Use the bucket of brew on the tomb in the south east corner of the area.", brew);
		useBrewOnTomb.addIcon(ItemID.UPASSDWARFBREW);
		useTinderboxOnTomb = new ObjectStep(this, ObjectID.IBANTOMB_LEFT, new WorldPoint(2357, 9802, 0), "Light the tomb with a tinderbox.", tinderboxHighlight);
		useTinderboxOnTomb.addSubSteps(useAshOnDoll);
		useTinderboxOnTomb.addIcon(ItemID.TINDERBOX);
		killKalrag = new NpcStep(this, NpcID.KALRAG_VIS, new WorldPoint(2356, 9913, 0), "Kill Kalrag the spider. Protect From Melee can keep you safe in this fight.", dollOfIban);
		ascendToHalfSoulless = new ObjectStep(this, ObjectID.CAVEWALLTUNNEL_UPASS_UP, new WorldPoint(2304, 9915, 0), "Ascend to the upper level of the cave again via the north west exit.");
		searchCage = new ObjectStep(this, ObjectID.UPASS_CAGE_DUMMY, new WorldPoint(2135, 4703, 1), "Search the marked cage in the north west of the area while wearing Klank's gauntlets.", klanksGauntletsEquipped);
		searchCage.setLinePoints(Arrays.asList(
			new WorldPoint(2116, 4729, 1),
			new WorldPoint(2116, 4686, 1),
			new WorldPoint(2128, 4686, 1),
			new WorldPoint(2128, 4691, 1),
			new WorldPoint(2129, 4693, 1),
			new WorldPoint(2129, 4696, 1),
			new WorldPoint(2132, 4698, 1),
			new WorldPoint(2138, 4698, 1),
			new WorldPoint(2140, 4700, 1),
			new WorldPoint(2140, 4702, 1),
			new WorldPoint(2136, 4702, 1)
		));
		Zone northWestBridge = new Zone(new WorldPoint(2121, 4686, 1));
		searchCage.addHighlightZone(northWestBridge);
		searchCage.addSubSteps(ascendToHalfSoulless, useDoveOnDoll);

		killDisciple = new NpcStep(this, NpcID.IBANMONK_VIS, new WorldPoint(2163, 4648, 1), "Travel along the pathways from the north west corner of the area to the middle. Kill a disciple of Iban and take their robes.", true, dollOfIban);
		// The line starts in the north west corner, so it crosses the bridge there as well
		Zone templeBridge = new Zone(new WorldPoint(2162, 4663, 1));
		killDisciple.addHighlightZones(new Zone[]{northWestBridge, templeBridge});
		killDisciple.setLinePoints(Arrays.asList(
			new WorldPoint(2117, 4686, 1),
			new WorldPoint(2128, 4686, 1),
			new WorldPoint(2130, 4685, 1),
			new WorldPoint(2134, 4687, 1),
			new WorldPoint(2135, 4689, 1),
			new WorldPoint(2140, 4689, 1),
			new WorldPoint(2140, 4685, 1),
			new WorldPoint(2152, 4685, 1),
			new WorldPoint(2153, 4682, 1),
			new WorldPoint(2153, 4678, 1),
			new WorldPoint(2154, 4676, 1),
			new WorldPoint(2160, 4676, 1),
			new WorldPoint(2160, 4670, 1),
			new WorldPoint(2165, 4670, 1),
			new WorldPoint(2165, 4667, 1),
			new WorldPoint(2162, 4667, 1),
			new WorldPoint(2162, 4660, 1),
			new WorldPoint(2161, 4659, 1),
			new WorldPoint(2161, 4654, 1)
		));
		enterTemple = new ObjectStep(this, ObjectID.UPASS_TEMPLEDOOR_CLOSED_RIGHT, new WorldPoint(2144, 4648, 1), "Enter the Temple of Iban wearing monk robes. Prepare to use Iban's doll on the well, as Iban can deal lots of damage quickly.", robeTopEquipped, robeBottomEquipped);
		enterTemple.addHighlightZones(new Zone[]{northWestBridge, templeBridge, new Zone(new WorldPoint(2161, 4654, 1))});
		enterTemple.setLinePoints(Arrays.asList(
			new WorldPoint(2117, 4686, 1),
			new WorldPoint(2128, 4686, 1),
			new WorldPoint(2130, 4685, 1),
			new WorldPoint(2134, 4687, 1),
			new WorldPoint(2135, 4689, 1),
			new WorldPoint(2140, 4689, 1),
			new WorldPoint(2140, 4685, 1),
			new WorldPoint(2152, 4685, 1),
			new WorldPoint(2153, 4682, 1),
			new WorldPoint(2153, 4678, 1),
			new WorldPoint(2154, 4676, 1),
			new WorldPoint(2160, 4676, 1),
			new WorldPoint(2160, 4670, 1),
			new WorldPoint(2165, 4670, 1),
			new WorldPoint(2165, 4667, 1),
			new WorldPoint(2162, 4667, 1),
			new WorldPoint(2162, 4660, 1),
			new WorldPoint(2161, 4659, 1),
			new WorldPoint(2161, 4654, 1)
		));
		useDollOnWell = new ObjectStep(this, ObjectID.CAVE_TEMPLE_ALTAR, new WorldPoint(2137, 4648, 1), "Right-click USE the doll on the well. Standing north of the well can prevent Iban from hitting.", dollOfIbanHighlighted);
		useDollOnWell.addIcon(ItemID.IBANDOLL);

		talkToKoftikAfterTemple = new NpcStep(this, NpcID.CAVEGUIDE_VIS, new WorldPoint(2444, 9607, 0), "Talk to Koftik.");

		goUpToLathasToFinish = new ObjectStep(this, ObjectID.STAIRS, new WorldPoint(2572, 3296, 0), "Return to King Lathas to finish the quest.");
		talkToKingLathasAfterTemple = new NpcStep(this, NpcID.KINGLATHAS_VIS, new WorldPoint(2578, 3293, 1), "Return to King Lathas to finish the quest.");
		talkToKingLathasAfterTemple.addSubSteps(goUpToLathasToFinish);
	}

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupConditions();
		setupSteps();

		ConditionalStep beginWithLathas = new ConditionalStep(this, goToArdougneCastleFloor2);
		beginWithLathas.addStep(inCastleFloor2, talkToKingLathas);

		ConditionalStep startDungeon = new ConditionalStep(this, enterWestArdougne);
		startDungeon.addStep(inCastleFloor2, goDownCastleStairs);
		startDungeon.addStep(inWestArdougne, talkToKoftik);

		ConditionalStep crossTheBridge = new ConditionalStep(this, enterTheDungeon);
		crossTheBridge.addStep(isInFallArea, leaveFallArea);
		crossTheBridge.addStep(isBeforeRockslide1, climbOverRockslide1);
		crossTheBridge.addStep(isBeforeRockslide2, climbOverRockslide2);
		crossTheBridge.addStep(isBeforeRockslide3, climbOverRockslide3);
		crossTheBridge.addStep(new Conditions(isNorthEastOfBridge, litArrow), shootBridgeRope);
		crossTheBridge.addStep(new Conditions(new Conditions(LogicType.OR, isBeforeBridge, isNorthEastOfBridge), litArrow), walkNorthEastOfBridge);
		crossTheBridge.addStep(new Conditions(new Conditions(LogicType.OR, isBeforeBridge, isNorthEastOfBridge), fireArrow), lightArrow);
		crossTheBridge.addStep(new Conditions(new Conditions(LogicType.OR, isBeforeBridge, isNorthEastOfBridge), oilyCloth), useClothOnArrow);
		crossTheBridge.addStep(new Conditions(new Conditions(LogicType.OR, isBeforeBridge, isNorthEastOfBridge), clothInBag), searchBagForCloth);
		crossTheBridge.addStep(new Conditions(LogicType.OR, isBeforeBridge, isNorthEastOfBridge), talkToKoftikAtBridge);

		ConditionalStep theUndergroundPass = new ConditionalStep(this, climbDownWell);
		theUndergroundPass.addStep(new Conditions(LogicType.NOR, plank), collectPlank);
		theUndergroundPass.addStep(isBeforeThePit, crossThePit);
		theUndergroundPass.addStep(isAfterThePit, climbOverRockslide4);
		theUndergroundPass.addStep(isBeforeTheGrid, climbOverRockslide5);
		theUndergroundPass.addStep(isAtTheGrid, crossTheGrid);
		theUndergroundPass.addStep(isAfterTheGrid, pullLeverAfterGrid);
		theUndergroundPass.addStep(destroyedAllOrbs, climbDownWell);
		// The flat rocks on the north path have to be crossed again on the way back from the first orb
		theUndergroundPass.addStep(new Conditions(orb1, isAtOrb1), plankRock3);
		theUndergroundPass.addStep(new Conditions(orb1, isBeforePlank3), plankRock2);
		theUndergroundPass.addStep(new Conditions(orb1, isBeforePlank2), plankRock1);
		// The same goes for the flat rocks on the path to the third orb, which is a dead end
		theUndergroundPass.addStep(new Conditions(orb3, isAtOrb3), plankOrb3Rock5);
		theUndergroundPass.addStep(new Conditions(orb3, isOnOrb3Path4), plankOrb3Rock4);
		theUndergroundPass.addStep(new Conditions(orb3, isOnOrb3Path3), plankOrb3Rock3);
		theUndergroundPass.addStep(new Conditions(orb3, isOnOrb3Path2), plankOrb3Rock2);
		theUndergroundPass.addStep(new Conditions(orb3, isOnOrb3Path1), plankOrb3Rock1);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2, haveOrb3, haveOrb4), orbsToFurnace);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2, haveOrb3), collectOrb4);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2, isInWellArea), plankOrb3Rock1);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2, isOnOrb3Path1), plankOrb3Rock2);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2, isOnOrb3Path2), plankOrb3Rock3);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2, isOnOrb3Path3), plankOrb3Rock4);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2, isOnOrb3Path4), plankOrb3Rock5);
		theUndergroundPass.addStep(new Conditions(haveOrb1, haveOrb2), collectOrb3);
		theUndergroundPass.addStep(new Conditions(haveOrb1), collectOrb2);
		theUndergroundPass.addStep(isInWellArea, plankRock1);
		theUndergroundPass.addStep(isBeforePlank2, plankRock2);
		theUndergroundPass.addStep(isBeforePlank3, plankRock3);
		theUndergroundPass.addStep(isAtOrb1, collectOrb1);

		theUndergroundPass.addStep(isInTrapCorridor, passTraps);

		ConditionalStep travelThroughPassSection2 = new ConditionalStep(this, crossTheBridge);
		travelThroughPassSection2.addStep(isInGridPit, climbOutOfGridPit);
		travelThroughPassSection2.addStep(isInUndergroundSection2, theUndergroundPass);

		ConditionalStep descendingDeeper = new ConditionalStep(this, pickCellLock);
		descendingDeeper.addStep(isAfterMaze, goThroughPipe);
		descendingDeeper.addStep(isInMaze, navigateMaze);
		descendingDeeper.addStep(isBeforeLedge, crossLedge);
		descendingDeeper.addStep(isInsideCell, digMud);
		descendingDeeper.addStep(new Conditions(isInUnicornArea, railing), useRailingOnBoulder);
		descendingDeeper.addStep(isInUnicornArea, searchUnicornCage);

		ConditionalStep travelThroughPassSection3 = new ConditionalStep(this, crossTheBridge);
		travelThroughPassSection3.addStep(isInUndergroundSection3, descendingDeeper);
		travelThroughPassSection3.addStep(isInUndergroundSection2, theUndergroundPass);

		ConditionalStep killedAUnicorn = new ConditionalStep(this, travelThroughPassSection3);
		killedAUnicorn.addStep(new Conditions(isInKnightsArea, usedHorn, usedBadgeCarl, usedBadgeHarry, usedBadgeJerro), openIbansDoor);
		killedAUnicorn.addStep(new Conditions(isInKnightsArea, usedHorn, usedBadgeCarl, usedBadgeHarry, haveBadgeJerro), useBadgeJerroOnWell);
		killedAUnicorn.addStep(new Conditions(isInKnightsArea, usedHorn, usedBadgeCarl, haveBadgeHarry, haveBadgeJerro), useBadgeHarryOnWell);
		killedAUnicorn.addStep(new Conditions(isInKnightsArea, usedHorn, haveBadgeCarl, haveBadgeHarry, haveBadgeJerro), useBadgeCarlOnWell);
		killedAUnicorn.addStep(new Conditions(isInKnightsArea, haveBadgeCarl, haveBadgeHarry, haveBadgeJerro), useUnicornHornOnWell);
		killedAUnicorn.addStep(new Conditions(isBeforeIbansDoor, new Conditions(LogicType.NOR, haveBadgeJerro)), killJerro);
		killedAUnicorn.addStep(new Conditions(isBeforeIbansDoor, new Conditions(LogicType.NOR, haveBadgeCarl)), killCarl);
		killedAUnicorn.addStep(new Conditions(isBeforeIbansDoor, new Conditions(LogicType.NOR, haveBadgeHarry)), killHarry);
		killedAUnicorn.addStep(isInKnightsArea, walkToKnights);
		killedAUnicorn.addStep(new Conditions(haveUnicornHorn, isInUnicornArea2), leaveUnicornArea);
		killedAUnicorn.addStep(isInUnicornArea2, searchUnicornCageAgain);

		ConditionalStep gettingToFinalSection = new ConditionalStep(this, travelThroughPassSection3);
		gettingToFinalSection.addStep(isInKnightsArea, openIbansDoor);
		gettingToFinalSection.addStep(isInUnicornArea2, leaveUnicornArea);

		ConditionalStep talkingToNiloof = new ConditionalStep(this, gettingToFinalSection);
		talkingToNiloof.addStep(isInDwarfCavern, talkToNiloof);
		talkingToNiloof.addStep(isInFinalArea, descendCave);

		goTalkToKlankForGauntlets = new ConditionalStep(this, gettingToFinalSection, "Talk to Klank to obtain his gauntlets. Have a free inventory slot. If you've done so before, you may need to pay 5,000gp for them.");
		goTalkToKlankForGauntlets.addStep(isInDwarfCavern, talkToKlankForGauntlets);
		goTalkToKlankForGauntlets.addStep(isInFinalArea, descendCave);

		ConditionalStep theWitch = new ConditionalStep(this, gettingToFinalSection);
		theWitch.addStep(new Conditions(isInFinalArea, givenWitchCat), searchWitchsChest);
		theWitch.addStep(new Conditions(isInFinalArea, witchsCat), useCatOnDoor);
		theWitch.addStep(isInFinalArea, pickUpWitchsCat);
		theWitch.addStep(new Conditions(isInDwarfCavern, haveKlanksGauntlets), goBackUpToIbansCavern);
		theWitch.addStep(new Conditions(isInDwarfCavern), goTalkToKlankForGauntlets);

		ConditionalStep imbuingTheDoll = new ConditionalStep(this, gettingToFinalSection);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea, dollImbued, dollAshed, kalragKilled, doveSmeared, robeBottom, robeTop), enterTemple);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea, dollImbued, dollAshed, kalragKilled, doveSmeared), killDisciple);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, dollAshed, kalragKilled, doveSmeared), ascendToHalfSoulless);
		imbuingTheDoll.addStep(new Conditions(dollImbued, dollAshed, kalragKilled, ibansDove), useDoveOnDoll);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea, dollImbued, dollAshed, kalragKilled, klanksGauntlets), searchCage);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, dollAshed, kalragKilled, klanksGauntlets), ascendToHalfSoulless);
		imbuingTheDoll.addStep(new Conditions(dollImbued, dollAshed, kalragKilled), goTalkToKlankForGauntlets);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, dollAshed), killKalrag);
		imbuingTheDoll.addStep(new Conditions(dollImbued, pouredBrew, ibansAshes), useAshOnDoll);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, pouredBrew, tinderbox), useTinderboxOnTomb);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, brew, tinderbox), useBrewOnTomb);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, new Conditions(LogicType.OR, brew, pouredBrew)), pickUpTinderbox);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, bucket, tinderbox), useBucketOnBrew);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued, bucket), pickUpTinderbox);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern, dollImbued), pickUpBucket);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea, dollImbued), returnToDwarfs);
		imbuingTheDoll.addStep(new Conditions(ibansShadow), useShadowOnDoll);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea, amuletHolthion, amuletDoomion, amuletOthanian), searchDoomionsChest);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea, amuletHolthion, amuletDoomion), killOthainian);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea, amuletHolthion), killDoomion);
		imbuingTheDoll.addStep(new Conditions(isInFinalArea), killHolthion);
		imbuingTheDoll.addStep(new Conditions(isInDwarfCavern), goBackUpToIbansCavern);

		ConditionalStep goDestroyDoll = new ConditionalStep(this, gettingToFinalSection);
		goDestroyDoll.addStep(new Conditions(isInTemple), useDollOnWell);
		goDestroyDoll.addStep(new Conditions(isInFinalArea, robeBottom, robeTop), enterTemple);
		goDestroyDoll.addStep(isInFinalArea, killDisciple);
		goDestroyDoll.addStep(isInDwarfCavern, ascendToHalfSoulless);

		ConditionalStep wrappingUp = new ConditionalStep(this, goUpToLathasToFinish);
		wrappingUp.addStep(isInPostIbanArea, talkToKoftikAfterTemple);
		wrappingUp.addStep(inCastleFloor2, talkToKingLathasAfterTemple);

		return new ImmutableMap.Builder<Integer, QuestStep>()
			.put(0, beginWithLathas)
			.put(1, startDungeon)
			.put(2, crossTheBridge)
			.put(3, travelThroughPassSection2)
			.put(4, travelThroughPassSection3)
			.put(5, killedAUnicorn)
			.put(6, talkingToNiloof)
			.put(7, theWitch)
			.put(8, imbuingTheDoll)
			.put(9, goDestroyDoll)
			.put(10, wrappingUp)
			.build();
	}

	@Override
	public List<ItemRequirement> getItemRequirements()
	{
		ArrayList<ItemRequirement> reqs = new ArrayList<>();
		reqs.add(rope2);
		reqs.add(bow);
		reqs.add(arrows);
		reqs.add(spade);
		reqs.add(plank);
		reqs.add(bucket);
		reqs.add(tinderbox);
		reqs.add(combatEquipment);
		return reqs;
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		ArrayList<ItemRequirement> reqs = new ArrayList<>();
		reqs.add(food);
		reqs.add(staminaPotions);
		reqs.add(coins);
		reqs.add(agilityPotions);
		reqs.add(telegrabRunes);
		return reqs;
	}

	@Override
	public List<String> getCombatRequirements()
	{
		ArrayList<String> reqs = new ArrayList<>();
		reqs.add("3 Demons (level 91, safespottable)");
		reqs.add("3 Paladins (level 62, safespottable)");
		reqs.add("Kalrag (level 89)");
		reqs.add("Disciple of Iban (level 13)");
		return reqs;
	}

	@Override
	public List<String> getNotes()
	{
		ArrayList<String> notes = new ArrayList<>();
		notes.add("Kalrag attacks with melee only, so Protect From Melee can keep you safe in that fight.");
		notes.add("The 3 Demons can be easily safespotted by staying on the connecting bridges.");
		notes.add("Using the bow provided for combat can save inventory space.");
		notes.add("Bring all items with you to start the quest, as leaving the dungeon will require you to restart from the beginning.");
		notes.add("Make sure you don't have a piece of railing in your bank, or you won't be able to get one during the quest.");
		return notes;
	}

	@Override
	public List<Requirement> getGeneralRequirements()
	{
		ArrayList<Requirement> req = new ArrayList<>();
		req.add(new QuestRequirement(QuestHelperQuest.BIOHAZARD, QuestState.FINISHED));
		req.add(new SkillRequirement(Skill.RANGED, 25, true));
		return req;
	}

	@Override
	public QuestPointReward getQuestPointReward()
	{
		return new QuestPointReward(5);
	}

	@Override
	public List<ExperienceReward> getExperienceRewards()
	{
		return Arrays.asList(
				new ExperienceReward(Skill.AGILITY, 3000),
				new ExperienceReward(Skill.ATTACK, 3000));
	}

	@Override
	public List<ItemReward> getItemRewards()
	{
		return Arrays.asList(
				new ItemReward("Iban's Staff", ItemID.IBANSTAFF, 1),
				new ItemReward("Klank's gauntlets", ItemID.KLANKS_GAUNTLETS, 1));
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return Collections.singletonList(new UnlockReward("Ability to cast Iban Blast"));
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		List<PanelDetails> allSteps = new ArrayList<>();
		allSteps.add(new PanelDetails("Starting out", Arrays.asList(talkToKingLathas, talkToKoftik)));
		allSteps.add(new PanelDetails("The Underground Pass", Arrays.asList(talkToKoftikAtBridge, shootBridgeRope, crossThePit,
			crossTheGrid, passTraps, collectOrb1, collectOrb2, collectOrb3, collectOrb4, orbsToFurnace,
			climbDownWell), rope2, bow, arrows, spade, plank, bucket, tinderbox, combatEquipment));
		allSteps.add(new PanelDetails("Descending Deeper", Arrays.asList(navigateMaze, searchUnicornCage, useRailingOnBoulder)));
		allSteps.add(new PanelDetails("Cold-blooded Killing", Arrays.asList(searchUnicornCageAgain, walkToKnights, killJerro, killCarl, killHarry, useBadgeJerroOnWell, openIbansDoor)));
		allSteps.add(new PanelDetails("The Witch Kardia", Arrays.asList(talkToNiloof, goTalkToKlankForGauntlets, pickUpWitchsCat, useCatOnDoor, searchWitchsChest)));
		allSteps.add(new PanelDetails("Imbuing the Doll", Arrays.asList(killHolthion, killDoomion, killOthainian, searchDoomionsChest, returnToDwarfs, useBucketOnBrew, useBrewOnTomb, useTinderboxOnTomb, killKalrag, searchCage)));
		allSteps.add(new PanelDetails("Entering the Temple", Arrays.asList(killDisciple, enterTemple, useDollOnWell)));
		allSteps.add(new PanelDetails("Foggy Memories", Arrays.asList(talkToKoftikAfterTemple, talkToKingLathasAfterTemple)));
		return allSteps;
	}
}
