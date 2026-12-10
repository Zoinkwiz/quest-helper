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
package com.questhelper.helpers.quests.ragandbonemaniii;

import com.questhelper.collections.ItemCollections;
import com.questhelper.helpers.quests.deserttreasureii.ChestCodeStep;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.Conditions;
import com.questhelper.requirements.item.ItemOnTileRequirement;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.npc.NpcRequirement;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.quest.QuestRequirement;
import com.questhelper.requirements.util.Operation;
import com.questhelper.requirements.var.VarbitBuilder;
import com.questhelper.requirements.var.VarbitRequirement;
import com.questhelper.requirements.widget.WidgetPresenceRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import com.questhelper.rewards.ExperienceReward;
import com.questhelper.rewards.ItemReward;
import com.questhelper.rewards.QuestPointReward;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.NpcStep;
import com.questhelper.steps.ObjectStep;
import com.questhelper.steps.PuzzleWrapperStep;
import com.questhelper.steps.QuestStep;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;
import static com.questhelper.requirements.util.LogicHelper.and;
import static com.questhelper.requirements.util.LogicHelper.not;
import static com.questhelper.requirements.util.LogicHelper.or;


@SuppressWarnings("FieldCanBeLocal")
public class RagAndBoneManIII extends BasicQuestHelper
{
	// Required items
	ItemRequirement sampleRequirement;
	ItemRequirement combatGear;

	// Recommended items
	ItemRequirement energyRestorePotion;

	ItemRequirement earMuffs;

	// Mid-quest item requirements
	ItemRequirement itemAcquiredDuringQuest;
	ItemRequirement asylumKey;

	// Zones
	Zone sampleZone;

	// Miscellaneous requirements
	VarbitRequirement hasFinishedCertainTask;
	VarbitRequirement bansheeKilled;

	// Steps
	private NpcStep startQuest;
	private ObjectStep enterArmouredZombieBase;
	private ConditionalStep armouredZombieBones;
	private ConditionalStep angryRatBones;
	private NpcStep returnToOddOldMan;
	private VarbitBuilder illusionVB;
	private VarbitRequirement illusionRomeo;
	private VarbitRequirement illusionTutorialIsland;
	private VarbitRequirement illusionCamdozaal;
	private VarbitRequirement illusionWizards;
	private VarbitRequirement illusionTolna;
	private NpcStep talkToDeath;
	private NpcStep talkToRomeo;
	private VarbitBuilder tutorialVB;
	private NpcStep talkToGielinorGuide;
	private NpcStep talkToSurvivalInstructor;
	private NpcStep catchShrimpWithYourHands;
	private NpcStep talkToSurvivalInstructorAgain;
	private ConditionalStep cFinishTutorialIsland;
	private Conditions lostSoulsDead;
	private NpcStep talkToTraibornInCamdozaal;
	private NpcStep killTheLostSoulsSurroundingTheKing;
	private NpcStep talkToKing;
	private ConditionalStep cCamdozaal;
	private VarbitBuilder wizardVB;
	private NpcStep talkToTraiborn;
	private NpcStep talkToArchmageSedridor;
	private NpcStep killSedridor;
	private NpcStep talkToTraibornAgain;
	private DetailedQuestStep pickUpSedridorsStaff;
	private ObjectStep makeBed;
	private NpcStep talkToArchmageSedridorAfterMakingTheBed;
	private ConditionalStep cWizards;
	private ConditionalStep cTolna;
	private NpcStep killTolna;
	private DetailedQuestStep dieToTolna;

	private ObjectStep jump;

