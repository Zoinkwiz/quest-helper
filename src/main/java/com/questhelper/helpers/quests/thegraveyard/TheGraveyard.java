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

import com.questhelper.collections.ItemCollections;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.NpcCondition;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.npc.NpcRequirement;
import com.questhelper.requirements.player.InInstanceRequirement;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.quest.QuestRequirement;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.questhelper.steps.TileStep;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;
import static com.questhelper.requirements.util.LogicHelper.and;
import static com.questhelper.requirements.util.LogicHelper.not;
import static com.questhelper.requirements.util.LogicHelper.or;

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
	Zone sampleZone;

	// Miscellaneous requirements
	VarbitRequirement hasFinishedCertainTask;

	// Steps
	DetailedQuestStep TODO;
	NpcStep talkToNpc;
	ObjectStep climbUpLadder;

	@Override
	protected void setupZones()
	{
		sampleZone = new Zone(new WorldPoint(10, 10, 0), new WorldPoint(20, 20, 0));
	}

	@Override
	protected void setupRequirements()
	{
		sampleRequirement = new ItemRequirement("Bucket", ItemID.BUCKET_EMPTY);
		var passedParchmentPoint = new VarbitRequirement(VarbitID.GRAVEYARD, 8, Operation.GREATER_EQUAL);
		olafsParchment = new ItemRequirement("Parchment", ItemID.OLAF2_ULFRIC_NOTE).alsoCheckBank().hideConditioned(passedParchmentPoint);

		energyRestorePotion = new ItemRequirement("Stamina potion", ItemCollections.STAMINA_POTIONS);

		itemAcquiredDuringQuest = new ItemRequirement("Book of Lore", ItemID.BOOK_OF_ASTROLOGY);

		hasFinishedCertainTask = new VarbitRequirement(VarbitID.PORT_TASK_SLOT_2_ID, 2);
	}

	void setupSteps()
	{
		TODO = new DetailedQuestStep(this, "BASE TODO");
		talkToNpc = new NpcStep(this, NpcID.OLAF, new WorldPoint(2724, 3729, 0), "Talk to Olaf Hradson near the entrance to Keldagrim to start the quest.", olafsParchment);
		talkToNpc.addDialogStep("Yes.");
		climbUpLadder = new ObjectStep(this, ObjectID.LADDER, "Climb up the ladder");
	}

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupSteps();

		var steps = new HashMap<Integer, QuestStep>();

		for (var i = 0; i < 500; ++i) {
			var s = new DetailedQuestStep(this, "todo " + i);
			steps.put(i, s);
		}

		var spade = new ItemRequirement("Spade", ItemID.SPADE);

		var firstArea = new Zone(new WorldPoint(2689, 10116, 0), new WorldPoint(2707, 10141, 0));
		var firstArea2 = new Zone(new WorldPoint(2707, 10118, 0), new WorldPoint(2739, 10148, 0));
		var secondArea = new Zone(new WorldPoint(2691, 10143, 0), new WorldPoint(2706, 10170, 0));
		var secondArea2 = new Zone(new WorldPoint(2707, 10149, 0), new WorldPoint(2735, 10170, 0));
		var thirdArea = new Zone(new WorldPoint(2726, 10154, 0), new WorldPoint(2749, 10170, 0));

		var inFirstArea = new ZoneRequirement(firstArea, firstArea2);
		var inSecondArea = new ZoneRequirement(secondArea, secondArea2);
		var inThirdArea = new ZoneRequirement(thirdArea);

		var searchPainting = new ObjectStep(this, ObjectID.OLAF2_SKULL_PUZZLE_WALL, new WorldPoint(2707, 10147, 0), "Search the picture wall in the north room.");
		var openGate = new ObjectStep(this, ObjectID.OLAF2_RUSTY_GATE_PUZZLE, new WorldPoint(2725, 10168, 0), "Open the gate on the walkway.");
		var searchChest = new ObjectStep(this, ObjectID.OLAF2_CHEST_CLOSED, new WorldPoint(2740, 10164, 0), "Search the chest in the wreck for the parchment.");
		searchChest.addAlternateObjects(ObjectID.OLAF2_CHEST_OPEN);

		var digNextToWindsweptTree = DigStep.withCustomSpadeRequirement(this, new WorldPoint(2748, 3732, 0), "Dig next to the windswept tree near the entrance to Keldagrim and enter the Brine Rate Cavern.", spade);
		digNextToWindsweptTree.setWhenToHighlight(DigStep.WhenToHighlight.OnTile);

		var cGetParchment = new ConditionalStep(this, digNextToWindsweptTree, "Get the parchment!");
		cGetParchment.addStep(inThirdArea, searchChest);
		cGetParchment.addStep(inSecondArea, openGate);
		cGetParchment.addStep(inFirstArea, searchPainting);

		var cStartingOff = new ConditionalStep(this, cGetParchment);
		cStartingOff.addStep(olafsParchment, talkToNpc);
		steps.put(0, talkToNpc);

		steps.put(2, talkToNpc);

		steps.put(3, cStartingOff);

		steps.put(4, talkToNpc);

		// if talking to olaf without parchment, this varbit gets set
		// [2026-11-28T14:03:53Z 1010] varbit GRAVEYARD_RETRIEVE_PARCHMENT (16960) 0 -> 1

		// The parchment is necessary here
		var coins = new ItemRequirement("Coins", ItemID.COINS, 5000);
		var talkToVolf = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2654, 3694, 0), "Talk to Volf Olafson in Relekka.", olafsParchment, coins);
		talkToVolf.addDialogStep("I don't think I have one that can, no."); // if paying to use Volf's boat
		talkToVolf.addDialogStep("Yes."); // if paying to use Volf's boat

		var cTalkToVolf = new ConditionalStep(this, cGetParchment);
		cTalkToVolf.addStep(olafsParchment, talkToVolf);

		steps.put(6, cTalkToVolf);

		steps.put(8, talkToVolf);
		steps.put(10, talkToVolf);
		steps.put(12, talkToVolf);
		// "I have one that should be able to." - bring your own boat
		// "I don't think I have one that can, no." - use Volf's boat
		// I, pajlada, will try to use Volf's boat for this first run through of the quest.


		var onBoat = new VarbitRequirement(VarbitID.SAILING_BOARDED_BOAT, 1);

		// If you agreed to use Volf's boat:
		// [2026-11-28T14:24:28Z 3068] varbit GRAVEYARD_VOLF_BOAT (16953) 0 -> 1
		// [2026-11-28T14:24:28Z 3068] varbit GRAVEYARD (16952) 12 -> 14
		// NEW SECTION: Sailing the seas?
		var talkToVolfAgain = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2654, 3694, 0), "Talk to Volf Olafson in Relekka, ready to sail to Weissmere.");
		talkToVolfAgain.addDialogStep("Yes"); // when boarding the boat
		talkToVolfAgain.addDialogStep("Yes."); // when returning to the graveyard through the dialog
		steps.put(14, talkToVolfAgain);

		var anyAxe = new ItemRequirement("Any axe", ItemCollections.AXES);

		// after agreeing to hop on Volf's boat:
		// [2026-11-28T14:25:49Z 3203] varbit GRAVEYARD (16952) 14 -> 16
		// [2026-11-28T14:25:49Z 3203] varbit SAILING_BOAT_SPAWNED (19121) 3 -> 0
		var sailToWeissmere = new ObjectStep(this, ObjectID.SAILING_MOORING_DISEMBARK, new WorldPoint(2754, 3968, 0), "Sail to Weissmere. Avoid the Kraken!");
		var cSailToWeissmereWithVolf = new ConditionalStep(this, talkToVolfAgain);
		cSailToWeissmereWithVolf.addStep(onBoat, sailToWeissmere);
		steps.put(16, cSailToWeissmereWithVolf);

		var inWeissmereTopLevel = new ZoneRequirement(new Zone(11070));
		var inWeissmereCave = new ZoneRequirement(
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

		// 16 -> 17: just boarded weissmere for the first time with Volf's boat
		// [2026-11-28T14:35:41Z 4191] varbit SAILING_BOARDED_BOAT_LAST_MOORING_POINT (19147) 35 -> 61
		// [2026-11-28T14:35:42Z 4192] varbit GRAVEYARD (16952) 16 -> 17
		var getBronzeAxe = new ObjectStep(this, ObjectID.GY_STAGING_POI_1, new WorldPoint(2758, 3979, 0), "Get a bronze axe from the crate to the north.");
		getBronzeAxe.addDialogStep("Yes.");

		var chopProw = new ObjectStep(this, ObjectID.GY_STAGING_DOOR_BLOCKED, new WorldPoint(2762, 3970, 0), "Chop the prow to the east.", anyAxe);

		var needToUnblockProw = new VarbitRequirement(VarbitID.GRAVEYARD_STAGING_DOOR_UNBLOCKED, 0);

		var talkToVolfOnWeissmere1 = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2758, 3975, 0), "Talk to Volf in Weissmere.");

		var cWeissmere1 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		cWeissmere1.addStep(and(inWeissmereTopLevel, needToUnblockProw, not(anyAxe)), getBronzeAxe);
		cWeissmere1.addStep(and(inWeissmereTopLevel, needToUnblockProw), chopProw);
		cWeissmere1.addStep(and(inWeissmereTopLevel), talkToVolfOnWeissmere1);
		steps.put(17, cWeissmere1);

		// 17 -> 18 after talking to ovlf after landing in weissmere, you can talk to him in relekka and they'll talk as if htey're in weissmere still xD

		var captainsLogShut = new ItemRequirement("Captain's log", ItemID.GRAVEYARD_LOGBOOK_STORMBROW_SHUT);
		var climbOverProw = new ObjectStep(this, ObjectID.GY_STAGING_DOOR, new WorldPoint(2762, 3970, 0), "Pass through the prow.");
		var getCaptainsLogFromChest = new ObjectStep(this, ObjectID.GY_STAGING_LOGBOOK_CHEST_CLOSED, new WorldPoint(2766, 3970, 0), "Open the chest to the east.");
		var climbOverProw2 = new ObjectStep(this, ObjectID.GY_STAGING_DOOR, new WorldPoint(2762, 3970, 0), "Pass through the prow.");
		var talkToVolfOnWeissmere2 = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2758, 3975, 0), "Give Volf the captain's log.", captainsLogShut);
		talkToVolfOnWeissmere2.addDialogStep("Talk about the Graveyard.");

		var weissmereStaging1 = ZoneRequirement.square(2752, 3994, 0, 2762, 3969, 0);

		var cWeissmere2 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		cWeissmere2.addStep(and(inWeissmereTopLevel, captainsLogShut, weissmereStaging1), talkToVolfOnWeissmere2);
		cWeissmere2.addStep(and(inWeissmereTopLevel, captainsLogShut), climbOverProw2);

		cWeissmere2.addStep(and(inWeissmereTopLevel, needToUnblockProw, not(anyAxe)), getBronzeAxe);
		cWeissmere2.addStep(and(inWeissmereTopLevel, needToUnblockProw), chopProw);

		cWeissmere2.addStep(and(inWeissmereTopLevel, weissmereStaging1), climbOverProw);
		cWeissmere2.addStep(and(inWeissmereTopLevel), getCaptainsLogFromChest);

		steps.put(18, cWeissmere2);

		// 18 -> 19: handed book to volf

		var spyglass = new ItemRequirement("Spyglass", ItemID.SAILING_CHARTING_SPYGLASS);

		var talkToVolfOnWeissmere3 = new NpcStep(this, NpcID.OLAF_VOLF, new WorldPoint(2758, 3975, 0), "Talk to Volf on Weissmere about what to do next.");
		talkToVolfOnWeissmere3.addDialogStep("Talk about the Graveyard.");

		var climbTheMast = new ObjectStep(this, ObjectID.GY_STAGING_MAST_OP, new WorldPoint(2762, 3975, 0), "Climb the mast", spyglass);

		var cWeissmere3 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		cWeissmere3.addStep(and(inWeissmereTopLevel, not(spyglass)), talkToVolfOnWeissmere3);
		cWeissmere3.addStep(and(inWeissmereTopLevel, spyglass), climbTheMast);

		steps.put(19, cWeissmere3);

		// 19 -> 20: after climbing the mast - skeletons are down there with volf!!!!


		var killSkeletonFremenniks = new NpcStep(this, new int[]{
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_1,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_2,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_3,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_4,
			NpcID.GRAVEYARD_FREMENNIK_CAPTAINS_MINIONS_VOLF,
		}, new WorldPoint(2759, 3974, 0), "Kill the skeleton minions. Focus the rangers first. Protect from melee helps a lot.", true);

		var cWeissmere4 = new ConditionalStep(this, cSailToWeissmereWithVolf);
		var inInstance = new InInstanceRequirement();
		cWeissmere4.addStep(and(inWeissmereTopLevel, inInstance), killSkeletonFremenniks);
		cWeissmere4.addStep(and(inWeissmereTopLevel, not(spyglass)), talkToVolfOnWeissmere3);
		cWeissmere4.addStep(and(inWeissmereTopLevel, spyglass), climbTheMast);


		steps.put(20, cWeissmere4);

		// 20 -> 22 after finishing dialog with the skeletons, before the actual combat
		steps.put(22, cWeissmere4);
		steps.put(23, cWeissmere4);

		// 22 -> 23 after killing enough skeletons
		// TODO: can you break this cutscene?
		// 23 -> 26 after being teleported back

		var speakToBrundt = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the longhall on Relekka.");
		speakToBrundt.addDialogStep("Ask about Weissmere.");
		steps.put(26, speakToBrundt);

		// 26 -> 28 after talking to Brundt and getting the logbook back
		var captainsLog = new ItemRequirement("Captain's log", ItemID.GRAVEYARD_LOGBOOK_STORMBROW);
		captainsLog.setTooltip("You can get another one from Brundt in Rellekka.");
		var captainsLogEnchanted = new ItemRequirement("Captain's log", ItemID.GRAVEYARD_LOGBOOK_STORMBROW_ENCHANTED).alsoCheckBank();
		captainsLogEnchanted.setTooltip("You can get an unenchanted version from Brundt in Rellekka, then get it enchanted by Fossegrimen");
		var readLogbook = new DetailedQuestStep(this, "Read the captain's log.", captainsLog.highlighted());
		readLogbook.addDialogStep("Ask about Weissmere.");
		steps.put(28, readLogbook);

		// 28 -> 30 after reading the captain's log
		var speakToBrundtAgain = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the longhall on Relekka after reading the captain's log.", captainsLog);
		speakToBrundtAgain.addDialogStep("Ask about Weissmere.");
		steps.put(30, speakToBrundtAgain);

		// 30 -> 32: talked to brundt, he told us to talk to Fossegrimen.
		var talkToFossegrimen = new ObjectStep(this, ObjectID.VIKING_LAKE_SHRINE_ALTAR, new WorldPoint(2626, 3598, 0), "Talk to Fossegrimen about the binding stakes.", captainsLog);
		talkToFossegrimen.addDialogStep("So how do I stop Ræun?");
		talkToFossegrimen.addDialogStep("Can you enchant the logbook?");
		// talkToFossegrimen.addDialogStep("Ask about Weissmere.");
		steps.put(32, talkToFossegrimen);

		// 32 -> 34 after talking to fossegrimen and being told to subdue the spirit again
		steps.put(34, talkToFossegrimen);
		// 34 -> 36 after asking fossegrimen how to stop raeun and being informed about how to make the stakes

		var speakToBrundtAgainToGetANewCaptainsLog = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the longhall on Relekka to get the captains log back.");
		speakToBrundtAgainToGetANewCaptainsLog.addDialogStep("Ask about Weissmere.");
		var talkToFossegrimenEnchantLog = new ObjectStep(this, ObjectID.VIKING_LAKE_SHRINE_ALTAR, new WorldPoint(2626, 3598, 0), "Ask Fossegrimen south of Rellekka to enchant your captain's log.", captainsLog);
		talkToFossegrimenEnchantLog.addDialogStep("Can you enchant the logbook?");
		var arcticPineLogs = new ItemRequirement("Arctic pine logs", ItemID.ARCTIC_PINE_LOG, 7);
		var arcticPineStake = new ItemRequirement("Arctic pine stake", ItemID.GRAVEYARD_BASIC_STAKE, 7);
		var arcticPineStakeInfused = new ItemRequirement("Infused arctic pine stake", ItemID.GRAVEYARD_INFUSED_STAKE, 7);
		var arcticPineStakeEnchanted = new ItemRequirement("Enchanted arctic pine stake", ItemID.GRAVEYARD_ENCHANTED_STAKE, 7).alsoCheckBank();
		var soulRunes = new ItemRequirement("Soul rune", ItemID.SOULRUNE, 21);
		var soulEssence = new ItemRequirement("Soul essence", ItemID.GRAVEYARD_SOUL_ESSENCE, 21);

		var chisel = new ItemRequirement("Chisel or hammer", ItemID.CHISEL);
		chisel.addAlternates(ItemID.HAMMER);

		var knife = new ItemRequirement("Knife", ItemID.KNIFE);

		var makeSoulEssence = new DetailedQuestStep(this, "Make soul essence by using your chisel or hammer on the soul runes. DON'T MAKE TOO MANY.", soulRunes.highlighted(), chisel.highlighted());

		var makeStakes = new DetailedQuestStep(this, "Make arctic pine stakes.", captainsLogEnchanted, arcticPineLogs.highlighted(), knife.highlighted());

		var xd = "Infuse the stakes with the soul essence at any astral except the Blood Altar, Soul Altar, or the Ourania Altar. I will guide you to the fire altar, but another altar is also fine.";

		var fireTalisman = new ItemRequirement("Fire talisman", ItemCollections.FIRE_ALTAR);
		var infuseStakes1 = new ObjectStep(this, ObjectID.FIRETEMPLE_RUINED_NEW, new WorldPoint(3312, 3254, 0), "Infuse the stakes with the soul essence at any astral except the Blood Altar, Soul Altar, or the Ourania Altar. I will guide you to the fire altar, but another altar is also fine.", captainsLogEnchanted, arcticPineStake.highlighted(), soulEssence, fireTalisman);
		var infuseStakes2 = new TileStep(this, new WorldPoint(2584, 4840, 0), xd, captainsLogEnchanted,    arcticPineStake.highlighted(), soulEssence, fireTalisman);
		var infuseStakes2_01 = new TileStep(this, new WorldPoint(2584, 4840, 0), xd, captainsLogEnchanted, arcticPineStake.quantity(6).highlighted(), soulEssence.quantity(18), fireTalisman);
		var infuseStakes2_02 = new TileStep(this, new WorldPoint(2584, 4840, 0), xd, captainsLogEnchanted, arcticPineStake.quantity(5).highlighted(), soulEssence.quantity(15), fireTalisman);
		var infuseStakes2_03 = new TileStep(this, new WorldPoint(2584, 4840, 0), xd, captainsLogEnchanted, arcticPineStake.quantity(4).highlighted(), soulEssence.quantity(12), fireTalisman);
		var infuseStakes2_04 = new TileStep(this, new WorldPoint(2584, 4840, 0), xd, captainsLogEnchanted, arcticPineStake.quantity(3).highlighted(), soulEssence.quantity(9) , fireTalisman);
		var infuseStakes2_05 = new TileStep(this, new WorldPoint(2584, 4840, 0), xd, captainsLogEnchanted, arcticPineStake.quantity(2).highlighted(), soulEssence.quantity(6) , fireTalisman);
		var infuseStakes2_06 = new TileStep(this, new WorldPoint(2584, 4840, 0), xd, captainsLogEnchanted, arcticPineStake.quantity(1).highlighted(), soulEssence.quantity(3) , fireTalisman);

		var enchantStakes = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.highlighted());
		enchantStakes.addDialogStep("Yes.");

		var enchantStakes_01 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(6).highlighted());
		enchantStakes_01.addDialogStep("Yes.");
		var enchantStakes_02 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(5).highlighted());
		enchantStakes_02.addDialogStep("Yes.");
		var enchantStakes_03 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(4).highlighted());
		enchantStakes_03.addDialogStep("Yes.");
		var enchantStakes_04 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(3).highlighted());
		enchantStakes_04.addDialogStep("Yes.");
		var enchantStakes_05 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(2).highlighted());
		enchantStakes_05.addDialogStep("Yes.");
		var enchantStakes_06 = new DetailedQuestStep(this, "Enchant the stakes by clicking the infused arctic pine stakes. You will take some damage or be poisoned or other dangerous things. Keep food on you. :-).", captainsLogEnchanted, arcticPineStakeInfused.quantity(1).highlighted());
		enchantStakes_06.addDialogStep("Yes.");

		var inCutscene = new VarbitRequirement(VarbitID.CUTSCENE_STATUS, 1);

		var inFireAltarRegion = new ZoneRequirement(new Zone(10315));

		var talkToFossegrimenInCutscene = new DetailedQuestStep(this, "Talk to Fossegrimen in the cutscene.");

		var cMakeStakes = new ConditionalStep(this, speakToBrundtAgainToGetANewCaptainsLog);
		// NOTE: If a user makes one, infuses it, it can be a bit spaghetti. Assume user makes all stakes first. If a user deposits some stakes, it will be messed up. It should recover once the user has everything they need though

		cMakeStakes.addStep(inCutscene, talkToFossegrimenInCutscene);

		var talkToBrundtWithEnchantedStakes = new NpcStep(this, NpcID.VIKING_BRUNDT, new WorldPoint(2659, 3670, 0), "Talk to Brundt the Chieftain in the longhall on Relekka with the enchanted stakes.", arcticPineStakeEnchanted);
		talkToBrundtWithEnchantedStakes.addDialogStep("Ask about Weissmere.");
		talkToBrundtWithEnchantedStakes.addDialogStep("What do you mean?");

		var anyStakesEnchanted = new VarbitRequirement(VarbitID.GRAVEYARD_STAKES_ENCHANTED, 1, Operation.GREATER_EQUAL);

		cMakeStakes.addStep(arcticPineStakeEnchanted, talkToBrundtWithEnchantedStakes);

		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStakeInfused), enchantStakes);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(6)), enchantStakes_01);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(5)), enchantStakes_02);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(4)), enchantStakes_03);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(3)), enchantStakes_04);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(2)), enchantStakes_05);
		cMakeStakes.addStep(and(anyStakesEnchanted, captainsLogEnchanted, arcticPineStakeInfused.quantity(1)), enchantStakes_06);


		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake, soulEssence, inFireAltarRegion), infuseStakes2);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(6), soulEssence.quantity(18), inFireAltarRegion), infuseStakes2_01);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(5), soulEssence.quantity(15), inFireAltarRegion), infuseStakes2_02);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(4), soulEssence.quantity(12), inFireAltarRegion), infuseStakes2_03);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(3), soulEssence.quantity(9) , inFireAltarRegion),  infuseStakes2_04);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(2), soulEssence.quantity(6) , inFireAltarRegion),  infuseStakes2_05);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake.quantity(1), soulEssence.quantity(3) , inFireAltarRegion),  infuseStakes2_06);
		cMakeStakes.addStep(and(captainsLogEnchanted, arcticPineStake, soulEssence), infuseStakes1);



		cMakeStakes.addStep(and(captainsLogEnchanted, not(arcticPineStake)), makeStakes);
		cMakeStakes.addStep(and(captainsLogEnchanted, not(soulEssence)), makeSoulEssence);
		cMakeStakes.addStep(captainsLog, talkToFossegrimenEnchantLog);
		steps.put(36, cMakeStakes);
		steps.put(38, cMakeStakes);
		steps.put(40, cMakeStakes);
		steps.put(42, cMakeStakes);

		// 42 -> 43: shown Brundt the enchanted stakes. time to sail across the seas and die
		// TODO: New section, require combat equipment & food, and a teleport to scape

		// TODO: combat gear and food requirement
		var talkToWarriorInRellekkaToSailToWeissmere = new NpcStep(this, NpcID.GRAVEYARD_WARBAND_BOARDING_NPC, new WorldPoint(2632, 3704, 0), "Talk to the Fremennik warrior on the longest dock in Relekka to sail to Weissmere.");
		talkToWarriorInRellekkaToSailToWeissmere.addDialogStep("Yes.");

		steps.put(43, talkToWarriorInRellekkaToSailToWeissmere);

		// 43 -> 47: arrived in weissmere
		var needShortcut = new VarbitRequirement(VarbitID.GRAVEYARD_SHORTCUT_UNLOCKED, 0);

		var cPlantStakes = new ConditionalStep(this, talkToWarriorInRellekkaToSailToWeissmere);

		cPlantStakes.addStep(and(inWeissmereTopLevel, needShortcut, not(anyAxe)), getBronzeAxe);

		var plantedLastStake = new VarbitRequirement(VarbitID.GRAVEYARD, 58, Operation.GREATER_EQUAL);
		var oneArcticPineStakeEnchanted = arcticPineStakeEnchanted.quantity(1);
		oneArcticPineStakeEnchanted.setConditionToHide(plantedLastStake);
		var inWeissmereTopLevelStake1Bridge1 = ZoneRequirement.square(2760, 3994, 0, 2749, 4013, 0);
		var inWeissmereTopLevelStake1Bridge2 = ZoneRequirement.square(2759, 4006, 0, 2769, 4017, 0);
		var inWeissmereTopLevelStake1Bridge3 = ZoneRequirement.square(2757, 4029, 0, 2770, 4017, 0);

		var anySkeleton = new int[]{
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_1_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_2_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_3_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_4_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_5_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_6_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_MINIONS_1_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_MINIONS_2_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_MINIONS_3_COMBAT,
		};

		var anySkeletonCaptain = new int[]{
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_1_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_2_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_3_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_4_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_5_COMBAT,
			NpcID.GRAVEYARD_ECHO_GUARD_CAPTAIN_6_COMBAT,
		};

		var anySkeletonsNearby = or(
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

		var needToStake1 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_1, 0);
		var needToStake2 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_2, 0);
		var needToStake3 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_3, 0);
		var needToStake4 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_4, 0);
		var needToStake5 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_5, 0);
		var needToStake6 = new VarbitRequirement(VarbitID.GRAVEYARD_ECHO_STAKED_6, 0);

		// Plant stake 1:
		var stake1Bridge1 = new ObjectStep(this, ObjectID.GY_BRIDGE01_FIXED01, new WorldPoint(2756, 3993, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);
		var stake1Bridge2 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_13, new WorldPoint(2760, 4005, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);
		var stake1Bridge3 = new ObjectStep(this, ObjectID.GY_WRECK_OBSTACLE01_VISIBLE, new WorldPoint(2766, 4017, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);
		var stake1Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2763, 4025, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the first Binding Stake.", true, oneArcticPineStakeEnchanted);
		// [2026-12-08T20:59:52Z 3362] varbit GRAVEYARD_ECHO_CAPTAIN_DEAD_1 (16962) 0 -> 1
		// Maybe you can just focus the captain?
		var stake1Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2763, 4025, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the first Binding Stake.", oneArcticPineStakeEnchanted);


		cPlantStakes.addStep(and(needToStake1, inWeissmereTopLevelStake1Bridge3, anySkeletonsNearby), stake1Kill);
		cPlantStakes.addStep(and(needToStake1, inWeissmereTopLevelStake1Bridge3), stake1Plant);

		// Plant stake 2:
		var inWeissmereTopLevelStake2Bridge1 = new ZoneRequirement(new WorldPoint(2770, 4021, 0));
		var inWeissmereTopLevelStake2Bridge2 = ZoneRequirement.square(2772, 4026, 0, 2779, 4017, 0);
		var inWeissmereTopLevelStake2Bridge3 = new ZoneRequirement(new WorldPoint(2777, 4025, 0));
		var inWeissmereTopLevelStake2Bridge4 = ZoneRequirement.square(2784, 4016, 0, 2780, 4031, 0);
		var inWeissmereTopLevelStake2Bridge5 = new ZoneRequirement(new WorldPoint(2787, 4022, 0));
		var inWeissmereTopLevelStake2Bridge6 = ZoneRequirement.square(2797, 4014, 0, 2788, 4024, 0);
		var inWeissmereTopLevelStake2Bridge7 = ZoneRequirement.square(2796, 4020, 0, 2816, 4001, 0);
		var inWeissmereTopLevelStake2Bridge8 = ZoneRequirement.square(2818, 4020, 0, 2802, 4031, 0);
		var stake2Bridge1 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_1, new WorldPoint(2769, 4020, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		var stake2Bridge2 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_2, new WorldPoint(2771, 4021, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		var stake2Bridge3 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_3, new WorldPoint(2776, 4023, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		var stake2Bridge4 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_4, new WorldPoint(2778, 4025, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		var stake2Bridge5 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_5, new WorldPoint(2785, 4022, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		var stake2Bridge6 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_6, new WorldPoint(2788, 4021, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		var stake2Bridge7 = new ObjectStep(this, ObjectID.GRAVEYARD_MAST_BALANCING_CLICK_1, new WorldPoint(2793, 4016, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);
		var stake2Bridge8 = new ObjectStep(this, ObjectID.GY_WRECK_OBSTACLE02, new WorldPoint(2808, 4019, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", oneArcticPineStakeEnchanted);

		var stake2Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2809, 4025, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the second Binding Stake.", true, oneArcticPineStakeEnchanted);
		// [2026-12-08T21:29:39Z 6339] varbit GRAVEYARD_ECHO_CAPTAIN_DEAD_2 (16963) 0 -> 1
		var stake2Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2809, 4025, 0), "Place the second Binding Stake.", oneArcticPineStakeEnchanted);
		// [2026-12-08T21:30:52Z 6461] varbit GRAVEYARD_ECHO_STAKED_2 (16969) 0 -> 1

		cPlantStakes.addStep(and(or(needToStake2), inWeissmereTopLevelStake2Bridge8, anySkeletonsNearby), stake2Kill);
		cPlantStakes.addStep(and(or(needToStake2), inWeissmereTopLevelStake2Bridge8), stake2Plant);
		cPlantStakes.addStep(and(or(needToStake2), inWeissmereTopLevelStake2Bridge7), stake2Bridge8);

		var inWeissmereTopLevelStake3Bridge1 = new ZoneRequirement(new WorldPoint(2807, 4001, 0));
		var inWeissmereTopLevelStake3Bridge2 = ZoneRequirement.square(2808, 4002, 0, 2818, 3978, 0);
		var inWeissmereTopLevelStake3Bridge3 = or(ZoneRequirement.square(2798, 3983, 0, 2792, 3967, 0), ZoneRequirement.square(2791, 3965, 0, 2817, 3977, 0));

		var stake3Bridge1 = new ObjectStep(this, ObjectID.GY_WRECK_OBSTACLE02, new WorldPoint(2808, 4019, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);
		var stake3Bridge2 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_8, new WorldPoint(2806, 4002, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);
		var stake3Bridge3 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_9, new WorldPoint(2808, 4000, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);
		var stake3Bridge4 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_1, new WorldPoint(2813, 3977, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the third Binding Stake.", oneArcticPineStakeEnchanted);

		var stake3Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2811, 3973, 0), "Kill the Skeleton captains guarding the Echo of Raeun, then place the third Binding Stake.", true, oneArcticPineStakeEnchanted);
		// [2026-12-08T21:38:45Z 7249] varbit GRAVEYARD_ECHO_CAPTAIN_DEAD_3 (16964) 0 -> 1
		var stake3Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2811, 3973, 0), "Place the third Binding Stake.", oneArcticPineStakeEnchanted);
		// [2026-12-08T21:38:55Z 7265] varbit GRAVEYARD_ECHO_STAKED_3 (16970) 0 -> 1

		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge3, anySkeletonsNearby), stake3Kill);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge3), stake3Plant);

		var shortcutZone1 = ZoneRequirement.square(2807, 3986, 0, 2772, 4007, 0);
		var shortcutZone2 = new ZoneRequirement(new WorldPoint(2774, 3998, 0));
		var shortcutZone3 = ZoneRequirement.square(2772, 4002, 0, 2768, 3988, 0);

		var unlockShortcut01 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_10, new WorldPoint(2795, 3983, 0), "Unlock the shortcut.", anyAxe);
		var unlockShortcut02 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_11, new WorldPoint(2775, 3999, 0), "Unlock the shortcut.", anyAxe);
		var unlockShortcut03 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_12, new WorldPoint(2773, 3997, 0), "Unlock the shortcut.", anyAxe);
		var unlockShortcut04 = new ObjectStep(this, ObjectID.GY_BRIDGE01_BROKEN03, new WorldPoint(2770, 3991, 0), "Unlock the shortcut.", anyAxe);
		// [2026-12-08T21:45:16Z 7900] varbit GRAVEYARD_SHORTCUT_UNLOCKED (16978) 0 -> 1

		cPlantStakes.addStep(and(or(needShortcut), shortcutZone3), unlockShortcut04);
		cPlantStakes.addStep(and(or(needShortcut), shortcutZone2), unlockShortcut03);
		cPlantStakes.addStep(and(or(needShortcut), shortcutZone1), unlockShortcut02);
		cPlantStakes.addStep(and(or(needShortcut), inWeissmereTopLevelStake3Bridge3), unlockShortcut01);

		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge2), stake3Bridge4);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake3Bridge1), stake3Bridge3);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake2Bridge8), stake3Bridge1);
		cPlantStakes.addStep(and(or(needToStake3), inWeissmereTopLevelStake2Bridge7), stake3Bridge2);


		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge6), stake2Bridge7);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge5), stake2Bridge6);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge4), stake2Bridge5);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge3), stake2Bridge4);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge2), stake2Bridge3);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake2Bridge1), stake2Bridge2);
		cPlantStakes.addStep(and(or(needToStake2, needToStake3), inWeissmereTopLevelStake1Bridge3), stake2Bridge1);

		cPlantStakes.addStep(and(or(needToStake1, needToStake2, needToStake3), inWeissmereTopLevelStake1Bridge2), stake1Bridge3);
		cPlantStakes.addStep(and(or(needToStake1, needToStake2, needToStake3), inWeissmereTopLevelStake1Bridge1), stake1Bridge2);
		cPlantStakes.addStep(and(or(needToStake1, needToStake2, needToStake3), inWeissmereTopLevel), stake1Bridge1);


		cPlantStakes.addStep(and(needToStake2, inWeissmereTopLevel), stake1Bridge1);

		// only guiding from places where they should be for now
		var cEnterCaveWithShortcut = new ConditionalStep(this, TODO, "Enter the cave entrance in the middle of Weissmere.");
		var enterCaveZone1 = ZoneRequirement.square(2763, 3987, 0, 2775, 3967, 0);
		var enterCave01 = new ObjectStep(this, ObjectID.GY_STAGING_DOOR, new WorldPoint(2762, 3970, 0), "");
		var enterCave02 = new ObjectStep(this, ObjectID.GY_BRIDGE01_FIXED02, new WorldPoint(2770, 3988, 0), "");
		var enterCave03 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_12, new WorldPoint(2773, 3997, 0), "");
		var enterCave04 = new ObjectStep(this, ObjectID.GRAVEYARD_OVERWORLD_QUEST_OBSTACLE_JUMP_11, new WorldPoint(2775, 3999, 0), "");
		var enterCave05 = new ObjectStep(this, ObjectID.GRAVEYARD_CAVE_ENTRY, new WorldPoint(2801, 3995, 0), "");
		cEnterCaveWithShortcut.addStep(shortcutZone2, enterCave04);
		cEnterCaveWithShortcut.addStep(shortcutZone1, enterCave05);
		cEnterCaveWithShortcut.addStep(shortcutZone3, enterCave03);
		cEnterCaveWithShortcut.addStep(enterCaveZone1, enterCave02);
		cEnterCaveWithShortcut.addStep(inWeissmereTopLevel, enterCave01);

		cPlantStakes.addStep(and(or(needToStake4, needToStake5, needToStake6), inWeissmereTopLevel), cEnterCaveWithShortcut);

		var atStake4 = ZoneRequirement.square(2772, 10508, 0, 2759, 10498, 0);
		var stake4Travel = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_1, new WorldPoint(2762, 10509, 0), "Run along the agility lap until you get to the fourth Echo of Aeun, kill the Skeleton captain, then plant the fourth stake.", oneArcticPineStakeEnchanted);
		var stake4Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2767, 10502, 0), "Kill the Skeleton captain, then plant the fourth stake.", true, oneArcticPineStakeEnchanted);
		var stake4Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2767, 10502, 0), "Plant the fourth stake.", oneArcticPineStakeEnchanted);
		cPlantStakes.addStep(and(or(needToStake4), atStake4, anySkeletonsNearby), stake4Kill);
		cPlantStakes.addStep(and(or(needToStake4), atStake4), stake4Plant);
		cPlantStakes.addStep(and(or(needToStake4), inWeissmereCave), stake4Travel);

		var atStake5Pre01 = new ZoneRequirement(new WorldPoint(2760, 10548, 0));
		var atStake5Pre02 = ZoneRequirement.square(2758, 10550, 0, 2768, 10559, 0);
		var atStake5 = ZoneRequirement.square(2760, 10559, 0, 2774, 10568, 0);
		var stake5Travel00 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_1, new WorldPoint(2762, 10509, 0), "Return to the agility course and continue until you get to the fifth Echo of Aeun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		var stake5Travel01 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_1, new WorldPoint(2760, 10546, 0), "Run along the agility lap until you get to the fifth Echo of Aeun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		var stake5Travel02 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_2, new WorldPoint(2760, 10550, 0), "Run along the agility lap until you get to the fifth Echo of Aeun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		var stake5Travel03 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_3, new WorldPoint(2763, 10558, 0), "Run along the agility lap until you get to the fifth Echo of Aeun, kill the Skeleton captain, then plant the fifth stake.", oneArcticPineStakeEnchanted);
		var stake5Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2768, 10565, 0), "Kill the Skeleton captain, then plant the fifth stake.", true, oneArcticPineStakeEnchanted);
		var stake5Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2768, 10565, 0), "Plant the fifth stake.", oneArcticPineStakeEnchanted);

		cPlantStakes.addStep(and(or(needToStake5), atStake5Pre02), stake5Travel03);
		cPlantStakes.addStep(and(or(needToStake5), atStake5Pre01), stake5Travel02);
		cPlantStakes.addStep(and(or(needToStake5), atStake4), stake5Travel00);
		cPlantStakes.addStep(and(or(needToStake5), atStake5, anySkeletonsNearby), stake5Kill);
		cPlantStakes.addStep(and(or(needToStake5), atStake5), stake5Plant);
		cPlantStakes.addStep(and(or(needToStake5), inWeissmereCave), stake5Travel01);

		var atStake6Pre01 = new ZoneRequirement(new WorldPoint(2760, 10548, 0));
		var atStake6Pre02 = ZoneRequirement.square(2675, 10552, 0, 2678, 10557, 0);
		var atStake6 = ZoneRequirement.square(2673, 10557, 0, 2663, 10549, 0);
		var stake6Travel00 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_3, new WorldPoint(2763, 10558, 0), "Run along the agility lap until you get to the sixth Echo of Aeun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		var stake6Travel01 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_2, new WorldPoint(2760, 10550, 0), "Run along the agility lap until you get to the sixth Echo of Aeun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		var stake6Travel02 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_2_1, new WorldPoint(2760, 10546, 0), "Run along the agility lap until you get to the sixth Echo of Aeun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		var stake6Travel03 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_1, new WorldPoint(2679, 10554, 0), "Run along the agility lap until you get to the sixth Echo of Aeun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		var stake6Travel04 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_2, new WorldPoint(2674, 10553, 0), "Run along the agility lap until you get to the sixth Echo of Aeun, kill the Skeleton captain, then plant the sixth stake.", oneArcticPineStakeEnchanted);
		var stake6Kill = new NpcStep(this, anySkeletonCaptain, new WorldPoint(2668, 10552, 0), "Kill the Skeleton captain, then plant the sixth stake.", true, oneArcticPineStakeEnchanted);
		var stake6Plant = new ObjectStep(this, ObjectID.GY_ECHO_NO_STAKE, new WorldPoint(2668, 10552, 0), "Plant the sixth stake.", oneArcticPineStakeEnchanted);
		cPlantStakes.addStep(and(or(needToStake6), atStake6Pre02), stake6Travel04);
		cPlantStakes.addStep(and(or(needToStake6), atStake6Pre01), stake6Travel02);
		cPlantStakes.addStep(and(or(needToStake6), atStake5), stake6Travel00);
		cPlantStakes.addStep(and(or(needToStake6), atStake5Pre02), stake6Travel01);
		cPlantStakes.addStep(and(or(needToStake6), atStake6, anySkeletonsNearby), stake6Kill);
		cPlantStakes.addStep(and(or(needToStake6), atStake6), stake6Plant);
		cPlantStakes.addStep(and(or(needToStake6), inWeissmereCave), stake6Travel03);


		cPlantStakes.addStep(inWeissmereTopLevel, TODO);
		steps.put(47, cPlantStakes);

		// lol
		// [2026-12-08T22:11:25Z 10515] varbit GRAVEYARD (16952) 47 -> 56

		var killBossTravel01 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_2, new WorldPoint(2674, 10553, 0), "", oneArcticPineStakeEnchanted);
		var killBossTravel02 = new ObjectStep(this, ObjectID.GRAVEYARD_POR_QUEST_OBSTACLE_3_1, new WorldPoint(2679, 10554, 0), "", oneArcticPineStakeEnchanted);
		var killBossTravel03 = new ObjectStep(this, ObjectID.GRAVEYARD_BOSS_LEDGE_CLIMB_DOWN, new WorldPoint(2719, 10519, 0), "", oneArcticPineStakeEnchanted);
		killBossTravel03.addDialogStep("Yes.");
		var killBossTravel04 = new ObjectStep(this, ObjectID.GY_RAEUN_STAKE_NO_STAKE, new WorldPoint(2719, 10528, 0), "", oneArcticPineStakeEnchanted);
		killBossTravel04.addDialogStep("Yes.");
		var atStake7 = ZoneRequirement.square(2711, 10536, 0, 2729, 10520, 0);
		var cSpawnBoss = new ConditionalStep(this, talkToWarriorInRellekkaToSailToWeissmere, "Finish the agility course, then kill Raeun!");
		cSpawnBoss.addStep(atStake7, killBossTravel04);
		cSpawnBoss.addStep(atStake6, killBossTravel01);
		cSpawnBoss.addStep(atStake6Pre02, killBossTravel02);
		cSpawnBoss.addStep(inWeissmereCave, killBossTravel03);
		cSpawnBoss.addStep(inWeissmereTopLevel, cEnterCaveWithShortcut);
		steps.put(56, cSpawnBoss);

		var raeunNearby = new NpcRequirement(NpcID.RAEUN);
		var killBoss = new NpcStep(this, NpcID.RAEUN, new WorldPoint(2719, 10528, 0), "", oneArcticPineStakeEnchanted);
		killBoss.addDialogStep("Yes.");

		var killBossSpawn = new ObjectStep(this, ObjectID.GY_RAEUN_STAKE_NOT_DEFEATED, new WorldPoint(2719, 10528, 0), "");

		var cKillBoss = new ConditionalStep(this, talkToWarriorInRellekkaToSailToWeissmere, "Kill Raeun.");
		cKillBoss.addStep(and(atStake7, not(raeunNearby)), killBossSpawn);
		cKillBoss.addStep(atStake7, killBoss);
		cKillBoss.addStep(atStake6, killBossTravel01);
		cKillBoss.addStep(atStake6Pre02, killBossTravel02);
		cKillBoss.addStep(inWeissmereCave, killBossTravel03);
		cKillBoss.addStep(inWeissmereTopLevel, cEnterCaveWithShortcut);
		steps.put(58, cKillBoss);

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
			sampleRequirement
		);
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		return List.of(
			energyRestorePotion
		);
	}

	@Override
	public List<String> getCombatRequirements()
	{
		return List.of(
			"Big scary monster (lvl 200)"
		);
	}

	@Override
	public List<String> getNotes()
	{
		return List.of(
			"This is a note to appear in the sidebar"
		);
	}

	@Override
	public QuestPointReward getQuestPointReward()
	{
		return new QuestPointReward(1);
	}

	@Override
	public List<ExperienceReward> getExperienceRewards()
	{
		return List.of(
			new ExperienceReward(Skill.SAILING, 10000),
			new ExperienceReward(Skill.SLAYER, 8000)
		);
	}

	@Override
	public List<ItemReward> getItemRewards()
	{
		return List.of();
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return List.of(
			new UnlockReward("Access to something grand")
		);
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		var sections = new ArrayList<PanelDetails>();

		sections.add(new PanelDetails("Starting off", List.of(
			talkToNpc,
			climbUpLadder
		), List.of(
			olafsParchment
			// spade
		)));

		return sections;
	}
}
