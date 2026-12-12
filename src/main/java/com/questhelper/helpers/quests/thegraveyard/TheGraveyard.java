/*
 * Copyright (c) 2026, pajlada <rasmus.karlsson@pajlada.com>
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
package com.questhelper.helpers.quests.thegraveyard;

import com.questhelper.bank.banktab.BankSlotIcons;
import com.questhelper.collections.ItemCollections;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.Conditions;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.npc.NpcRequirement;
import com.questhelper.requirements.player.InInstanceRequirement;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.quest.QuestRequirement;
import static com.questhelper.requirements.util.LogicHelper.and;
import static com.questhelper.requirements.util.LogicHelper.not;
import static com.questhelper.requirements.util.LogicHelper.or;
import com.questhelper.requirements.util.Operation;
import com.questhelper.requirements.var.VarbitRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import com.questhelper.rewards.ExperienceReward;
import com.questhelper.rewards.ItemReward;
import com.questhelper.rewards.QuestPointReward;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.DigStep;
import com.questhelper.steps.NpcStep;
import com.questhelper.steps.ObjectStep;
import com.questhelper.steps.QuestStep;
import com.questhelper.steps.TileStep;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;

/// Used the Wiki while making this guide! [https://oldschool.runescape.wiki/w/The_Graveyard](https://oldschool.runescape.wiki/w/The_Graveyard) Thanks Wiki :)
public class TheGraveyard extends BasicQuestHelper
{
	// Required items
	ItemRequirement sampleRequirement;
	ItemRequirement olafsParchment;

	// Recommended items
	ItemRequirement energyRestorePotion;

	// Mid-quest item requirements
	ItemRequirement itemAcquiredDuringQuest;

	// Zones

	// Miscellaneous requirements
	VarbitRequirement hasFinishedCertainTask;

	// Steps
	NpcStep talkToOlafToStartQuest;
	private Zone firstArea;
	private Zone firstArea2;
	private Zone secondArea;
	private Zone secondArea2;
	private Zone thirdArea;
	private ZoneRequirement inFirstArea;
	private ZoneRequirement inSecondArea;
	private ZoneRequirement inThirdArea;
	private ItemRequirement spade;
	private ItemRequirement coins;
	private ConditionalStep cGetParchment;
	private NpcStep talkToVolf;
	private VarbitRequirement onBoat;
	private NpcStep talkToVolfToSailWithHim;
	private ItemRequirement anyAxe;
	private ObjectStep sailToWeissmere;
	private ZoneRequirement inWeissmereTopLevel;
	private ZoneRequirement inWeissmereCave;
	private ItemRequirement combatGear;
	private ObjectStep getBronzeAxe;
	private ObjectStep chopProw;
	private VarbitRequirement needToUnblockProw;
	private NpcStep talkToVolfOnWeissmere1;
	private ItemRequirement captainsLogShut;
	private ObjectStep climbOverProw;
	private ObjectStep getCaptainsLogFromChest;
	private ObjectStep climbOverProw2;
	private NpcStep talkToVolfOnWeissmere2;
	private ItemRequirement spyglass;
	private NpcStep talkToVolfOnWeissmere3;
	private ObjectStep climbTheMast;
	private NpcStep killSkeletonFremenniks;
	private InInstanceRequirement inInstance;
	private NpcStep talkToBrundtAfterFirstWeissmereVisit;
	private DetailedQuestStep readTheCaptainsLog;
	private ItemRequirement captainsLog;
	private ItemRequirement captainsLogEnchanted;
	private NpcStep talkToBrundtAfterReadingTheCaptainsLog;
	private ObjectStep talkToFossegrimen;
	private ItemRequirement arcticPineLogs;
	private ItemRequirement soulRunes;
	private ItemRequirement chisel;
	private ItemRequirement knife;
	private ItemRequirement arcticPineStake;
	private ItemRequirement arcticPineStakeInfused;
	private ItemRequirement arcticPineStakeEnchanted;
	private ItemRequirement soulEssence;
	private ObjectStep talkToFossegrimenEnchantLog;
	private NpcStep talkToBrundtForANewCaptainsLog;
	private NpcStep talkToBrundtWithEnchantedStakes;
	private DetailedQuestStep makeStakes;
	private DetailedQuestStep makeSoulEssence;
	private ItemRequirement fireTalisman;
	private ObjectStep infuseStakesEnterFireAltar;
	private TileStep infuseStakes2;
	private TileStep infuseStakes2_01;
	private TileStep infuseStakes2_02;
	private TileStep infuseStakes2_03;
	private TileStep infuseStakes2_04;
	private TileStep infuseStakes2_05;
	private TileStep infuseStakes2_06;
	private DetailedQuestStep enchantStakes;
	private DetailedQuestStep enchantStakes_01;
	private DetailedQuestStep enchantStakes_02;
	private DetailedQuestStep enchantStakes_03;
	private DetailedQuestStep enchantStakes_04;
	private DetailedQuestStep enchantStakes_05;
	private DetailedQuestStep enchantStakes_06;
	private VarbitRequirement inCutscene;
	private ZoneRequirement inFireAltarRegion;
	private VarbitRequirement anyStakesEnchanted;
	private NpcStep talkToWarriorInRellekkaToSailToWeissmere;
	private VarbitRequirement needShortcut;
	private Conditions anySkeletonsNearby;
	private VarbitRequirement needToStake1;
	private VarbitRequirement needToStake2;
	private VarbitRequirement needToStake3;
	private VarbitRequirement needToStake4;
	private VarbitRequirement needToStake5;
	private VarbitRequirement needToStake6;
	private DetailedQuestStep talkToFossegrimenInCutscene;
	private ObjectStep getBronzeAxe2;
	private ItemRequirement oneArcticPineStakeEnchanted;
	private ZoneRequirement inWeissmereTopLevelStake1Bridge1;
	private ZoneRequirement inWeissmereTopLevelStake1Bridge2;
	private ZoneRequirement inWeissmereTopLevelStake1Bridge3;
	private ObjectStep stake1Hop1;
	private ObjectStep stake1Hop2;
	private ObjectStep stake1Hop3;
	private NpcStep stake1Kill;
	private ObjectStep stake1Plant;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge1;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge2;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge3;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge4;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge5;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge6;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge7;
	private ZoneRequirement inWeissmereTopLevelStake2Bridge8;
	private ObjectStep stake2Hop1;
	private ObjectStep stake2Hop2;
	private ObjectStep stake2Hop3;
	private ObjectStep stake2Hop4;
	private ObjectStep stake2Hop5;
	private ObjectStep stake2Hop6;
	private ObjectStep stake2Hop7;
	private ObjectStep stake2Hop8;
	private NpcStep stake2Kill;
	private ObjectStep stake2Plant;
	private ZoneRequirement inWeissmereTopLevelStake3Bridge1;
	private ZoneRequirement inWeissmereTopLevelStake3Bridge2;
	private Conditions inWeissmereTopLevelStake3Bridge3;
	private ObjectStep stake3Hop1;
	private ObjectStep stake3Hop2;
	private ObjectStep stake3Hop3;
	private ObjectStep stake3Hop4;
	private NpcStep stake3Kill;
	private ObjectStep stake3Plant;
	private ZoneRequirement shortcutZone1;
	private ZoneRequirement shortcutZone2;
	private ZoneRequirement shortcutZone3;
	private ObjectStep unlockShortcut01;
	private ObjectStep unlockShortcut02;
	private ObjectStep unlockShortcut03;
	private ObjectStep unlockShortcut04;
	private ZoneRequirement enterCaveZone1;
	private ConditionalStep cEnterCaveWithShortcut;
	private ZoneRequirement atStake4;
	private ObjectStep stake4Hop1;
	private NpcStep stake4Kill;
	private ObjectStep stake4Plant;
	private ZoneRequirement atStake5Pre01;
	private ZoneRequirement atStake5Pre02;
	private ZoneRequirement atStake5;
	private ObjectStep stake5Hop1;
	private ObjectStep stake5Hop2;
	private ObjectStep stake5Hop3;
	private ObjectStep stake5Hop4;
	private NpcStep stake5Kill;
	private ObjectStep stake5Plant;
	private ZoneRequirement atStake6Pre01;
	private ZoneRequirement atStake6Pre02;
	private ZoneRequirement atStake6;
	private ObjectStep stake6Hop1;
	private ObjectStep stake6Hop2;
	private ObjectStep stake6Hop3;
	private ObjectStep stake6Hop4;
	private ObjectStep stake6Hop5;
	private NpcStep stake6Kill;
	private ObjectStep stake6Plant;
	private NpcRequirement raeunNearby;
	private ConditionalStep cPlantLastStake;
	private ZoneRequirement atStake7;
	private ConditionalStep cFightRaeun;
	private NpcStep returnToBrundt;
	private NpcStep talkToOlafTheBard;
	private NpcStep returnToBrundtAgain;
	private ZoneRequirement inVision;
	private NpcRequirement volfInVision;
	private NpcRequirement olafInVision;
	private NpcRequirement brundtInVision;
	private NpcRequirement raeunInVision;
	private ConditionalStep cVision;
	private NpcStep talkToBrundtAfterVision;
	private ZoneRequirement weissmereStaging1;
	private ItemRequirement food;
	private ItemRequirement prayerPotions;
	private ItemRequirement escapeTeleport;

	@Override
	protected void setupZones()
	{
		firstArea = new Zone(new WorldPoint(2689, 10116, 0), new WorldPoint(2707, 10141, 0));
		firstArea2 = new Zone(new WorldPoint(2707, 10118, 0), new WorldPoint(2739, 10148, 0));
		secondArea = new Zone(new WorldPoint(2691, 10143, 0), new WorldPoint(2706, 10170, 0));
		secondArea2 = new Zone(new WorldPoint(2707, 10149, 0), new WorldPoint(2735, 10170, 0));
		thirdArea = new Zone(new WorldPoint(2726, 10154, 0), new WorldPoint(2749, 10170, 0));
	}

	@Override
	protected void setupRequirements()
	{
		// Requirements + Recommended items
		sampleRequirement = new ItemRequirement("Bucket", ItemID.BUCKET_EMPTY);
		var passedParchmentPoint = new VarbitRequirement(VarbitID.GRAVEYARD, 8, Operation.GREATER_EQUAL);
		olafsParchment = new ItemRequirement("Parchment", ItemID.OLAF2_ULFRIC_NOTE).alsoCheckBank().hideConditioned(passedParchmentPoint);
		olafsParchment.setTooltip("Only needed if you have it, if not bring a spade.");
		var hasParchment = new ItemRequirement("Parchment", ItemID.OLAF2_ULFRIC_NOTE).alsoCheckBank();

		// 5000 coins to rent a boat
		coins = new ItemRequirement("Coins", ItemID.COINS, 5000);

		spade = new ItemRequirement("Spade", ItemID.SPADE).hideConditioned(or(passedParchmentPoint, hasParchment));

		anyAxe = new ItemRequirement("Any axe", ItemCollections.AXES).canBeObtainedDuringQuest();

		combatGear = new ItemRequirement("Combat gear", -1, -1).isNotConsumed();
		combatGear.setDisplayItemId(BankSlotIcons.getCombatGear());

		food = new ItemRequirement("Food", -1, -1);
		food.setDisplayItemId(BankSlotIcons.getFood());

		prayerPotions = new ItemRequirement("Prayer potions", ItemCollections.PRAYER_POTIONS, -1);
		prayerPotions.addAlternates(ItemCollections.SUPER_RESTORE_POTIONS);

		escapeTeleport = new ItemRequirement("Any teleport to escape", -1, -1);

		spyglass = new ItemRequirement("Spyglass", ItemID.SAILING_CHARTING_SPYGLASS).canBeObtainedDuringQuest();

		arcticPineLogs = new ItemRequirement("Arctic pine logs", ItemID.ARCTIC_PINE_LOG, 7);
		soulRunes = new ItemRequirement("Soul rune", ItemID.SOULRUNE, 21);
		chisel = new ItemRequirement("Chisel or hammer", ItemID.CHISEL).isNotConsumed();
		chisel.addAlternates(ItemID.HAMMER);

		knife = new ItemRequirement("Knife", ItemID.KNIFE).isNotConsumed();

		fireTalisman = new ItemRequirement("Fire talisman", ItemCollections.FIRE_ALTAR).isNotConsumed();

		energyRestorePotion = new ItemRequirement("Stamina potion", ItemCollections.STAMINA_POTIONS);

		// Mid-quest item requirements
		captainsLogShut = new ItemRequirement("Captain's log", ItemID.GRAVEYARD_LOGBOOK_STORMBROW_SHUT);

		captainsLog = new ItemRequirement("Captain's log", ItemID.GRAVEYARD_LOGBOOK_STORMBROW);
		captainsLog.setTooltip("You can get another one from Brundt in Rellekka.");
		captainsLogEnchanted = new ItemRequirement("Captain's log", ItemID.GRAVEYARD_LOGBOOK_STORMBROW_ENCHANTED).alsoCheckBank();
		captainsLogEnchanted.setTooltip("You can get an unenchanted version from Brundt in Rellekka, then get it enchanted by Fossegrimen");

		arcticPineStake = new ItemRequirement("Arctic pine stake", ItemID.GRAVEYARD_BASIC_STAKE, 7);
		arcticPineStakeInfused = new ItemRequirement("Infused arctic pine stake", ItemID.GRAVEYARD_INFUSED_STAKE, 7);
		arcticPineStakeEnchanted = new ItemRequirement("Enchanted arctic pine stake", ItemID.GRAVEYARD_ENCHANTED_STAKE, 7).alsoCheckBank();
		soulEssence = new ItemRequirement("Soul essence", ItemID.GRAVEYARD_SOUL_ESSENCE, 21);


		itemAcquiredDuringQuest = new ItemRequirement("Book of Lore", ItemID.BOOK_OF_ASTROLOGY);

		hasFinishedCertainTask = new VarbitRequirement(VarbitID.PORT_TASK_SLOT_2_ID, 2);

		inFirstArea = new ZoneRequirement(firstArea, firstArea2);
		inSecondArea = new ZoneRequirement(secondArea, secondArea2);
		inThirdArea = new ZoneRequirement(thirdArea);

		inWeissmereTopLevel = new ZoneRequirement(new Zone(11070));
		inWeissmereCave = new ZoneRequirement(
			new Zone(10661),
			new Zone(10917),
			new Zone(11173),
			new Zone(10660),
			new Zone(10916),
			new Zone(11172),
			new Zone(10659),
			new Zone(10915),
			new Zone(11171)
		);
		inFireAltarRegion = new ZoneRequirement(new Zone(10315));

		onBoat = new VarbitRequirement(VarbitID.SAILING_BOARDED_BOAT, 1);
		inInstance = new InInstanceRequirement();
		inCutscene = new VarbitRequirement(VarbitID.CUTSCENE_STATUS, 1);

		weissmereStaging1 = ZoneRequirement.square(2752, 3994, 0, 2762, 3969, 0);

		needToUnblockProw = new VarbitRequirement(VarbitID.GRAVEYARD_STAGING_DOOR_UNBLOCKED, 0);

		anyStakesEnchanted = new VarbitRequirement(VarbitID.GRAVEYARD_STAKES_ENCHANTED, 1, Operation.GREATER_EQUAL);

		needShortcut = new VarbitRequirement(VarbitID.GRAVEYARD_SHORTCUT_UNLOCKED, 0);

		anySkeletonsNearby = or(
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_1_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_2_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_3_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_4_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_5_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_6_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_MINIONS_1_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_MINIONS_2_COMBAT),
			new NpcRequirement(NpcID.GRAVEYARD_ECHO_GUARD_MINIONS_3_COMBAT)
		);

		needToStake1 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_1, 0);
		needToStake2 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_2, 0);
		needToStake3 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_3, 0);
		needToStake4 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_4, 0);
		needToStake5 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_5, 0);
		needToStake6 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_6, 0);

		var plantedLastStake = new VarbitRequirement(VarbitID.GRAVEYARD, 58, Operation.GREATER_EQUAL);

		oneArcticPineStakeEnchanted = arcticPineStakeEnchanted.quantity(1);
		oneArcticPineStakeEnchanted.setConditionToHide(plantedLastStake);

		inWeissmereTopLevelStake1Bridge1 = ZoneRequirement.square(2760, 3994, 0, 2749, 4013, 0);
		inWeissmereTopLevelStake1Bridge2 = ZoneRequirement.square(2759, 4006, 0, 2769, 4017, 0);
		inWeissmereTopLevelStake1Bridge3 = ZoneRequirement.square(2757, 4029, 0, 2770, 4017, 0);

		inWeissmereTopLevelStake2Bridge1 = new ZoneRequirement(new WorldPoint(2770, 4021, 0));
		inWeissmereTopLevelStake2Bridge2 = ZoneRequirement.square(2772, 4026, 0, 2779, 4017, 0);
		inWeissmereTopLevelStake2Bridge3 = new ZoneRequirement(new WorldPoint(2777, 4025, 0));
		inWeissmereTopLevelStake2Bridge4 = ZoneRequirement.square(2784, 4016, 0, 2780, 4031, 0);
		inWeissmereTopLevelStake2Bridge5 = new ZoneRequirement(new WorldPoint(2787, 4022, 0));
		inWeissmereTopLevelStake2Bridge6 = ZoneRequirement.square(2797, 4014, 0, 2788, 4024, 0);
		inWeissmereTopLevelStake2Bridge7 = ZoneRequirement.square(2796, 4020, 0, 2816, 4001, 0);
		inWeissmereTopLevelStake2Bridge8 = ZoneRequirement.square(2818, 4020, 0, 2802, 4031, 0);

		inWeissmereTopLevelStake3Bridge1 = new ZoneRequirement(new WorldPoint(2807, 4001, 0));
		inWeissmereTopLevelStake3Bridge2 = ZoneRequirement.square(2808, 4002, 0, 2818, 3978, 0);
		inWeissmereTopLevelStake3Bridge3 = or(ZoneRequirement.square(2798, 3983, 0, 2792, 3967, 0), ZoneRequirement.square(2791, 3965, 0, 2817, 3977, 0));

		shortcutZone1 = ZoneRequirement.square(2807, 3986, 0, 2773, 4007, 0);
		shortcutZone2 = ZoneRequirement.square(2773, 3998, 0, 2775, 3997, 0);
		shortcutZone3 = ZoneRequirement.square(2772, 4002, 0, 2768, 3988, 0);

		enterCaveZone1 = ZoneRequirement.square(2763, 3987, 0, 2775, 3967, 0);

		atStake4 = ZoneRequirement.square(2772, 10508, 0, 2759, 10498, 0);

		atStake5Pre01 = new ZoneRequirement(new WorldPoint(2760, 10548, 0));
		atStake5Pre02 = ZoneRequirement.square(2758, 10550, 0, 2768, 10559, 0);
		atStake5 = ZoneRequirement.square(2760, 10559, 0, 2774, 10568, 0);

		atStake6Pre01 = new ZoneRequirement(new WorldPoint(2760, 10548, 0));
		atStake6Pre02 = ZoneRequirement.square(2675, 10552, 0, 2678, 10557, 0);
		atStake6 = ZoneRequirement.square(2673, 10557, 0, 2663, 10549, 0);

		atStake7 = ZoneRequirement.square(2711, 10536, 0, 2729, 10520, 0);
		raeunNearby = new NpcRequirement(NpcID.RAEUN);

		// TODO: AAAAAAAAA - is this correct? weird no states here and npcs just disappearing
		inVision = new ZoneRequirement(new Zone(5220));

		volfInVision = new NpcRequirement(NpcID.GRAVEYARD_VOLF_ECHO);
		olafInVision = new NpcRequirement(NpcID.GRAVEYARD_OLAF_ECHO);
		brundtInVision = new NpcRequirement(NpcID.GRAVEYARD_BRUNDT_ECHO);
		raeunInVision = new NpcRequirement(NpcID.GRAVEYARD_RAEUN_ECHO);
	}

	void setupSteps()
	{

		// Talk to Olaf to start the quest
		talkToOlafToStartQuest = new NpcStep(this, NpcID.OLAF, new WorldPoint(2724, 3729, 0), "Talk to Olaf Hradson near the entrance to Keldagrim to start the quest.", olafsParchment);
		talkToOlafToStartQuest.addDialogStep("Yes.");

		// Get the parchment from the brine rat cavern if the user hasn't already brought it
		var digNextToWindsweptTree = DigStep.withCustomSpadeRequirement(this, new WorldPoint(2748, 3732, 0), "Dig next to the windswept tree near the entrance to Keldagrim and enter the Brine Rat Cavern.", spade);
		digNextToWindsweptTree.setWhenToHighlight(DigStep.WhenToHighlight.OnTile);
		var searchPainting = new ObjectStep(this, ObjectID.OLAF2_SKULL_PUZZLE_WALL, new WorldPoint(2707, 10147, 0), "Search the picture wall in the north room.");
		var openGate = new ObjectStep(this, ObjectID.OLAF2_RUSTY_GATE_PUZZLE, new WorldPoint(2725, 10168, 0), "Open the gate on the walkway.");
		var searchChest = new ObjectStep(this, ObjectID.OLAF2_CHEST_CLOSED, new WorldPoint(2740, 10164, 0), "Search the chest in the wreck for the parchment.");
		searchChest.addAlternateObjects(ObjectID.OLAF2_CHEST_OPEN);
		cGetParchment = new ConditionalStep(this, digNextToWindsweptTree, "Re-obtain Olaf's parchment from the brine rat cavern.");
		cGetParchment.addStep(inThirdArea, searchChest);
		cGetParchment.addStep(inSecondArea, openGate);
		cGetParchment.addStep(inFirstArea, searchPainting);

		// Talk to Volf with the parchment
		talkToVolf = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2654, 3694, 0), "Talk to Volf Olafson in Rellekka.", olafsParchment, coins);
		talkToVolf.addDialogStep("I don't think I have one that can, no."); // if paying to use Volf's boat
		talkToVolf.addDialogStep("Yes."); // if paying to use Volf's boat

		// Talk to Volf to sail with him.
		talkToVolfToSailWithHim = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2654, 3694, 0), "Talk to Volf Olafson in Rellekka, ready to sail to Weissmere.");
		talkToVolfToSailWithHim.addDialogStep("Yes"); // when boarding the boat
		talkToVolfToSailWithHim.addDialogStep("Yes."); // when returning to the graveyard through the dialogue

		sailToWeissmere = new ObjectStep(this, ObjectID.SAILING_MOORING_DISEMBARK, new WorldPoint(2754, 3968, 0), "Sail to Weissmere. Avoid the Kraken!");

		getBronzeAxe = new ObjectStep(this, ObjectID.GY_STAGING_POI_1, new WorldPoint(2758, 3979, 0), "Get a bronze axe from the crate to the north.");
		getBronzeAxe.addDialogStep("Yes.");

		chopProw = new ObjectStep(this, ObjectID.GY_STAGING_DOOR_BLOCKED, new WorldPoint(2762, 3970, 0), "Chop the prow to the east.", anyAxe);

		talkToVolfOnWeissmere1 = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2758, 3975, 0), "Talk to Volf in Weissmere.");

		climbOverProw = new ObjectStep(this, ObjectID.GY_STAGING_DOOR, new WorldPoint(2762, 3970, 0), "Pass through the prow.");
		getCaptainsLogFromChest = new ObjectStep(this, ObjectID.GY_STAGING_LOGBOOK_CHEST_CLOSED, new WorldPoint(2766, 3970, 0), "Open the chest to the east.");
		getCaptainsLogFromChest.addSubSteps(climbOverProw);

		climbOverProw2 = new ObjectStep(this, ObjectID.GY_STAGING_DOOR, new WorldPoint(2762, 3970, 0), "Pass through the prow.");
		talkToVolfOnWeissmere2 = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2758, 3975, 0), "Talk to Volf on Weissmere with the captain's log.", captainsLogShut);
		talkToVolfOnWeissmere2.addDialogStep("Talk about the Graveyard.");
		talkToVolfOnWeissmere2.addSubSteps(climbOverProw2);

		talkToVolfOnWeissmere3 = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2758, 3975, 0), "Talk to Volf on Weissmere about what to do next.");
		talkToVolfOnWeissmere3.addDialogStep("Talk about the Graveyard.");
		talkToVolfOnWeissmere2.addSubSteps(talkToVolfOnWeissmere3);

		climbTheMast = new ObjectStep(this, ObjectID.GY_STAGING_MAST_OP, new WorldPoint(2762, 3975, 0), "Climb the mast", spyglass);

		killSkeletonFremenniks = new NpcStep(this, new int[]{
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_1,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_2,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_3,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_4,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_VOLF,
		}, new WorldPoint(2759, 3974, 0), "Kill the skeleton minions. Focus the rangers first. Protect from melee helps avoid most damage.", true);

		talkToBrundtAfterFirstWeissmereVisit = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the Rellekka longhall after your first visit to Weissmere.");
		talkToBrundtAfterFirstWeissmereVisit.addDialogStep("Ask about Weissmere.");

		readTheCaptainsLog = new DetailedQuestStep(this, "Read the captain's log.", captainsLog.highlighted());
		readTheCaptainsLog.addDialogStep("Ask about Weissmere.");

		talkToBrundtAfterReadingTheCaptainsLog = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the longhall on Rellekka after reading the captain's log.", captainsLog);
		talkToBrundtAfterReadingTheCaptainsLog.addDialogStep("Ask about Weissmere.");

		talkToFossegrimen = new ObjectStep(this, ObjectID.VIKING_LAKE_SHRINE_ALTAR, new WorldPoint(2626, 3598, 0), "Talk to Fossegrimen south of Rellekka about the binding stakes.", captainsLog);
		talkToFossegrimen.addDialogStep("Ask about the logbook.");
		talkToFossegrimen.addDialogStep("So how do I stop Ræun?");
		talkToFossegrimen.addDialogStep("Can you enchant the logbook?");
		// talkToFossegrimen.addDialogStep("Ask about Weissmere.");

		// in case you lost the log
		talkToBrundtForANewCaptainsLog = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the longhall on Rellekka to get the captains log back.");
		talkToBrundtForANewCaptainsLog.addDialogStep("Ask about Weissmere.");
		talkToBrundtAfterReadingTheCaptainsLog.addSubSteps(talkToBrundtForANewCaptainsLog);

		talkToFossegrimenEnchantLog = new ObjectStep(this, ObjectID.VIKING_LAKE_SHRINE_ALTAR, new WorldPoint(2626, 3598, 0), "Ask Fossegrimen south of Rellekka to enchant your captain's log.", captainsLog);
		talkToFossegrimenEnchantLog.addDialogStep("Ask about the logbook.");
		talkToFossegrimenEnchantLog.addDialogStep("Can you enchant the logbook?");

		makeStakes = new DetailedQuestStep(this, "Make arctic pine stakes.", captainsLogEnchanted, arcticPineLogs.highlighted(), knife.highlighted());

		makeSoulEssence = new DetailedQuestStep(this, "Make soul essence by using your chisel or hammer on the soul runes. DON'T MAKE TOO MANY.", soulRunes.highlighted(), chisel.highlighted());

		infuseStakesEnterFireAltar = new ObjectStep(this, ObjectID.FIRETEMPLE_RUINED_NEW, new WorldPoint(3312, 3254, 0), "Infuse the stakes with the soul essence at any astral except the Blood Altar, Soul Altar, or the Ourania Altar. I will guide you to the fire altar, but another altar is also fine.", captainsLogEnchanted, arcticPineStake.highlighted(), soulEssence, fireTalisman);

		var infuseStakesText = "Infuse the stakes with the soul essence at any astral except the Blood Altar, Soul Altar, or the Ourania Altar. I will guide you to the fire altar, but another altar is also fine.";
		infuseStakes2 = new TileStep(this, new WorldPoint(2584, 4840, 0), infuseStakesText, captainsLogEnchanted, arcticPineStake.highlighted(), soulEssence, fireTalisman);
		infuseStakes2_01 = new TileStep(this, new WorldPoint(2584, 4840, 0), infuseStakesText, captainsLogEnchanted, arcticPineStake.quantity(6).highlighted(), soulEssence.quantity(18), fireTalisman);
		infuseStakes2_02 = new TileStep(this, new WorldPoint(2584, 4840, 0), infuseStakesText, captainsLogEnchanted, arcticPineStake.quantity(5).highlighted(), soulEssence.quantity(15), fireTalisman);
		infuseStakes2_03 = new TileStep(this, new WorldPoint(2584, 4840, 0), infuseStakesText, captainsLogEnchanted, arcticPineStake.quantity(4).highlighted(), soulEssence.quantity(12), fireTalisman);
		infuseStakes2_04 = new TileStep(this, new WorldPoint(2584, 4840, 0), infuseStakesText, captainsLogEnchanted, arcticPineStake.quantity(3).highlighted(), soulEssence.quantity(9), fireTalisman);
		infuseStakes2_05 = new TileStep(this, new WorldPoint(2584, 4840, 0), infuseStakesText, captainsLogEnchanted, arcticPineStake.quantity(2).highlighted(), soulEssence.quantity(6), fireTalisman);
		infuseStakes2_06 = new TileStep(this, new WorldPoint(2584, 4840, 0), infuseStakesText, captainsLogEnchanted, arcticPineStake.quantity(1).highlighted(), soulEssence.quantity(3), fireTalisman);
		infuseStakes2.addSubSteps(infuseStakes2_01, infuseStakes2_02, infuseStakes2_03, infuseStakes2_04, infuseStakes2_05, infuseStakes2_06);

		enchantStakes = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.highlighted());
		enchantStakes.addDialogStep("Yes.");
		// TODO: Confirm that this substep assignment makes sense
		talkToFossegrimenInCutscene = new DetailedQuestStep(this, "Talk to Fossegrimen in the cutscene.");
		enchantStakes.addSubSteps(talkToFossegrimenInCutscene);
		enchantStakes_01 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(6).highlighted());
		enchantStakes_01.addDialogStep("Yes.");
		enchantStakes_02 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(5).highlighted());
		enchantStakes_02.addDialogStep("Yes.");
		enchantStakes_03 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(4).highlighted());
		enchantStakes_03.addDialogStep("Yes.");
		enchantStakes_04 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(3).highlighted());
		enchantStakes_04.addDialogStep("Yes.");
		enchantStakes_05 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(2).highlighted());
		enchantStakes_05.addDialogStep("Yes.");
		enchantStakes_06 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(1).highlighted());
		enchantStakes_06.addDialogStep("Yes.");
		enchantStakes.addSubSteps(enchantStakes_01, enchantStakes_02, enchantStakes_03, enchantStakes_04, enchantStakes_05, enchantStakes_06);

		talkToBrundtWithEnchantedStakes = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the longhall on Rellekka with the enchanted stakes.", arcticPineStakeEnchanted);
		talkToBrundtWithEnchantedStakes.addDialogStep("Ask about Weissmere.");
		talkToBrundtWithEnchantedStakes.addDialogStep("What do you mean?");

		// TODO: combat gear and food requirement
		talkToWarriorInRellekkaToSailToWeissmere = new NpcStep(this, NpcID.GRAVEYARD_WARBAND_BOARDING_NPC, new WorldPoint(2632, 3704, 0), "Talk to the Fremennik warrior on the longest dock in Rellekka to sail to Weissmere. You can only escape combat encounters here by teleporting out.");
		talkToWarriorInRellekkaToSailToWeissmere.addDialogStep("Yes.");

		getBronzeAxe2 = new ObjectStep(this, ObjectID.GY_STAGING_POI_1, new WorldPoint(2758, 3979, 0), "Get a bronze axe from the crate to the north.");
		getBronzeAxe2.addDialogStep("Yes.");

		var anySkeletonCaptain = new int[]{
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_1_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_2_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_3_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_4_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_5_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_6_COMBAT,
		};

		// Plant stake 1:
		stake1Hop1 = new ObjectStep(this, ObjectID.GY_BRIDGE01_FIXED01, new WorldPoint(2756, 3993, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);
		stake1Hop2 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_13, new WorldPoint(2760, 4005, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);
		stake1Hop3 = new ObjectStep(this, ObjectID.GY_WRECK_OBSTACLE01_VISIBLE, new WorldPoint(2766, 4017, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);
		stake1Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2763, 4025, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the first Binding Stake.", true, oneArcticPineStakeEnchanted);
		stake1Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2763, 4025, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);
		stake1Hop1.addSubSteps(stake1Hop2, stake1Hop3, stake1Kill, stake1Plant);

		// Plant stake 2:
		stake2Hop1 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_1, new WorldPoint(2769, 4020, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Hop2 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_2, new WorldPoint(2771, 4021, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Hop3 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_3, new WorldPoint(2776, 4023, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Hop4 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_4, new WorldPoint(2778, 4025, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Hop5 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_5, new WorldPoint(2785, 4022, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Hop6 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_6, new WorldPoint(2788, 4021, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Hop7 = new ObjectStep(this, ObjectID.GRAVEYARD_MAST_BALANCING_CLICK_1, new WorldPoint(2793, 4016, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Hop8 = new ObjectStep(this, ObjectID.GY_WRECK_OBSTACLE02, new WorldPoint(2808, 4019, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		stake2Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2809, 4025, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the second Binding Stake.", true, oneArcticPineStakeEnchanted);
		// [2026-12-08T21:29:39Z 6339] varbit GRAVEYARD_ECHO_CAPTAIN_DEAD_2 (16963) 0 -> 1
		stake2Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2809, 4025, 0), "Place the second Binding Stake.", oneArcticPineStakeEnchanted);
		// [2026-12-08T21:30:52Z 6461] varbit GRAVEYARD_ECHO_STAKED_2 (16969) 0 -> 1
		stake2Hop1.addSubSteps(stake2Hop2, stake2Hop3, stake2Hop3, stake2Hop4, stake2Hop5, stake2Hop6, stake2Hop7, stake2Hop8, stake2Kill, stake2Plant);

		stake3Hop1 = new ObjectStep(this, ObjectID.GY_WRECK_OBSTACLE02, new WorldPoint(2808, 4019, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);
		stake3Hop2 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_8, new WorldPoint(2806, 4002, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);
		stake3Hop3 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_9, new WorldPoint(2808, 4000, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);
		stake3Hop4 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_1, new WorldPoint(2813, 3977, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);
		stake3Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2811, 3973, 0), "Kill the Skeleton captains guarding the Echo of Ræun, then place the third Binding Stake.", true, oneArcticPineStakeEnchanted);
		// [2026-12-08T21:38:45Z 7249] varbit GRAVEYARD_ECHO_CAPTAIN_DEAD_3 (16964) 0 -> 1
		stake3Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2811, 3973, 0), "Place the third Binding Stake.", oneArcticPineStakeEnchanted);
		// [2026-12-08T21:38:55Z 7265] varbit GRAVEYARD_ECHO_STAKED_3 (16970) 0 -> 1
		stake3Hop1.addSubSteps(stake3Hop2, stake3Hop3, stake3Hop4, stake3Kill, stake3Plant);

		unlockShortcut01 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_10, new WorldPoint(2795, 3983, 0), "Unlock the shortcut to the cave on Weissmere.", anyAxe);
		unlockShortcut02 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_11, new WorldPoint(2775, 3999, 0), "Unlock the shortcut to the cave on Weissmere.", anyAxe);
		unlockShortcut03 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_12, new WorldPoint(2773, 3997, 0), "Unlock the shortcut to the cave on Weissmere.", anyAxe);
		unlockShortcut04 = new ObjectStep(this, ObjectID.GY_BRIDGE01_BROKEN03, new WorldPoint(2770, 3991, 0), "Unlock the shortcut to the cave on Weissmere.", anyAxe);
		// [2026-12-08T21:45:16Z 7900] varbit GRAVEYARD_SHORTCUT_UNLOCKED (16978) 0 -> 1
		unlockShortcut01.addSubSteps(unlockShortcut02, unlockShortcut03, unlockShortcut04);

		var enterCave01 = new ObjectStep(this, ObjectID.GY_STAGING_DOOR, new WorldPoint(2762, 3970, 0), "");
		var enterCave02 = new ObjectStep(this, ObjectID.GY_BRIDGE01_FIXED02, new WorldPoint(2770, 3988, 0), "");
		var enterCave03 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_12, new WorldPoint(2773, 3997, 0), "");
		var enterCave04 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_11, new WorldPoint(2775, 3999, 0), "");
		var enterCave05 = new ObjectStep(this, ObjectID.GRAVEYARD_CAVE_ENTRY, new WorldPoint(2801, 3995, 0), "");
		cEnterCaveWithShortcut = new ConditionalStep(this, enterCave01, "Enter the cave entrance in the middle of Weissmere.");
		cEnterCaveWithShortcut.addStep(shortcutZone2, enterCave04);
		cEnterCaveWithShortcut.addStep(shortcutZone1, enterCave05);
		cEnterCaveWithShortcut.addStep(shortcutZone3, enterCave03);
		cEnterCaveWithShortcut.addStep(enterCaveZone1, enterCave02);

		stake4Hop1 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_1, new WorldPoint(2762, 10509, 0), "Run along the agility lap until you get to the fourth Echo of Ræun, kill the Skeleton captain, then plant the fourth stake.", oneArcticPineStakeEnchanted);
		stake4Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2767, 10502, 0), "Kill the Skeleton captain, then plant the fourth stake.", true, oneArcticPineStakeEnchanted);
		stake4Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2767, 10502, 0), "Plant the fourth stake.", oneArcticPineStakeEnchanted);
		stake4Hop1.addSubSteps(stake4Kill, stake4Plant);

		stake5Hop1 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_1, new WorldPoint(2762, 10509, 0), "Return to the agility course and continue until you get to the fifth Echo of Ræun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		stake5Hop2 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_1, new WorldPoint(2760, 10546, 0), "Run along the agility lap until you get to the fifth Echo of Ræun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		stake5Hop3 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_2, new WorldPoint(2760, 10550, 0), "Run along the agility lap until you get to the fifth Echo of Ræun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		stake5Hop4 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_3, new WorldPoint(2763, 10558, 0), "Run along the agility lap until you get to the fifth Echo of Ræun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		stake5Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2768, 10565, 0), "Kill the Skeleton captain, then plant the fifth stake.", true, oneArcticPineStakeEnchanted);
		stake5Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2768, 10565, 0), "Plant the fifth stake.", oneArcticPineStakeEnchanted);
		stake5Hop1.addSubSteps(stake5Hop2, stake5Hop3, stake5Hop4, stake5Kill, stake5Plant);

		stake6Hop1 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_3, new WorldPoint(2763, 10558, 0), "Run along the agility lap until you get to the sixth Echo of Ræun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		stake6Hop2 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_2, new WorldPoint(2760, 10550, 0), "Run along the agility lap until you get to the sixth Echo of Ræun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		stake6Hop3 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_1, new WorldPoint(2760, 10546, 0), "Run along the agility lap until you get to the sixth Echo of Ræun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		stake6Hop4 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_1, new WorldPoint(2679, 10554, 0), "Run along the agility lap until you get to the sixth Echo of Ræun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		stake6Hop5 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_2, new WorldPoint(2674, 10553, 0), "Run along the agility lap until you get to the sixth Echo of Ræun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		stake6Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2668, 10552, 0), "Kill the Skeleton captain, then plant the sixth stake.", true, oneArcticPineStakeEnchanted);
		stake6Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2668, 10552, 0), "Plant the sixth stake.", oneArcticPineStakeEnchanted);
		stake6Hop1.addSubSteps(stake6Hop2, stake6Hop3, stake6Hop4, stake6Hop5, stake6Kill, stake6Plant);

		var killBossTravel01 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_2, new WorldPoint(2674, 10553, 0), "", oneArcticPineStakeEnchanted);
		var killBossTravel02 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_1, new WorldPoint(2679, 10554, 0), "", oneArcticPineStakeEnchanted);
		var killBossTravel03 = new ObjectStep(this, ObjectID.GRAVEYARD_BOSS_LEDGE_CLIMB_DOWN, new WorldPoint(2719, 10519, 0), "", oneArcticPineStakeEnchanted);
		killBossTravel03.addDialogStep("Yes.");
		var killBossTravel04 = new ObjectStep(this, ObjectID.GY_RAEUN_STAKE_NO_STAKE, new WorldPoint(2719, 10528, 0), "", oneArcticPineStakeEnchanted);
		killBossTravel04.addDialogStep("Yes.");
		cPlantLastStake = new ConditionalStep(this, talkToWarriorInRellekkaToSailToWeissmere, "Finish the agility course, then plant the seventh stake, ready to fight Ræun.");
		cPlantLastStake.addStep(atStake7, killBossTravel04);
		cPlantLastStake.addStep(atStake6, killBossTravel01);
		cPlantLastStake.addStep(atStake6Pre02, killBossTravel02);
		cPlantLastStake.addStep(inWeissmereCave, killBossTravel03);
		cPlantLastStake.addStep(inWeissmereTopLevel, cEnterCaveWithShortcut);

		var killBoss = new NpcStep(this, NpcID.RAEUN, new WorldPoint(2719, 10528, 0), "", oneArcticPineStakeEnchanted);
		killBoss.addDialogStep("Yes.");

		var killBossSpawn = new ObjectStep(this, ObjectID.GY_RAEUN_STAKE_NOT_DEFEATED, new WorldPoint(2719, 10528, 0), "");

		cFightRaeun = new ConditionalStep(this, talkToWarriorInRellekkaToSailToWeissmere, "Kill Ræun in the Weissmere cave.\n\nProtect from Melee avoids most normal damage.\n\nWhen she screams AAAAAAAGH, step away and pray mage until she splashes you.\n\nWhen she chains you, you will take increased damage until you free one of the chain fremennik warriors.\n\nWhen she spins in place, move behind her to avoid the attack. At 40% health she enrages and spawns attacks on the ground. Avoid these.\n\nIf you get hit by any special attacks, the warriors will become recaptured. Focus on avoiding attacks and freeing the warriors.");
		cFightRaeun.setOverlayText("Kill Ræun in the Weissmere cave. Fight details in the sidebar.");
		cFightRaeun.addStep(and(atStake7, not(raeunNearby)), killBossSpawn);
		cFightRaeun.addStep(atStake7, killBoss);
		cFightRaeun.addStep(atStake6, killBossTravel01);
		cFightRaeun.addStep(atStake6Pre02, killBossTravel02);
		cFightRaeun.addStep(inWeissmereCave, killBossTravel03);
		cFightRaeun.addStep(inWeissmereTopLevel, cEnterCaveWithShortcut);

		returnToBrundt = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Return to Brundt the Chieftain in the longhall on Rellekka to report on Ræun's death. You can talk to the Fremennik Warrior on the Weissmere dock to be sent back to Rellekka.");
		returnToBrundt.addDialogStep("Ask about Weissmere.");

		talkToOlafTheBard = new NpcStep(this, NpcID.VIKING_OLAF, new WorldPoint(2672, 3684, 0), "Talk to Olaf the Bard north-east of the Rellekka longhall and request a memorial song about the events on Weissmere.");

		returnToBrundtAgain = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Tell Brundt the Chieftain in the Rellekka longhall that Olaf is ready.");
		returnToBrundtAgain.addDialogStep("Ask about Weissmere.");

		var talkToVolfInVision = new NpcStep(this, NpcID.GRAVEYARD_VOLF_ECHO, new WorldPoint(1308, 6440, 0), "");
		var talkToOlafInVision = new NpcStep(this, NpcID.GRAVEYARD_OLAF_ECHO, new WorldPoint(1320, 6460, 0), "");
		var talkToBrundtInVision = new NpcStep(this, NpcID.GRAVEYARD_BRUNDT_ECHO, new WorldPoint(1311, 6416, 0), "");
		var talkToRaeunInVision = new NpcStep(this, NpcID.GRAVEYARD_RAEUN_ECHO, new WorldPoint(1312, 6437, 0), "");
		cVision = new ConditionalStep(this, talkToRaeunInVision, "Talk to Volf, Olaf, and Brundt in the Vision, then \"free\" Ræun.");
		cVision.addStep(and(volfInVision), talkToVolfInVision);
		cVision.addStep(and(olafInVision), talkToOlafInVision);
		cVision.addStep(and(brundtInVision), talkToBrundtInVision);
		cVision.addStep(and(raeunInVision), talkToRaeunInVision);

		talkToBrundtAfterVision = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Return to Brundt the Chieftain in the longhall on Rellekka after your vision.");
		talkToBrundtAfterVision.addDialogStep("Ask about Weissmere.");
	}

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupSteps();

		var steps = new HashMap<Integer, QuestStep>();

		var cStartingOff = new ConditionalStep(this, cGetParchment);
		cStartingOff.addStep(olafsParchment, talkToOlafToStartQuest);
		steps.put(0, talkToOlafToStartQuest);

		steps.put(2, talkToOlafToStartQuest);

		steps.put(3, cStartingOff);

		steps.put(4, talkToOlafToStartQuest);

		// if talking to Olaf without parchment, this varbit gets set. Presumably this allows you quick exit from the cavern after getting the parchment
		// [2026-11-28T14:03:53Z 1010] varbit GRAVEYARD_RETRIEVE_PARCHMENT (16960) 0 -> 1

		var cTalkToVolf = new ConditionalStep(this, cGetParchment);
		cTalkToVolf.addStep(olafsParchment, talkToVolf);
		steps.put(6, cTalkToVolf);

		steps.put(8, talkToVolf);
		steps.put(10, talkToVolf);
		steps.put(12, talkToVolf);

		// "I have one that should be able to." - bring your own boat
		// "I don't think I have one that can, no." - use Volf's boat
		// I, pajlada, will try to use Volf's boat for this first run through of the quest.

		// If you agreed to use Volf's boat:
		// [2026-11-28T14:24:28Z 3068] varbit GRAVEYARD_VOLF_BOAT (16953) 0 -> 1
		// [2026-11-28T14:24:28Z 3068] varbit GRAVEYARD (16952) 12 -> 14
		// NEW SECTION: Sailing the seas?
		steps.put(14, talkToVolfToSailWithHim);

		// after agreeing to hop on Volf's boat:
		// [2026-11-28T14:25:49Z 3203] varbit GRAVEYARD (16952) 14 -> 16
		// [2026-11-28T14:25:49Z 3203] varbit SAILING_BOAT_SPAWNED (19121) 3 -> 0
		var cSailToWeissmereWithVolf = new ConditionalStep(this, talkToVolfToSailWithHim);
		cSailToWeissmereWithVolf.addStep(onBoat, sailToWeissmere);
		steps.put(16, cSailToWeissmereWithVolf);


		// 16 -> 17: just boarded weissmere for the first time with Volf's boat
		// [2026-11-28T14:35:41Z 4191] varbit SAILING_BOARDED_BOAT_LAST_MOORING_POINT (19147) 35 -> 61
		// [2026-11-28T14:35:42Z 4192] varbit GRAVEYARD (16952) 16 -> 17

		var cWeissmere1 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		cWeissmere1.addStep(and(inWeissmereTopLevel, needToUnblockProw, not(anyAxe)), getBronzeAxe);
		cWeissmere1.addStep(and(inWeissmereTopLevel, needToUnblockProw), chopProw);
		cWeissmere1.addStep(and(inWeissmereTopLevel), talkToVolfOnWeissmere1);
		steps.put(17, cWeissmere1);

		// 17 -> 18 after talking to Volf after landing in weissmere.
		// You can talk to him in Rellekka, and they'll talk as if they're in weissmere still xD

		var cWeissmere2 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		cWeissmere2.addStep(and(inWeissmereTopLevel, captainsLogShut, weissmereStaging1), talkToVolfOnWeissmere2);
		cWeissmere2.addStep(and(inWeissmereTopLevel, captainsLogShut), climbOverProw2);

		cWeissmere2.addStep(and(inWeissmereTopLevel, needToUnblockProw, not(anyAxe)), getBronzeAxe);
		cWeissmere2.addStep(and(inWeissmereTopLevel, needToUnblockProw), chopProw);

		cWeissmere2.addStep(and(inWeissmereTopLevel, weissmereStaging1), climbOverProw);
		cWeissmere2.addStep(and(inWeissmereTopLevel), getCaptainsLogFromChest);

		steps.put(18, cWeissmere2);

		// 18 -> 19: handed book to volf

		var cWeissmere3 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		cWeissmere3.addStep(and(inWeissmereTopLevel, not(spyglass)), talkToVolfOnWeissmere3);
		cWeissmere3.addStep(and(inWeissmereTopLevel, spyglass), climbTheMast);

		steps.put(19, cWeissmere3);

		// 19 -> 20: after climbing the mast - skeletons are down there with volf!!!!

		var cWeissmere4 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		cWeissmere4.addStep(and(inWeissmereTopLevel, inInstance), killSkeletonFremenniks);
		cWeissmere4.addStep(and(inWeissmereTopLevel, not(spyglass)), talkToVolfOnWeissmere3);
		cWeissmere4.addStep(and(inWeissmereTopLevel, spyglass), climbTheMast);

		steps.put(20, cWeissmere4);
		// 20 -> 21 -> 22 after finishing dialogue with the skeletons, before the actual combat
		steps.put(21, cWeissmere4);
		steps.put(22, cWeissmere4);
		steps.put(23, cWeissmere4);

		// 22 -> 23 after killing enough skeletons
		// TODO: can you break this cutscene?
		// 23 -> 26 after being teleported back

		steps.put(26, talkToBrundtAfterFirstWeissmereVisit);

		// 26 -> 28 after talking to Brundt and getting the logbook back
		steps.put(28, readTheCaptainsLog);

		// 28 -> 30 after reading the captain's log
		steps.put(30, talkToBrundtAfterReadingTheCaptainsLog);

		// 30 -> 32: talked to brundt, he told us to talk to Fossegrimen.
		steps.put(32, talkToFossegrimen);

		// 32 -> 34 after talking to fossegrimen and being told to subdue the spirit again
		steps.put(34, talkToFossegrimen);
		// 34 -> 36 after asking fossegrimen how to stop raeun and being informed about how to make the stakes

		var cMakeStakes = new ConditionalStep(this, talkToBrundtForANewCaptainsLog);
		// NOTE: If a user makes one, infuses it, it can be spaghetti. Assume user makes all stakes first. If a user deposits some stakes, it will be messed up. It should recover once the user has everything they need though

		cMakeStakes.addStep(inCutscene, talkToFossegrimenInCutscene);

		// 5. Return to Brundt!
		cMakeStakes.addStep(arcticPineStakeEnchanted, talkToBrundtWithEnchantedStakes);

		// 4. Enchant stakes
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStakeInfused), enchantStakes);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(6)), enchantStakes_01);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(5)), enchantStakes_02);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(4)), enchantStakes_03);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(3)), enchantStakes_04);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(2)), enchantStakes_05);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(1)), enchantStakes_06);

		// 3. Infuse stakes at fire altar
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake, soulEssence, inFireAltarRegion), infuseStakes2);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(6), soulEssence.quantity(18), inFireAltarRegion), infuseStakes2_01);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(5), soulEssence.quantity(15), inFireAltarRegion), infuseStakes2_02);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(4), soulEssence.quantity(12), inFireAltarRegion), infuseStakes2_03);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(3), soulEssence.quantity(9), inFireAltarRegion), infuseStakes2_04);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(2), soulEssence.quantity(6), inFireAltarRegion), infuseStakes2_05);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(1), soulEssence.quantity(3), inFireAltarRegion), infuseStakes2_06);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake, soulEssence), infuseStakesEnterFireAltar);

		// 1. Make stakes
		cMakeStakes.addStep(and(captainsLogEnchanted, not(arcticPineStake)), makeStakes);

		// 2. Make soul essence
		cMakeStakes.addStep(and(captainsLogEnchanted, not(soulEssence)), makeSoulEssence);
		cMakeStakes.addStep(captainsLog, talkToFossegrimenEnchantLog);

		steps.put(36, cMakeStakes);
		steps.put(38, cMakeStakes);
		steps.put(40, cMakeStakes);
		steps.put(42, cMakeStakes);

		// 42 -> 43: shown Brundt the enchanted stakes. time to sail across the seas and die
		// TODO: New section, require combat equipment & food, and a teleport to scape

		steps.put(43, talkToWarriorInRellekkaToSailToWeissmere);

		// 43 -> 47: arrived in weissmere

		// NOTE: For this step, I have _not_ tested how things behave if you teleport out after each stake planting.
		// That would be good to do to sanity check the conditional steps
		var cPlantStakes = new ConditionalStep(this, talkToWarriorInRellekkaToSailToWeissmere);

		cPlantStakes.addStep(and(inWeissmereTopLevel, needShortcut, not(anyAxe)), getBronzeAxe2);

		cPlantStakes.addStep(and(needToStake1, inWeissmereTopLevelStake1Bridge3, anySkeletonsNearby), stake1Kill);
		cPlantStakes.addStep(and(needToStake1, inWeissmereTopLevelStake1Bridge3), stake1Plant);

		cPlantStakes.addStep(and(or(needToStake2), inWeissmereTopLevelStake2Bridge8, anySkeletonsNearby), stake2Kill);
		cPlantStakes.addStep(and(or(needToStake2), inWeissmereTopLevelStake2Bridge8), stake2Plant);
		cPlantStakes.addStep(and(or(needToStake2), inWeissmereTopLevelStake2Bridge7), stake2Hop8);

		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge3, anySkeletonsNearby), stake3Kill);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge3), stake3Plant);

		cPlantStakes.addStep(and(or(needShortcut), shortcutZone3), unlockShortcut04);
		cPlantStakes.addStep(and(or(needShortcut), shortcutZone2), unlockShortcut03);
		cPlantStakes.addStep(and(or(needShortcut), shortcutZone1), unlockShortcut02);
		cPlantStakes.addStep(and(or(needShortcut), inWeissmereTopLevelStake3Bridge3), unlockShortcut01);

		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge2), stake3Hop4);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge1), stake3Hop3);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake2Bridge8), stake3Hop1);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake2Bridge7), stake3Hop2);

		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge6), stake2Hop7);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge5), stake2Hop6);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge4), stake2Hop5);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge3), stake2Hop4);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge2), stake2Hop3);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge1), stake2Hop2);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake1Bridge3), stake2Hop1);

		cPlantStakes.addStep(and(or(needToStake1, needToStake2, needToStake3), inWeissmereTopLevelStake1Bridge2), stake1Hop3);
		cPlantStakes.addStep(and(or(needToStake1, needToStake2, needToStake3), inWeissmereTopLevelStake1Bridge1), stake1Hop2);
		cPlantStakes.addStep(and(or(needToStake1, needToStake2, needToStake3), inWeissmereTopLevel), stake1Hop1);

		cPlantStakes.addStep(and(needToStake2, inWeissmereTopLevel), stake1Hop1);

		cPlantStakes.addStep(and(or(needToStake4, needToStake5, needToStake6), inWeissmereTopLevel), cEnterCaveWithShortcut);

		cPlantStakes.addStep(and(or(needToStake4), atStake4, anySkeletonsNearby), stake4Kill);
		cPlantStakes.addStep(and(or(needToStake4), atStake4), stake4Plant);
		cPlantStakes.addStep(and(or(needToStake4), inWeissmereCave), stake4Hop1);

		cPlantStakes.addStep(and(or(needToStake5), atStake5Pre02), stake5Hop4);
		cPlantStakes.addStep(and(or(needToStake5), atStake5Pre01), stake5Hop3);
		cPlantStakes.addStep(and(or(needToStake5), atStake4), stake5Hop1);
		cPlantStakes.addStep(and(or(needToStake5), atStake5, anySkeletonsNearby), stake5Kill);
		cPlantStakes.addStep(and(or(needToStake5), atStake5), stake5Plant);
		cPlantStakes.addStep(and(or(needToStake5), inWeissmereCave), stake5Hop2);

		cPlantStakes.addStep(and(or(needToStake6), atStake6Pre02), stake6Hop5);
		cPlantStakes.addStep(and(or(needToStake6), atStake6Pre01), stake6Hop3);
		cPlantStakes.addStep(and(or(needToStake6), atStake5), stake6Hop1);
		cPlantStakes.addStep(and(or(needToStake6), atStake5Pre02), stake6Hop2);
		cPlantStakes.addStep(and(or(needToStake6), atStake6, anySkeletonsNearby), stake6Kill);
		cPlantStakes.addStep(and(or(needToStake6), atStake6), stake6Plant);
		cPlantStakes.addStep(and(or(needToStake6), inWeissmereCave), stake6Hop4);

		steps.put(47, cPlantStakes);

		// lol
		// [2026-12-08T22:11:25Z 10515] varbit GRAVEYARD (16952) 47 -> 56

		steps.put(56, cPlantLastStake);

		steps.put(58, cFightRaeun);

		// After killing the boss:
		// [2026-12-09T18:32:06Z 1829] varbit GRAVEYARD_VOLF_TREASURE (16961) 0 -> 1
		// [2026-12-09T18:32:06Z 1829] varbit GRAVEYARD (16952) 58 -> 60
		steps.put(60, returnToBrundt);

		// 60 -> 62: after talking to Brundt about Ræun's "subduing"
		steps.put(62, talkToOlafTheBard);

		// 62 -> 64: after telling Olaf of the happenings in Weissmere
		var cReturnToBrundtAgain = new ConditionalStep(this, returnToBrundtAgain);
		cReturnToBrundtAgain.addStep(inVision, cVision);
		steps.put(64, cReturnToBrundtAgain);

		// 64 -> 66: after talking to raeun in the vision

		steps.put(66, talkToBrundtAfterVision);

		return steps;
	}

	@Override
	public List<Requirement> getGeneralRequirements()
	{
		return List.of(
			new QuestRequirement(QuestHelperQuest.THE_FREMENNIK_EXILES, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.OLAFS_QUEST, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.PANDEMONIUM, QuestState.FINISHED),
			new SkillRequirement(Skill.SAILING, 65, false /* TODO: Confirm boostability */),
			new SkillRequirement(Skill.AGILITY, 65, false /* TODO: Confirm boostability */),
			new SkillRequirement(Skill.WOODCUTTING, 56, false /* TODO: Confirm boostability */),
			new SkillRequirement(Skill.FLETCHING, 54, false /* TODO: Confirm boostability */)
		);
	}

	@Override
	public List<Requirement> getGeneralRecommended()
	{
		return List.of(
			//
		);
	}

	@Override
	public List<ItemRequirement> getItemRequirements()
	{
		return List.of(
			olafsParchment,
			knife,
			chisel,
			arcticPineLogs,
			soulRunes,
			anyAxe,
			spyglass,
			coins,
			fireTalisman,
			combatGear,
			food,
			prayerPotions
		);
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		return List.of(
			spade,
			escapeTeleport
		);
	}

	@Override
	public List<String> getCombatRequirements()
	{
		return List.of(
			"Skeleton minions (lvl 65, lvl 76)",
			"Skeleton captains (lvl 113, lvl 128)",
			"Ræun (lvl 376)"
		);
	}

	@Override
	public QuestPointReward getQuestPointReward()
	{
		return new QuestPointReward(3);
	}

	@Override
	public List<ExperienceReward> getExperienceRewards()
	{
		return List.of(
			new ExperienceReward(Skill.SAILING, 35000),
			new ExperienceReward(Skill.AGILITY, 35000),
			new ExperienceReward(Skill.RUNECRAFT, 15000),
			new ExperienceReward(Skill.FLETCHING, 10000)
		);

		// when using the combat lamps you get from brundt afterwards
		// [2026-12-09T21:37:18Z 656] varbit GRAVEYARD_REWARD_LAMPS (16959) 0 -> 1
		// [2026-12-09T21:37:31Z 677] varbit GRAVEYARD_REWARD_LAMPS (16959) 1 -> 2
	}

	@Override
	public List<ItemReward> getItemRewards()
	{
		return List.of(
			new ItemReward("Salt-crusted lamps granting 75,000 XP in Attack, Strength, Defence, Hitpoints, or Prayer", ItemID.GRAVEYARD_REWARD_LAMP, 2)
		);
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return List.of(
			new UnlockReward("Access to the Graveyard island, and the agility course on it")
		);
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		var sections = new ArrayList<PanelDetails>();

		sections.add(new PanelDetails("Starting off", List.of(
			talkToOlafToStartQuest,
			cGetParchment,
			talkToVolf
		), List.of(
			olafsParchment
		), List.of(
			spade
		)));

		sections.add(new PanelDetails("The first visit", List.of(
			talkToVolfToSailWithHim,
			sailToWeissmere,
			getBronzeAxe,
			chopProw,
			talkToVolfOnWeissmere1,
			getCaptainsLogFromChest,
			talkToVolfOnWeissmere2,
			climbTheMast,
			killSkeletonFremenniks
		), List.of(
			coins,
			anyAxe,
			spyglass,
			combatGear,
			food,
			prayerPotions
		)));

		sections.add(new PanelDetails("Makin' stakes", List.of(
			talkToBrundtAfterFirstWeissmereVisit,
			readTheCaptainsLog,
			talkToBrundtAfterReadingTheCaptainsLog,
			talkToFossegrimen,
			talkToFossegrimenEnchantLog,

			makeStakes,
			makeSoulEssence,

			infuseStakesEnterFireAltar,
			infuseStakes2,

			enchantStakes,

			talkToBrundtWithEnchantedStakes
		), List.of(
			arcticPineLogs,
			soulRunes,
			chisel,
			knife,
			food
		)));

		sections.add(new PanelDetails("Staking!", List.of(
			talkToWarriorInRellekkaToSailToWeissmere,
			getBronzeAxe2,
			stake1Hop1,
			stake2Hop1,
			stake3Hop1,
			unlockShortcut01,
			cEnterCaveWithShortcut,
			stake4Hop1,
			stake5Hop1,
			stake6Hop1,
			cPlantLastStake,
			cFightRaeun
		), List.of(
			arcticPineStakeEnchanted,
			anyAxe,
			combatGear,
			food,
			prayerPotions
		), List.of(
			escapeTeleport
		)));

		sections.add(new PanelDetails("Finishing the quest..?", List.of(
			returnToBrundt,
			talkToOlafTheBard,
			returnToBrundtAgain,
			cVision,
			talkToBrundtAfterVision
		), List.of(
		)));

		return sections;
	}
}