	// The asylum
	private NpcStep talkToOddOldManToGetSentBack;
	private NpcStep talkToHorrifyingCreature;
	private ConditionalStep cTalkToHorrifyingCreature;
	private ObjectStep destroyGatestone1;
	private ObjectStep pickupAsylumKey;
	private ObjectStep searchDeskForEarmuffs;
	private ObjectStep goThroughEastDoor1;
	private NpcStep killBanshee;
	private ObjectStep destroyGatestone2;
	private ObjectStep unlockDoor;
	private ChestCodeStep solveDoorLock;
	private PuzzleWrapperStep solveDoorLockPW;
	private ObjectStep destroyGatestone3;
	private ObjectStep leaveLittlePlace;
	private ObjectStep headToLastGatestone;
	private ObjectStep destroyGatestone4;
	private ConditionalStep cBreakTheGatestones;
	private ObjectStep goDownToFight;
	private ConditionalStep cGoDownToFight;
	private NpcStep headlessSkeleton;
	private ConditionalStep cHeadlessSkeleton;
	private NpcStep talkToOddOldManToFinishQuest;

	@Override
	protected void setupZones()
	{
		sampleZone = new Zone(new WorldPoint(10, 10, 0), new WorldPoint(20, 20, 0));
	}

	@Override
	protected void setupRequirements()
	{
		// TODO: set fancy icon
		combatGear = new ItemRequirement("Combat gear", -1, -1);

		sampleRequirement = new ItemRequirement("Bucket", ItemID.BUCKET_EMPTY);

		energyRestorePotion = new ItemRequirement("Stamina potion", ItemCollections.STAMINA_POTIONS);

		itemAcquiredDuringQuest = new ItemRequirement("Book of Lore", ItemID.BOOK_OF_ASTROLOGY);

		hasFinishedCertainTask = new VarbitRequirement(VarbitID.PORT_TASK_SLOT_2_ID, 2);

		illusionVB = new VarbitBuilder(VarbitID.RAG_QUEST_3_IN_ILLUSION);
		illusionRomeo = illusionVB.eq(2);
		illusionTutorialIsland = illusionVB.eq(3);
		illusionCamdozaal = illusionVB.eq(4);
		illusionWizards = illusionVB.eq(5);
		illusionTolna = illusionVB.eq(6);

		tutorialVB = new VarbitBuilder(VarbitID.RAG_QUEST_3_TUTORIAL_PROGRESS);

		lostSoulsDead = not(new NpcRequirement(NpcID.RAG3_GHOST));

		wizardVB = new VarbitBuilder(VarbitID.RAG_QUEST_3_WIZARD_PROGRESS);

		bansheeKilled = new VarbitRequirement(VarbitID.RAG3_BANSHEE_KILLED, 1);
		earMuffs = new ItemRequirement("Ear protection", ItemCollections.EAR_PROTECTION).canBeObtainedDuringQuest();
		earMuffs.setConditionToHide(bansheeKilled);

		asylumKey = new ItemRequirement("Asylum key", ItemID.RAG3_KEY);
	}

	void setupSteps()
	{
		var spokenToTraibornOnce = new VarbitRequirement(VarbitID.RAG_QUEST_3, 12);
		var spokenToTraibornTwice = new VarbitRequirement(VarbitID.RAG_QUEST_3, 14, Operation.GREATER_EQUAL);
		var spokenToTraiborn = new VarbitRequirement(VarbitID.RAG_QUEST_3, 12, Operation.GREATER_EQUAL);

		startQuest = new NpcStep(this, NpcID.RAG_ODD_OLD_MAN_VIS, new WorldPoint(3361, 3506, 0), "Talk to the Odd Old Man north-east of Varrock to start the quest.");
		startQuest.addDialogStep("I'm guessing those displays are about done now?");
		startQuest.addDialogStep("Yes.");

		// TODO: Guide to the actual armoured zombie
		enterArmouredZombieBase = new ObjectStep(this, ObjectID.DOV_BASE_ENTRY_OPEN_OP, "");
		var killZombies = new NpcStep(this, NpcID.DOV_ARMOURED_ZOMBIE_MELEE_1, "Kill armoured zombies and fill the 3 bottles with the clouds they leave behind.", true);
		killZombies.addAlternateNpcs(NpcID.DOV_ARMOURED_ZOMBIE_MELEE_2, NpcID.DOV_ARMOURED_ZOMBIE_MELEE_3, NpcID.DOV_ARMOURED_ZOMBIE_MELEE_4, NpcID.DOV_ARMOURED_ZOMBIE_MELEE_5, NpcID.DOV_ARMOURED_ZOMBIE_RANGED_1,
			NpcID.DOV_ARMOURED_ZOMBIE_RANGED_2, NpcID.DOV_ARMOURED_ZOMBIE_RANGED_3, NpcID.DOV_ARMOURED_ZOMBIE_RANGED_4, NpcID.DOV_ARMOURED_ZOMBIE_RANGED_5, NpcID.DOV_ARMOURED_ZOMBIE_VARROCK_MELEE_1, NpcID.DOV_ARMOURED_ZOMBIE_VARROCK_MELEE_2);

		var inZombieBasement = new ZoneRequirement(new Zone(14151));

		armouredZombieBones = new ConditionalStep(this, enterArmouredZombieBase, "Collect bones from an armoured zombie inside Zemouregal's Base.");
		armouredZombieBones.addStep(inZombieBasement, killZombies);

		var inTolnasRift = new ZoneRequirement(new Zone(12370));

		var enterRift = new ObjectStep(this, ObjectID.SOULBANE_FALLOFF2_ROPE_MULTI, new WorldPoint(3310, 3452, 0), "Enter Tolna's Rift south-west of the Odd Old Man.", combatGear);
		var killAngryRat = new NpcStep(this, NpcID.SOULBANE_RAT2, new WorldPoint(3096, 5288, 0), "Kill an angry rat.");

		angryRatBones = new ConditionalStep(this, enterRift, "Kill an angry rat inside of Tolna's Rift.");
		angryRatBones.addStep(inTolnasRift, killAngryRat);

		returnToOddOldMan = new NpcStep(this, NpcID.RAG_ODD_OLD_MAN_VIS, new WorldPoint(3361, 3506, 0), "Return to the Odd Old Man.");
		returnToOddOldMan.addDialogStep("I've had enough of collecting bones!");

		// START OF ILLUSION LOOP AAAAAAAAAAAAAAA
		talkToDeath = new NpcStep(this, NpcID.RAG3_DEATH, new WorldPoint(3179, 5727, 0), "Talk to Death.");
		talkToRomeo = new NpcStep(this, NpcID.RAG3_ROMEO, new WorldPoint(3299, 5914, 1), "Talk to Romeo when he appears.");

		talkToGielinorGuide = new NpcStep(this, NpcID.RAG3_NEWBIE_BASICS_INSTRUCTOR, new WorldPoint(1365, 4642, 0), "Talk to the Gielinor Guide.");
		talkToSurvivalInstructor = new NpcStep(this, NpcID.RAG3_NEWBIE_SURVIVAL_INSTRUCTOR, new WorldPoint(1375, 4631, 0), "Talk to the Survival Expert.");
		catchShrimpWithYourHands = new NpcStep(this, NpcID.RAG3_NEWBIEFISHING, new WorldPoint(1375, 4628, 0), "Fish some shrimp with your hands.", true);
		talkToSurvivalInstructorAgain = new NpcStep(this, NpcID.RAG3_NEWBIE_SURVIVAL_INSTRUCTOR, new WorldPoint(1375, 4631, 0), "Talk to the Survival Expert again.");
		cFinishTutorialIsland = new ConditionalStep(this, talkToGielinorGuide, "Finish tutorial island. :)");
		cFinishTutorialIsland.addStep(tutorialVB.eq(1), talkToSurvivalInstructor);
		cFinishTutorialIsland.addStep(tutorialVB.eq(2), catchShrimpWithYourHands);
		cFinishTutorialIsland.addStep(tutorialVB.eq(3), talkToSurvivalInstructorAgain);

		killTheLostSoulsSurroundingTheKing = new NpcStep(this, NpcID.RAG3_GHOST, new WorldPoint(2954, 5799, 0), "Kill the Lost Souls attacking the king.", true);
		talkToKing = new NpcStep(this, NpcID.RAG3_KING_ROALD, new WorldPoint(2954, 5800, 0), "Talk to King Roald.");
		cCamdozaal = new ConditionalStep(this, killTheLostSoulsSurroundingTheKing, "Finish the Camdozaal segment.");
		talkToTraibornInCamdozaal = new NpcStep(this, NpcID.RAG3_TRAIBORN_CAMDOZAAL, new WorldPoint(2931, 5773, 0), "Talk to Wizard Traiborn in Camdozaal, south-west of where the king is being pummeled by ghosts.");
		talkToTraibornInCamdozaal.conditionToHideInSidebar(not(spokenToTraibornOnce));
		cCamdozaal.addStep(spokenToTraibornOnce, talkToTraibornInCamdozaal);
		cCamdozaal.addStep(lostSoulsDead, talkToKing);

		talkToArchmageSedridor = new NpcStep(this, NpcID.RAG3_HEAD_WIZARD, new WorldPoint(3102, 9572, 0), "Talk to Archmage Sedridor.");
		makeBed = new ObjectStep(this, ObjectID.RAG3_WIZARD_BED_MESSY, new WorldPoint(3100, 9573, 0), "Make the wizard's bed.");
		makeBed.conditionToHideInSidebar(spokenToTraibornTwice);
		talkToArchmageSedridorAfterMakingTheBed = new NpcStep(this, NpcID.RAG3_HEAD_WIZARD, new WorldPoint(3102, 9572, 0), "Talk to Archmage Sedridor after making his bed.");
		talkToArchmageSedridorAfterMakingTheBed.conditionToHideInSidebar(spokenToTraibornTwice);
		cWizards = new ConditionalStep(this, talkToArchmageSedridor, "Wizards.");

		var atLeastSecondLoop = new VarbitRequirement(VarbitID.RAG_QUEST_3_ILLUSION_TIMES_REACHED_WIZARDS, 2, Operation.GREATER_EQUAL);

		talkToTraiborn = new NpcStep(this, NpcID.RAG3_TRAIBORN, new WorldPoint(3116, 9564, 0), "Talk to Wizard Traiborn?");
		talkToTraiborn.conditionToHideInSidebar(or(not(atLeastSecondLoop), spokenToTraiborn));

		var sedridorInCombat = new NpcRequirement(NpcID.RAG3_HEAD_WIZARD_COMBAT);
		killSedridor = new NpcStep(this, NpcID.RAG3_HEAD_WIZARD_COMBAT, "Kill Archmage Sedridor.");
		killSedridor.conditionToHideInSidebar(not(spokenToTraibornTwice));
		var sedridorStaffOnGround = new ItemOnTileRequirement(ItemID.RAG3_STAFF);
		var sedridorStaff = new ItemRequirement("Sedridor's staff", ItemID.RAG3_STAFF);
		pickUpSedridorsStaff = new DetailedQuestStep(this, "Pick up Sedridor's staff from the ground", sedridorStaff);
		pickUpSedridorsStaff.conditionToHideInSidebar(not(spokenToTraibornTwice));
		talkToTraibornAgain = new NpcStep(this, NpcID.RAG3_TRAIBORN, new WorldPoint(3116, 9564, 0), "Talk to Wizard Traiborn.", sedridorStaff);
		talkToTraibornAgain.conditionToHideInSidebar(not(spokenToTraibornTwice));
		cWizards.addStep(sedridorStaff, talkToTraibornAgain);
		cWizards.addStep(sedridorStaffOnGround, pickUpSedridorsStaff);
		cWizards.addStep(sedridorInCombat, killSedridor);
		cWizards.addStep(and(atLeastSecondLoop, not(spokenToTraiborn)), talkToTraiborn);
		cWizards.addStep(wizardVB.eq(1), makeBed);
		cWizards.addStep(wizardVB.eq(2), talkToArchmageSedridorAfterMakingTheBed);

		dieToTolna = new DetailedQuestStep(this, "Die to Tolna. This is a safe death.");
		dieToTolna.conditionToHideInSidebar(spokenToTraibornTwice);
		killTolna = new NpcStep(this, new int[]{NpcID.RAG3_TOLNA1, NpcID.RAG3_TOLNA2, NpcID.RAG3_TOLNA3}, "Kill the Tolna heads with the staff.", sedridorStaff.equipped());
		killTolna.conditionToHideInSidebar(not(spokenToTraibornTwice));
		killTolna.setAllowMultipleHighlights(true);
		cTolna = new ConditionalStep(this, dieToTolna, "Deal with Tolna.");
		cTolna.addStep(sedridorStaff, killTolna);

		jump = new ObjectStep(this, ObjectID.RAG3_PIT, "Take a leap of faith into the pit.");
		jump.conditionToHideInSidebar(not(spokenToTraibornTwice));

		var inAsylum = new VarbitRequirement(VarbitID.RAG_QUEST_3_IN_ASYLUM, 1);
		var earMuffsEquipped = earMuffs.equipped();

		talkToOddOldManToGetSentBack = new NpcStep(this, NpcID.RAG_ODD_OLD_MAN_VIS, new WorldPoint(3361, 3506, 0), "Talk to the Odd Old Man north-east of Varrock to get sent back to the dungeon.");

		talkToHorrifyingCreature = new NpcStep(this, NpcID.RAG3_STALKER, new WorldPoint(1359, 4785, 0), "Talk to the Horrifying Creature in the north-west room.");
		cTalkToHorrifyingCreature = new ConditionalStep(this, talkToOddOldManToGetSentBack);
		cTalkToHorrifyingCreature.addStep(inAsylum, talkToHorrifyingCreature);

		var shouldDestroyGatestone1 = new VarbitRequirement(VarbitID.RAG_QUEST_3_GATESTONE_1, 0);
		var shouldDestroyGatestone2 = new VarbitRequirement(VarbitID.RAG_QUEST_3_GATESTONE_2, 0);
		var shouldDestroyGatestone3 = new VarbitRequirement(VarbitID.RAG_QUEST_3_GATESTONE_3, 0);
		var shouldDestroyGatestone4 = new VarbitRequirement(VarbitID.RAG_QUEST_3_GATESTONE_4, 0);
		destroyGatestone1 = new ObjectStep(this, ObjectID.RAG3_GATESTONE_VIS, new WorldPoint(1364, 4790, 0), "Destroy the first gatestone just north-east of the horrifying creature.");
		destroyGatestone2 = new ObjectStep(this, ObjectID.RAG3_GATESTONE_VIS, new WorldPoint(1384, 4789, 0), "Destroy the second gatestone.", earMuffsEquipped);
		destroyGatestone3 = new ObjectStep(this, ObjectID.RAG3_GATESTONE_VIS, new WorldPoint(1397, 4745, 0), "Destroy the third gatestone.");
		destroyGatestone4 = new ObjectStep(this, ObjectID.RAG3_GATESTONE_VIS, new WorldPoint(1356, 4739, 0), "Destroy the last gatestone. Avoid the shadows. If you get hit, you get teleported back and take some damage.");
		destroyGatestone4.addSafeSpots(
			new WorldPoint(1375, 4739, 0),
			new WorldPoint(1373, 4738, 0),
			new WorldPoint(1371, 4739, 0),
			new WorldPoint(1370, 4739, 0),
			new WorldPoint(1368, 4741, 0),
			new WorldPoint(1367, 4741, 0),
			new WorldPoint(1366, 4740, 0),
			new WorldPoint(1364, 4741, 0),
			new WorldPoint(1361, 4741, 0),
			new WorldPoint(1360, 4741, 0),
			new WorldPoint(1357, 4740, 0)
		);
		destroyGatestone4.setLinePoints(List.of(
			new WorldPoint(1380, 4739, 0),
			new WorldPoint(1375, 4739, 0),
			new WorldPoint(1375, 4738, 0),
			new WorldPoint(1371, 4738, 0),
			new WorldPoint(1371, 4739, 0),
			new WorldPoint(1370, 4739, 0),
			new WorldPoint(1369, 4740, 0),
			new WorldPoint(1368, 4741, 0),
			new WorldPoint(1367, 4741, 0),
			new WorldPoint(1366, 4740, 0),
			new WorldPoint(1365, 4740, 0),
			new WorldPoint(1364, 4741, 0),
			new WorldPoint(1363, 4740, 0),
			new WorldPoint(1362, 4740, 0),
			new WorldPoint(1361, 4741, 0),
			new WorldPoint(1360, 4741, 0),
			new WorldPoint(1359, 4740, 0),
			new WorldPoint(1357, 4740, 0)
		));

		pickupAsylumKey = new ObjectStep(this, ObjectID.RAG3_ASYLUM_DESK, new WorldPoint(1353, 4787, 0), "Search the desk north-west of the Horrifying Creature for a key and some earmuffs.");

		// The desk can be searched repeatedly for more earmuffs
		searchDeskForEarmuffs = new ObjectStep(this, ObjectID.RAG3_ASYLUM_DESK, new WorldPoint(1353, 4787, 0), "Search the desk north-west of the Horrifying Creature for some earmuffs.");
		pickupAsylumKey.addSubSteps(searchDeskForEarmuffs);

		goThroughEastDoor1 = new ObjectStep(this, ObjectID.RAG3_ASYLUM_GATE_LOCKED_KEY_1, new WorldPoint(1379, 4781, 0), "Go through the door to the east to kill the banshee.", earMuffsEquipped, asylumKey);

		var inA1 = new ZoneRequirement(new Zone(new WorldPoint(1379, 4779, 0), new WorldPoint(1404, 4799, 0)));
		var inA2 = new ZoneRequirement(new Zone(new WorldPoint(1379, 4799, 0), new WorldPoint(1404, 4743, 0)));
		var inA3 = new ZoneRequirement(new Zone(new WorldPoint(1395, 4745, 0), new WorldPoint(1401, 4746, 0)));
		var bansheeAlive = new NpcRequirement(NpcID.RAG3_BANSHEE);
		killBanshee = new NpcStep(this, NpcID.RAG3_BANSHEE, "Kill the Ancient Banshee.", earMuffsEquipped, asylumKey);

		var combinationLockWidgetOpen = new WidgetPresenceRequirement(InterfaceID.CombinationLock.CONTENTS);
		solveDoorLock = new ChestCodeStep(this, "door", "3118", 10, 3, 1, 1, 8);
		solveDoorLockPW = solveDoorLock.puzzleWrapStep("Unlock the door. The answer is somewhere in this asylum.");
		unlockDoor = new ObjectStep(this, ObjectID.RAG3_ASYLUM_GATE_LOCKED_CODE, new WorldPoint(1400, 4746, 0), "Unlock the door.");
		unlockDoor.addSubSteps(solveDoorLockPW);
		var doorUnlocked = new VarbitRequirement(VarbitID.RAG3_ASYLUM_GATE_CODE, 1);

		leaveLittlePlace = new ObjectStep(this, ObjectID.RAG3_ASYLUM_GATE_LOCKED_CODE, new WorldPoint(1400, 4746, 0), "Head towards the last gatestone.");
		headToLastGatestone = new ObjectStep(this, ObjectID.RAG3_ASYLUM_GATE_UNLOCKED, new WorldPoint(1390, 4742, 0), "Head towards the last gatestone.");
		headToLastGatestone.addSubSteps(leaveLittlePlace);

		cBreakTheGatestones = new ConditionalStep(this, talkToOddOldManToGetSentBack);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone1), destroyGatestone1);
		cBreakTheGatestones.addStep(and(inAsylum, not(asylumKey)), pickupAsylumKey);
		cBreakTheGatestones.addStep(and(inAsylum, not(earMuffs), not(bansheeKilled)), searchDeskForEarmuffs);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone2, inA1, bansheeAlive), killBanshee);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone2, inA1), destroyGatestone2);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone2), goThroughEastDoor1);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone3, doorUnlocked), destroyGatestone3);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone3, combinationLockWidgetOpen), solveDoorLockPW);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone3, inA2), unlockDoor);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone3), goThroughEastDoor1);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone4, inA3), leaveLittlePlace);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone4, inA2), headToLastGatestone);
		cBreakTheGatestones.addStep(and(inAsylum, shouldDestroyGatestone4), destroyGatestone4);

		goDownToFight = new ObjectStep(this, ObjectID.RAG3_ASYLUM_STAIRS_DOWN, new WorldPoint(1371, 4790, 0), "Climb downstairs, ready for a fight.");
		cGoDownToFight = new ConditionalStep(this, talkToOddOldManToGetSentBack);
		cGoDownToFight.addStep(inAsylum, goDownToFight);

		headlessSkeleton = new NpcStep(this, NpcID.RAG3_SKELETAL_HORROR, new WorldPoint(1374, 4830, 0), "Kill the Skeletal Horror. Use Protect from Melee to avoid most damage.");
		cHeadlessSkeleton = new ConditionalStep(this, talkToOddOldManToGetSentBack);
		cHeadlessSkeleton.addStep(inAsylum, headlessSkeleton);

		talkToOddOldManToFinishQuest = new NpcStep(this, NpcID.RAG_ODD_OLD_MAN_NOSACK_VIS, new WorldPoint(3361, 3506, 0), "Talk to the Odd Old Man north-east of Varrock to finish the quest.");
	}

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupSteps();

		var steps = new HashMap<Integer, QuestStep>();

		for (var i = 0; i < 500; ++i) {
			var step = new DetailedQuestStep(this, "TODO " + i);
			steps.put(i, step);
		}

		steps.put(0, startQuest);

		// TODO: do you _HAVE_ to check the list? I will assume _NO_
		// [2026-11-22T13:47:23Z 821] varbit RAG_QUEST_3_CHECKED_LIST (16879) 0 -> 1

		steps.put(2, armouredZombieBones);

		// Killed armour zombie, first creature:
		// [2026-11-22T13:54:41Z 1552] varbit RAG3_FIRST_BONE (16878) 0 -> 3
		// [2026-11-22T13:54:41Z 1552] varbit RAG_QUEST_3 (16877) 2 -> 4
		steps.put(4, angryRatBones);

		// Killed angry giant rat, my second creature:
		// [2026-11-22T13:56:29Z 1732] varbit RAG_QUEST_3 (16877) 4 -> 6

		steps.put(6, returnToOddOldMan);

		// after enraging the old man:
		// [2026-11-22T13:58:28Z 1930] varp OPTION_MASTER_VOLUME (3796) 0 -> 93
		// [2026-11-22T13:59:38Z 2046] varbit RAG_QUEST_3_FAKE_DEATH (16880) 0 -> 1
		// [2026-11-22T13:59:38Z 2046] varbit TRACKING_KILLING_DAMAGE (16680) 16 -> 99
		// [2026-11-22T13:59:38Z 2046] varp TRACKING_DEATHS (4517) 58 -> 59
		// [2026-11-22T13:59:41Z 2052] varbit HOLDING_INVENTORY_LOCATION (14283) 0 -> 7
		// [2026-11-22T13:59:41Z 2052] varp DISEASE (456) 0 -> -1
		// [2026-11-22T13:59:41Z 2052] varbit RAG_QUEST_3_FAKE_DEATH (16880) 1 -> 0
		// [2026-11-22T13:59:41Z 2052] varbit RAG_QUEST_3_ILLUSION_TIMES_STARTED (16884) 0 -> 1
		// [2026-11-22T13:59:41Z 2052] varbit RAG_QUEST_3 (16877) 6 -> 8
		// [2026-11-22T13:59:41Z 2052] varbit RAG_QUEST_3_IN_ILLUSION (16891) 0 -> 1


		var inDeathRoom = new ZoneRequirement(new Zone(12633));


		var cIllusion = new ConditionalStep(this, returnToOddOldMan);
		cIllusion.addStep(inDeathRoom, talkToDeath);
		cIllusion.addStep(illusionRomeo, talkToRomeo);
		cIllusion.addStep(illusionTutorialIsland, cFinishTutorialIsland);
		cIllusion.addStep(illusionCamdozaal, cCamdozaal);
		cIllusion.addStep(illusionWizards, cWizards);
		cIllusion.addStep(illusionTolna, cTolna);

		steps.put(8, cIllusion);
		steps.put(10, cIllusion);
		steps.put(12, cIllusion);
		steps.put(14, cIllusion);
		steps.put(16, cIllusion);

		steps.put(18, jump);

		steps.put(20, cTalkToHorrifyingCreature);

		steps.put(22, cBreakTheGatestones);

		steps.put(24, cGoDownToFight);

		steps.put(26, cHeadlessSkeleton);

		steps.put(28, talkToOddOldManToFinishQuest);

		// [2026-11-22T14:03:06Z 2393] varbit RAG_QUEST_3_DEATH_CHAT (16881) 0 -> 1
		// [2026-11-22T14:03:11Z 2401] varbit RAG_QUEST_3_ILLUSION_TIMES_REACHED_VOID (16885) 0 -> 1
		// [2026-11-22T14:03:11Z 2401] varbit RAG_QUEST_3_IN_ILLUSION (16891) 1 -> 2

		return steps;
	}

	@Override
	public List<Requirement> getGeneralRequirements()
	{
		return List.of(
			new QuestRequirement(QuestHelperQuest.RAG_AND_BONE_MAN_II, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.DRAGON_SLAYER_I, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.THE_GREAT_BRAIN_ROBBERY, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.DEFENDER_OF_VARROCK, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.TOWER_OF_LIFE, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.A_SOULS_BANE, QuestState.FINISHED),
			new SkillRequirement(Skill.SLAYER, 58, false)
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
			combatGear
		);
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		return List.of(
		);
	}

	@Override
	public List<String> getCombatRequirements()
	{
		return List.of(
			"Ancient Banshee (lvl 113)",
			"Skeletal Horror (lvl 220)"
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
		return new QuestPointReward(3);
	}

	@Override
	public List<ExperienceReward> getExperienceRewards()
	{
		return List.of(
			new ExperienceReward(Skill.PRAYER, 10000, true),
			new ExperienceReward(Skill.SLAYER, 10000, true)
		);
	}

	@Override
	public List<ItemReward> getItemRewards()
	{
		return List.of(
		);
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return List.of(
			new UnlockReward("Access to the upgraded bonesack")
		);
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		var sections = new ArrayList<PanelDetails>();

		sections.add(new PanelDetails("Starting off", List.of(
			startQuest,
			armouredZombieBones,
			angryRatBones,
			returnToOddOldMan
		), List.of(
			combatGear
		)));

		sections.add(new PanelDetails("Death's Domain", List.of(
			talkToDeath,
			talkToRomeo
		)));

		sections.add(new PanelDetails("Tutorial Island", List.of(
			talkToGielinorGuide,
			talkToSurvivalInstructor,
			catchShrimpWithYourHands,
			talkToSurvivalInstructorAgain
		)));

		sections.add(new PanelDetails("Camdozaal", List.of(
			talkToTraibornInCamdozaal,
			killTheLostSoulsSurroundingTheKing,
			talkToKing
		)));

		sections.add(new PanelDetails("The Wizard's Tower", List.of(
			talkToTraiborn,
			talkToArchmageSedridor,
			killSedridor,
			makeBed,
			talkToArchmageSedridorAfterMakingTheBed,

			pickUpSedridorsStaff,
			talkToTraibornAgain
		)));

		sections.add(new PanelDetails("The Rift", List.of(
			dieToTolna,
			killTolna
		)));

		sections.add(new PanelDetails("Escape!", List.of(
			jump,
			talkToOddOldManToGetSentBack,
			talkToHorrifyingCreature
		), List.of(
			combatGear
		)));

		sections.add(new PanelDetails("The gatestones", List.of(
			destroyGatestone1,
			pickupAsylumKey,
			goThroughEastDoor1,
			killBanshee,
			destroyGatestone2,
			unlockDoor,
			destroyGatestone3,
			headToLastGatestone,
			destroyGatestone4
		), List.of(
			combatGear
		)));

		sections.add(new PanelDetails("The Skeletal Horror", List.of(
			goDownToFight,
			headlessSkeleton,
			talkToOddOldManToFinishQuest
		), List.of(
			combatGear
		)));

		return sections;
	}
}
