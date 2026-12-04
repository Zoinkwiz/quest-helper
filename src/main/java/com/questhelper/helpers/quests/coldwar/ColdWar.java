package com.questhelper.helpers.quests.coldwar;

import com.questhelper.collections.ItemCollections;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.Conditions;
import com.questhelper.requirements.conditional.ObjectCondition;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.util.LogicType;
import com.questhelper.requirements.util.Operation;
import com.questhelper.requirements.var.VarbitRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import com.questhelper.rewards.ExperienceReward;
import com.questhelper.rewards.QuestPointReward;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.*;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;

import java.util.*;

public class ColdWar extends BasicQuestHelper
{
	//Items Required
	ItemRequirement oakPlanks, oakPlankHighlight, steelNails, hammer, spade, spadeHighlight, clockworkOrSteelBar,
		clockwork, steelBar, plank, silk, rawCodOrCharos, swampTar, feathers, mahoganyPlank, leather, cowbell,
	    clockworkBookHighlight, clockworkSuit, clockworkSuitHighlight, missionReportHighlight, lumbridgeMissionReport, mahoganyPlankHighlight, leatherHighlight,
		bongos, kgpId;

	//Items Recommended
	ItemRequirement combatGear, teleportArdougne, teleportLumbridge2, teleportHouse;

	Requirement isOnIceberg, birdHideBuilt, tableNearby, isPenguin, isInPenguinPen, isAtZoo, isAtLumbridgeSheepFarm,
		isInAgilityStart, isInAgilityWater, isInAgilityStones, isInAgilityTreadSoftly, isInAgilityCrossIce, isInAgilityDone,
		isInPingPongRoom, isPreWarRoom, isInIcelordPit, isInIcelordRoom, isEmoting, isInPenguinRooms, guardMoved, notPenguin;

	QuestStep talkToLarry, talkToLarryAgain, usePlankOnFirmSnow, useSpadeOnBirdHide, learnPenguinEmotes,
		talkToLarryAfterEmotes, returnToRellekka, talkToLarryInRellekka, enterPoh, makeClockwork, makePenguin,
		bringSuitToLarry, talkToLarryOnIcebergWithSuit, tuxedoTime, enterPenguinPen, talkToZooPenguin, emoteAtPenguin,
		exitSuit, readMissionReport, tuxedoTimeLumbridge, talkToThing, emoteAtPenguinInLumbridge,
		returnToZooPenguin, returnToThing, fredTheFarmer, stealCowbell, askThingAboutOutpost, tellLarryAboutOutpost, kgpAgent,
		emoteAtPenguinOutpost, noodle1, noodle2, kgpAgent2, enterAvalanche, kgpAgentInAvalanche, enterAgilityCourse, agilityCourse,
		agilityEnterWater, agilityExitWater, agilityJumpStones, agilityTreadSoftly, agilityCrossIce, agilityDone,
		tellLarryAboutArmy, kgpBeforePingPong, pingPong1, removePenguinSuitForBongos, makeBongos, pingPong2,
		pingPong3, openControlDoor, enterWarRoom, exitIcelordPen, killIcelords, useChasm, tellLarryPlans,
		enterAvalanche2, enterAvalanche3, travelToZoo, tuxedoTimeForPhrase, enterPenguinPenForPhrase, tuxedoTimeLumbridgeForPhrase,
		exitSuitAtZoo, exitSuitForFred, tuxedoTimeForOutpost, leavePenguinPen, leavePenguinPenAfterPhrase, exitSuitBeforeZoo,
		exitSuitBeforeIceberg, tuxedoTimeForKgp, tuxedoTimeForDebrief, tuxedoTimeForPingPong, tuxedoTimeForBand,
		removePenguinSuitAfterAgility, stealCowbellForBand;

	//Zones
	Zone onIceberg, inPenguinPen, inPenguinPen2, atZoo, atLumbridgeSheepFarm, inAgilityStart, inAgilityWater, inAgilityStones,
		inAgilityTreadSoftly, inAgilityCrossIce, inAgilityDone, inPingPongRoom, preWarRoom, warRoom, inIcelordPit, inIcelordRoom, inPenguinRooms;

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupConditions();
		setupSteps();

		Map<Integer, QuestStep> steps = new HashMap<>();
		steps.put(0, talkToLarry);

		ConditionalStep settingUpTheBirdHide = new ConditionalStep(this, talkToLarryAgain);
		settingUpTheBirdHide.addStep(birdHideBuilt, useSpadeOnBirdHide);
		settingUpTheBirdHide.addStep(isOnIceberg, usePlankOnFirmSnow);
		steps.put(5, settingUpTheBirdHide);

		steps.put(10, learnPenguinEmotes);

		ConditionalStep larryInAfterEmotes = new ConditionalStep(this, talkToLarryInRellekka);
		larryInAfterEmotes.addStep(isOnIceberg, talkToLarryAfterEmotes);
		steps.put(15, larryInAfterEmotes);

		ConditionalStep larryInRellekka = new ConditionalStep(this, talkToLarryInRellekka);
		larryInRellekka.addStep(isOnIceberg, returnToRellekka);
		steps.put(20, larryInRellekka);

		ConditionalStep clockworkPenguin = new ConditionalStep(this, enterPoh);
		clockworkPenguin.addStep(clockworkSuit, bringSuitToLarry);
		clockworkPenguin.addStep(new Conditions(tableNearby, clockwork), makePenguin);
		clockworkPenguin.addStep(new Conditions(tableNearby), makeClockwork);
		steps.put(25, clockworkPenguin);

		steps.put(30, talkToLarryOnIcebergWithSuit);

		ConditionalStep zooPenguinTrust = new ConditionalStep(this, tuxedoTime);
		zooPenguinTrust.addStep(isEmoting, emoteAtPenguin);
		zooPenguinTrust.addStep(isInPenguinPen, talkToZooPenguin);
		zooPenguinTrust.addStep(isPenguin, enterPenguinPen);
		steps.put(35, zooPenguinTrust);

		steps.put(40, talkToZooPenguin);

		ConditionalStep lumbridgeVisit1 = new ConditionalStep(this, tuxedoTimeLumbridge);
		lumbridgeVisit1.addStep(new Conditions(isEmoting), emoteAtPenguinInLumbridge);
		lumbridgeVisit1.addStep(new Conditions(isPenguin, isAtLumbridgeSheepFarm), talkToThing);
		lumbridgeVisit1.addStep(isInPenguinPen, leavePenguinPen);
		lumbridgeVisit1.addStep(new Conditions(isPenguin, isAtZoo), exitSuit);
		steps.put(45, lumbridgeVisit1);

		ConditionalStep getPhrase = new ConditionalStep(this, travelToZoo);
		getPhrase.addStep(isEmoting, emoteAtPenguin);
		getPhrase.addStep(isInPenguinPen, returnToZooPenguin);
		getPhrase.addStep(new Conditions(isPenguin, isAtZoo), enterPenguinPenForPhrase);
		getPhrase.addStep(isAtZoo, tuxedoTimeForPhrase);
		getPhrase.addStep(isPenguin, exitSuitBeforeZoo);
		steps.put(50, getPhrase);

		ConditionalStep givePhrase = new ConditionalStep(this, tuxedoTimeLumbridgeForPhrase);
		givePhrase.addStep(isEmoting, emoteAtPenguinInLumbridge);
		givePhrase.addStep(new Conditions(isPenguin, isAtLumbridgeSheepFarm), returnToThing);
		givePhrase.addStep(isInPenguinPen, leavePenguinPenAfterPhrase);
		givePhrase.addStep(new Conditions(isPenguin, isAtZoo), exitSuitAtZoo);
		steps.put(55, givePhrase);

		ConditionalStep talkToFred = new ConditionalStep(this, fredTheFarmer);
		talkToFred.addStep(isPenguin, exitSuitForFred);
		steps.put(60, talkToFred);

		// The cowbell isn't needed for the sheep-penguins, but it's on the way and needed later
		ConditionalStep outpostInfo = new ConditionalStep(this, stealCowbell);
		outpostInfo.addStep(isEmoting, emoteAtPenguinInLumbridge);
		outpostInfo.addStep(isPenguin, askThingAboutOutpost);
		outpostInfo.addStep(cowbell, tuxedoTimeForOutpost);
		steps.put(65, outpostInfo);

		ConditionalStep enterTheIceberg = new ConditionalStep(this, tellLarryAboutOutpost);
		enterTheIceberg.addStep(isEmoting, emoteAtPenguinOutpost);
		enterTheIceberg.addStep(new Conditions(isOnIceberg, notPenguin), tuxedoTimeForKgp);
		enterTheIceberg.addStep(isOnIceberg, kgpAgent);
		enterTheIceberg.addStep(isPenguin, exitSuitBeforeIceberg);
		steps.put(70, enterTheIceberg);

		steps.put(75, noodle1);

		steps.put(80, noodle2);

		steps.put(85, kgpAgent2);

		ConditionalStep debriefSteps = new ConditionalStep(this, enterAvalanche);
		debriefSteps.addStep(notPenguin, tuxedoTimeForDebrief);
		debriefSteps.addStep(isInPenguinRooms, kgpAgentInAvalanche);
		steps.put(90, debriefSteps);
		steps.put(95, debriefSteps);

		ConditionalStep agilityCourse = new ConditionalStep(this, enterAgilityCourse);
		agilityCourse.addStep(isInAgilityStart, agilityEnterWater);
		agilityCourse.addStep(isInAgilityWater, agilityExitWater);
		agilityCourse.addStep(isInAgilityStones, agilityJumpStones);
		agilityCourse.addStep(isInAgilityTreadSoftly, agilityTreadSoftly);
		agilityCourse.addStep(isInAgilityCrossIce, agilityCrossIce);
		agilityCourse.addStep(isInAgilityDone, agilityDone);
		steps.put(100, agilityCourse);

		ConditionalStep reportArmy = new ConditionalStep(this, tellLarryAboutArmy);
		reportArmy.addStep(isPenguin, removePenguinSuitAfterAgility);
		steps.put(105, reportArmy);

		ConditionalStep goTalkToPingPong = new ConditionalStep(this, enterAvalanche2);
		goTalkToPingPong.addStep(notPenguin, tuxedoTimeForPingPong);
		goTalkToPingPong.addStep(isInPenguinRooms, pingPong1);
		steps.put(110, goTalkToPingPong);

		ConditionalStep gatherInstruments = new ConditionalStep(this, makeBongos);
		gatherInstruments.addStep(new Conditions(bongos, cowbell, isInPenguinRooms), pingPong2);
		gatherInstruments.addStep(new Conditions(bongos, cowbell, notPenguin), tuxedoTimeForBand);
		gatherInstruments.addStep(new Conditions(bongos, cowbell), enterAvalanche3);
		gatherInstruments.addStep(bongos, stealCowbellForBand);
		gatherInstruments.addStep(isPenguin, removePenguinSuitForBongos);
		steps.put(115, gatherInstruments);

		ConditionalStep enterControlRoom = new ConditionalStep(this, enterAvalanche3);
		// You lose the suit when you're caught in the war room, so check the war room first
		enterControlRoom.addStep(isPreWarRoom, enterWarRoom);
		enterControlRoom.addStep(notPenguin, tuxedoTimeForBand);
		enterControlRoom.addStep(guardMoved, openControlDoor);
		enterControlRoom.addStep(isInPenguinRooms, pingPong3);
		steps.put(120, enterControlRoom);

		steps.put(125, killIcelords);

		ConditionalStep escape = new ConditionalStep(this, tellLarryPlans);
		escape.addStep(isInIcelordPit, exitIcelordPen);
		escape.addStep(isInIcelordRoom, useChasm);
		steps.put(130, escape);

		return steps;
	}

	@Override
	protected void setupRequirements()
	{
		oakPlanks = new ItemRequirement("Oak Planks (unnoted)", ItemID.PLANK_OAK, 10);
		oakPlankHighlight = new ItemRequirement("Oak Plank", ItemID.PLANK_OAK, 1);
		oakPlankHighlight.setHighlightInInventory(true);
		steelNails = new ItemRequirement("Steel Nails", ItemID.NAILS, 10);
		hammer = new ItemRequirement("Hammer", ItemCollections.HAMMER).isNotConsumed();
		spade = new ItemRequirement("Spade", ItemID.SPADE, 1).isNotConsumed();
		spadeHighlight = spade.highlighted();
		clockworkOrSteelBar = new ItemRequirement("Clockwork or Steel Bar", ItemID.STEEL_BAR);
		clockworkOrSteelBar.addAlternates(ItemID.POH_CLOCKWORK_MECHANISM);
		clockworkOrSteelBar.setDisplayMatchedItemName(true);
		steelBar = new ItemRequirement("Steel Bar", ItemID.STEEL_BAR);
		clockwork = new ItemRequirement("Clockwork", ItemID.POH_CLOCKWORK_MECHANISM, 1);
		plank = new ItemRequirement("Normal Plank", ItemID.WOODPLANK, 1);
		silk = new ItemRequirement("Silk", ItemID.SILK, 1);
		rawCodOrCharos = new ItemRequirement("Raw Cod", ItemID.RAW_COD).doNotAggregate();
		rawCodOrCharos.addAlternates(ItemID.RING_OF_CHAROS_UNLOCKED);
		rawCodOrCharos.setDisplayMatchedItemName(true);
		rawCodOrCharos.setTooltip("Ring of Charos (a) can also be used.");
		swampTar = new ItemRequirement("Swamp Tar", ItemID.SWAMP_TAR, 1);
		feathers = new ItemRequirement("Feathers", ItemID.FEATHER, 5);
		mahoganyPlank = new ItemRequirement("Mahogany Plank", ItemID.PLANK_MAHOGANY, 1);
		leather = new ItemRequirement("Leather", ItemID.LEATHER, 1);
		cowbell = new ItemRequirement("Cowbell", ItemID.PENG_COWBELL, 1);
		teleportLumbridge2 = new ItemRequirement("Teleports to Lumbridge", ItemID.POH_TABLET_LUMBRIDGETELEPORT, 2);
		teleportHouse = new ItemRequirement("Teleport to PoH with a clockwork table", ItemID.POH_TABLET_TELEPORTTOHOUSE,
			1);
		teleportArdougne = new ItemRequirement("Teleport to Ardougne", ItemID.POH_TABLET_ARDOUGNETELEPORT, 4);

		clockworkBookHighlight = new ItemRequirement("Clockwork book", ItemID.PENG_BOOK);
		clockworkBookHighlight.setHighlightInInventory(true);
		clockworkSuit = new ItemRequirement("Clockwork suit", ItemID.PENG_SUIT_UNWOUND);
		clockworkSuitHighlight = new ItemRequirement("Clockwork suit", ItemID.PENG_SUIT_UNWOUND);
		clockworkSuitHighlight.setHighlightInInventory(true);
		missionReportHighlight = new ItemRequirement("Mission report", ItemID.PENG_REPORT_1);
		missionReportHighlight.setHighlightInInventory(true);
		lumbridgeMissionReport = new ItemRequirement("Lumbridge mission report", ItemID.PENG_REPORT_2);
		mahoganyPlankHighlight = new ItemRequirement("Mahogany Plank", ItemID.PLANK_MAHOGANY);
		mahoganyPlankHighlight.setHighlightInInventory(true);
		leatherHighlight = new ItemRequirement("Leather", ItemID.LEATHER);
		leatherHighlight.setHighlightInInventory(true);
		bongos = new ItemRequirement("Penguin bongos", ItemID.PENG_BONGOS);
		kgpId = new ItemRequirement("Kgp id card", ItemID.PENG_ID);
		kgpId.setTooltip("You can get another from Noodle");
		combatGear = new ItemRequirement("Combat gear and food", -1, -1).isNotConsumed();
	}

	@Override
	protected void setupZones()
	{
		onIceberg = new Zone(new WorldPoint(2641, 3978, 1), new WorldPoint(2681, 4011, 1));
		inPenguinPen = new Zone(new WorldPoint(2592, 3267, 0), new WorldPoint(2597, 3271, 0));
		inPenguinPen2 = new Zone(new WorldPoint(2592, 3272, 0), new WorldPoint(2595, 3273, 0));
		atZoo = new Zone(new WorldPoint(2592, 3260, 0), new WorldPoint(2650, 3290, 0));
		atLumbridgeSheepFarm = new Zone(new WorldPoint(3170, 3253, 0), new WorldPoint(3215, 3285, 0));
		inAgilityStart = new Zone(new WorldPoint(2638, 4032, 1), new WorldPoint(2648, 4056, 1));
		inAgilityWater = new Zone(new WorldPoint(2628, 4053, 0), new WorldPoint(2635, 4065, 0));
		inAgilityStones = new Zone(new WorldPoint(2630, 4057, 1), new WorldPoint(2635, 4065, 1));
		inAgilityTreadSoftly = new Zone(new WorldPoint(2635, 4064, 1), new WorldPoint(2662, 4088, 1));
		inAgilityCrossIce = new Zone(new WorldPoint(2663, 4068, 1), new WorldPoint(2666, 4084, 1));
		inAgilityDone = new Zone(new WorldPoint(2652, 4035, 1), new WorldPoint(2666, 4042, 1));
		inPingPongRoom = new Zone(new WorldPoint(2664, 10394, 0), new WorldPoint(2672, 10399, 0));
		preWarRoom = new Zone(new WorldPoint(2641, 10410, 0), new WorldPoint(2671, 10419, 0));
		warRoom = new Zone(new WorldPoint(2672, 10405, 0), new WorldPoint(2690, 10430, 0));
		inIcelordPit = new Zone(new WorldPoint(2639, 10422, 0), new WorldPoint(2652, 10428, 0));
		inIcelordRoom = new Zone(new WorldPoint(2636, 10418, 0), new WorldPoint(2656, 10429, 0));
		inPenguinRooms = new Zone(new WorldPoint(2631, 10370, 0), new WorldPoint(2672, 10408, 0));
	}

	public void setupConditions()
	{
		isOnIceberg = new ZoneRequirement(onIceberg);
		birdHideBuilt = new VarbitRequirement(VarbitID.PENG_MULTI_HIDE, 1);
		tableNearby = new Conditions(LogicType.OR,
			new ObjectCondition(ObjectID.POH_CLOCKMAKING_3),
			new ObjectCondition(ObjectID.POH_CLOCKMAKING_4));
		isPenguin = new VarbitRequirement(VarbitID.PENG_TRANSMOG, 1);
		notPenguin = new VarbitRequirement(VarbitID.PENG_TRANSMOG, 0);
		isInPenguinPen = new ZoneRequirement(inPenguinPen, inPenguinPen2);
		isEmoting = new VarbitRequirement(VarbitID.PENG_DOING_GREETING, 1);
		isAtZoo = new ZoneRequirement(atZoo);
		isAtLumbridgeSheepFarm = new ZoneRequirement(atLumbridgeSheepFarm);
		isInAgilityStart = new ZoneRequirement(inAgilityStart);
		isInAgilityWater = new ZoneRequirement(inAgilityWater);
		isInAgilityStones = new ZoneRequirement(inAgilityStones);
		isInAgilityTreadSoftly = new ZoneRequirement(inAgilityTreadSoftly);
		isInAgilityCrossIce = new ZoneRequirement(inAgilityCrossIce);
		isInAgilityDone = new ZoneRequirement(inAgilityDone);
		isInPingPongRoom = new ZoneRequirement(inPingPongRoom);
		isPreWarRoom = new ZoneRequirement(preWarRoom, warRoom);
		isInIcelordPit = new ZoneRequirement(inIcelordPit);
		isInIcelordRoom = new ZoneRequirement(inIcelordRoom);
		isInPenguinRooms = new ZoneRequirement(inPenguinRooms);
		guardMoved = new VarbitRequirement(VarbitID.PENG_MULTI_KGP, 2, Operation.GREATER_EQUAL);
	}

	public void setupSteps()
	{
		talkToLarry = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(2597, 3266, 0), "Talk to Larry at the Ardougne Zoo.");
		talkToLarry.addDialogSteps("Yes.", "Okay, why not!");

		talkToLarryAgain = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(2597, 3266, 0), "Talk to Larry again.", oakPlanks, steelNails, hammer, spade);
		talkToLarryAgain.addDialogStep("Yes, I have all the materials.");
		talkToLarryAgain.addDialogStep("Yes");

		usePlankOnFirmSnow = new ObjectStep(this, ObjectID.PENG_OBSERVER_CABIN_MULTILOC, new WorldPoint(2666, 3991, 1), "Use an oak plank on the firm snow patch.", oakPlankHighlight);
		usePlankOnFirmSnow.addIcon(ItemID.PLANK_OAK);

		useSpadeOnBirdHide = new ObjectStep(this, ObjectID.PENG_OBSERVER_CABIN_MULTILOC, new WorldPoint(2666, 3991, 1), "Use a spade on the bird hide to cover it in snow.", spadeHighlight);
		useSpadeOnBirdHide.addIcon(ItemID.SPADE);

		learnPenguinEmotes = new NpcStep(this, NpcID.PENG_LARRY_ICE, new WorldPoint(2670,3988,1), "Talk to Larry on the iceberg to enter the bird hide.");


		talkToLarryAfterEmotes = new NpcStep(this, NpcID.PENG_LARRY_ICE, new WorldPoint(2670,3988,1), "Talk to Larry again.");
		talkToLarryAfterEmotes.addDialogStep("That's crazy!");

		returnToRellekka = new ObjectStep(this, ObjectID.PENG_ROW_BOAT_CLICKZONE, "Take the boat back to Rellekka, or right-click Travel on Larry.");
		// The boat is a clickzone object that can't be outlined
		((ObjectStep) returnToRellekka).setForceClickboxHighlight(true);
		returnToRellekka.addDialogStep("Yes");

		talkToLarryInRellekka = new NpcStep(this, NpcID.PENG_LARRY_RELL, new WorldPoint(2707,3732,0), "Talk to Larry in Rellekka.");

		enterPoh = new DetailedQuestStep(this, "Travel to your POH or another POH with a Crafting table 3 or 4.", clockworkOrSteelBar, plank, silk);

		makeClockwork = new ObjectStep(this, ObjectID.POH_CLOCKMAKING_3, "Craft a steel bar into a clockwork at a crafting table 3.", steelBar);
		makeClockwork.addDialogStep("Clockwork mechanism");
		((ObjectStep) makeClockwork).addAlternateObjects(ObjectID.POH_CLOCKMAKING_4);

		makePenguin = new ObjectStep(this, ObjectID.POH_CLOCKMAKING_3, "Craft a clockwork penguin at a crafting table 3 or 4.", clockwork, plank, silk);
		makePenguin.addDialogStep("Clockwork toy");
		makePenguin.addDialogStep("Clockwork penguin");
		((ObjectStep) makePenguin).addAlternateObjects(ObjectID.POH_CLOCKMAKING_4);

		bringSuitToLarry = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(2597, 3266, 0), "Talk to Larry back in the Ardougne Zoo.");
		bringSuitToLarry.addDialogStep("Yes, I have it.");
		bringSuitToLarry.addDialogStep("Yes");

		talkToLarryOnIcebergWithSuit = new NpcStep(this, NpcID.PENG_LARRY_ICE, new WorldPoint(2670,3988,1), "Talk to Larry on the iceberg.");
		talkToLarryOnIcebergWithSuit.addDialogSteps("It looks like a warning message to keep us away.", "Yes");

		readMissionReport = new DetailedQuestStep(this, "Read the mission report.", missionReportHighlight);

		tuxedoTime = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(2597, 3266, 0), "Unequip cape and weapons and right-click Tuxedo-time Larry at the Ardougne Zoo.");
		tuxedoTime.addDialogStep("Yes");

		enterPenguinPen = new ObjectStep(this, ObjectID.PENG_ARDOUGNE_ENCLOSURE_DOOR, new WorldPoint(2594, 3266, 0), "Enter the penguin pen.");

		talkToZooPenguin = new NpcStep(this, NpcID.PENG_ZOO, new WorldPoint(2596, 3270, 0), "Talk to the zoo penguin.");

		emoteAtPenguin = new PuzzleWrapperStep(this, new PenguinEmote(this), "Perform the correct series of emotes to the penguin.");
		talkToZooPenguin.addSubSteps(emoteAtPenguin);

		leavePenguinPen = new ObjectStep(this, ObjectID.PENG_ARDOUGNE_ENCLOSURE_DOOR, new WorldPoint(2594, 3266, 0), "Leave the penguin pen.");
		exitSuit = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(2597, 3266, 0), "Talk to Larry to exit the penguin suit.");

		tuxedoTimeLumbridge = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Tuxedo-time Larry in the Lumbridge sheep farm.");

		talkToThing = new NpcStep(this, NpcID.SHEEP_SHEARER_THE_THING,new WorldPoint(3201, 3266, 0), "Talk to the penguins disguised as a sheep in the Lumbridge sheep farm. You will need to use the same 3 emotes as the penguin from the bird hide cutscene.");

		emoteAtPenguinInLumbridge = new PuzzleWrapperStep(this, new PenguinEmote(this), "Perform the correct series of emotes to the penguin.");
		talkToThing.addSubSteps(emoteAtPenguinInLumbridge);

		exitSuitBeforeZoo = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Talk to Larry to leave the penguin suit.");

		travelToZoo = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Go back to the Ardougne Zoo. Larry in the Lumbridge sheep farm " +
			"can teleport you there.", rawCodOrCharos);
		travelToZoo.addDialogStep("Yes");

		tuxedoTimeForPhrase = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(2597, 3266, 0), "Unequip your cape and weapons and right-click Tuxedo-time on Larry.", rawCodOrCharos);
		tuxedoTimeForPhrase.addDialogStep("Yes");

		enterPenguinPenForPhrase = new ObjectStep(this, ObjectID.PENG_ARDOUGNE_ENCLOSURE_DOOR, new WorldPoint(2594, 3266, 0), "Enter the penguin pen.", rawCodOrCharos);

		returnToZooPenguin = new NpcStep(this, NpcID.PENG_ZOO, new WorldPoint(2596, 3270, 0), "Ask the zoo penguin for the secret phrase. " +
			"Have a raw cod in your inventory or wear the Ring of Charos (a).", rawCodOrCharos);
		returnToZooPenguin.addDialogSteps(
			"I need that phrase!", "The penguins in Lumbridge refuse to talk to me.",
			"I must have left the outpost before they gave out the phrase.", "Uh, I forgot what the phrase was.", "Sure!");
		returnToZooPenguin.addSubSteps(exitSuitBeforeZoo, travelToZoo, tuxedoTimeForPhrase, enterPenguinPenForPhrase);

		exitSuitAtZoo = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(2597, 3266, 0), "Talk to Larry to leave the penguin suit.");

		tuxedoTimeLumbridgeForPhrase = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Go back to the Lumbridge sheep farm " +
			"and Tuxedo-time Larry. Larry won't teleport you there this time.", clockworkSuit);

		returnToThing = new NpcStep(this, NpcID.SHEEP_SHEARER_THE_THING, new WorldPoint(3201, 3266, 0), "Speak to the sheep-penguins again in the Lumbridge sheep farm.", clockworkSuit);
		leavePenguinPenAfterPhrase = new ObjectStep(this, ObjectID.PENG_ARDOUGNE_ENCLOSURE_DOOR, new WorldPoint(2594, 3266, 0), "Leave the penguin pen.");
		returnToThing.addSubSteps(leavePenguinPenAfterPhrase, exitSuitAtZoo, tuxedoTimeLumbridgeForPhrase);

		exitSuitForFred = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Talk to Larry to leave the penguin suit.");

		fredTheFarmer = new NpcStep(this, NpcID.FRED_THE_FARMER, new WorldPoint(3189, 3273, 0), "Talk to Fred the Farmer without the penguin suit.");
		fredTheFarmer.addDialogStep("I need to talk to you about penguins.");
		fredTheFarmer.addDialogStep("Bully Fred");
		fredTheFarmer.addSubSteps(exitSuitForFred);

		stealCowbell = new ObjectStep(this, ObjectID.FAT_COW, new WorldPoint(3172, 3318, 0), "Steal a cowbell from a dairy cow north of the sheep farm. " +
			"You'll need it later in the quest.");

		tuxedoTimeForOutpost = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Tuxedo-time Larry in the Lumbridge sheep farm.", clockworkSuit);

		askThingAboutOutpost = new NpcStep(this, NpcID.SHEEP_SHEARER_THE_THING, new WorldPoint(3201, 3266, 0), "Speak to the sheep-penguins once again in the Lumbridge sheep farm to learn about the outpost.", clockworkSuit);
		askThingAboutOutpost.addDialogStep("The Farmer is harmless.");
		askThingAboutOutpost.addSubSteps(tuxedoTimeForOutpost);

		tellLarryAboutOutpost = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Tell Larry about the outpost and travel back to the iceberg.", swampTar, feathers, lumbridgeMissionReport);
		tellLarryAboutOutpost.addDialogStep("Yes");
		exitSuitBeforeIceberg = new NpcStep(this, NpcID.PENG_LARRY_ZOO, new WorldPoint(3212, 3263, 0), "Talk to Larry to leave the penguin suit.");
		tellLarryAboutOutpost.addSubSteps(exitSuitBeforeIceberg);

		tuxedoTimeForKgp = new NpcStep(this, NpcID.PENG_LARRY_ICE, new WorldPoint(2670, 3988, 1), "Tuxedo-time Larry on the iceberg.", clockworkSuit);

		kgpAgent = new NpcStep(this, NpcID.PENG_KGP, new WorldPoint(2639, 4008, 1), "Talk to the KGP Agent on the north west portion of the iceberg.");

		emoteAtPenguinOutpost = new PuzzleWrapperStep(this, new PenguinEmote(this), "Perform the correct series of emotes to the KGP Agent.");
		kgpAgent.addSubSteps(tuxedoTimeForKgp, emoteAtPenguinOutpost);

		noodle1 = new NpcStep(this, NpcID.PENG_NOODLE, new WorldPoint(2644,4008,1),"Talk to Noodle.");

		noodle2 = new NpcStep(this, NpcID.PENG_NOODLE,new WorldPoint(2644,4008,1), "Give Noodle the swamp tar and feathers to get an ID card and a mission report. " +
			"Have a free inventory slot, or you won't get the mission report.", swampTar, feathers);
		noodle2.addDialogStep("Yeah, I got it.");

		kgpAgent2 = new NpcStep(this, NpcID.PENG_KGP, new WorldPoint(2639, 4008, 1), "Talk to the KGP Agent again.", kgpId);
		enterAvalanche = new ObjectStep(this, ObjectID.PENG_AVAL_L, new WorldPoint(2638,4011,1),"Enter the avalanche.");
		enterAvalanche2 = new ObjectStep(this, ObjectID.PENG_AVAL_L, new WorldPoint(2638,4011,1),"Enter the avalanche as a penguin.", clockworkSuit.equipped());
		enterAvalanche3 = new ObjectStep(this, ObjectID.PENG_AVAL_L, new WorldPoint(2638,4011,1),"Enter the avalanche as a penguin.", clockworkSuit.equipped());

		tuxedoTimeForDebrief = new NpcStep(this, NpcID.PENG_LARRY_ICE, new WorldPoint(2670, 3988, 1), "Tuxedo-time Larry on the iceberg.", clockworkSuit);
		enterAvalanche.addSubSteps(tuxedoTimeForDebrief);
		tuxedoTimeForPingPong = new NpcStep(this, NpcID.PENG_LARRY_ICE, new WorldPoint(2670, 3988, 1), "Tuxedo-time Larry on the iceberg.", clockworkSuit);
		tuxedoTimeForBand = new NpcStep(this, NpcID.PENG_LARRY_ICE, new WorldPoint(2670, 3988, 1), "Tuxedo-time Larry on the iceberg.", clockworkSuit);

		kgpAgentInAvalanche = new NpcStep(this, NpcID.PENG_KGP, new WorldPoint(2647, 10384, 0), "Talk to the KGP Agent in the first room to the west of the entrance.");
		((NpcStep) kgpAgentInAvalanche).setMaxRoamRange(12);
		enterAgilityCourse = new ObjectStep(this, ObjectID.PENG_BASE_DOUBLE_DOOR_MID_AGILITY, new WorldPoint(2633, 10404, 0), "Enter the door to the west of the KGP Agent to begin the agility course.");

		agilityCourse = new DetailedQuestStep(this, "Complete the agility course.");
		agilityEnterWater = new TileStep(this, new WorldPoint(2636, 4054, 1), "Walk up to the start of the agility course.");
		agilityExitWater = new ObjectStep(this, ObjectID.PENG_AGILITY_CRUSHCOURSE_STEPSTONE01, new WorldPoint(2630, 4057, 0), "Avoid the ice and exit the water.");
		agilityJumpStones = new TileStep(this, new WorldPoint(2635, 4065, 1), "Jump across the stepping stones.");
		agilityTreadSoftly = new TileStep(this, new WorldPoint(2663, 4082, 1), "Tread-softly across the icicles.");
		agilityCrossIce = new TileStep(this, new WorldPoint(2664, 4068, 1), "Cross ice to get up the hill.");
		agilityDone = new NpcStep(this, NpcID.PENG_AGILITY_INSTRUCTOR, "Talk to the Agility Instructor.");
		agilityCourse.addSubSteps(enterAgilityCourse, agilityEnterWater, agilityExitWater, agilityJumpStones, agilityTreadSoftly, agilityCrossIce, agilityDone);

		removePenguinSuitAfterAgility = new DetailedQuestStep(this, "Remove the penguin suit to get thrown out of the outpost next to Larry.");
		tellLarryAboutArmy = new NpcStep(this, NpcID.PENG_LARRY_ICE,  new WorldPoint(2670,3988,1), "Tell Larry about the penguin army.");
		tellLarryAboutArmy.addSubSteps(removePenguinSuitAfterAgility);

		kgpBeforePingPong = new NpcStep(this, NpcID.PENG_KGP, new WorldPoint(2655, 10408, 0), "Re-enter the outpost and talk to the KGP agent north of the entrance.");
		((NpcStep) kgpBeforePingPong).setMaxRoamRange(2);

		pingPong1 = new NpcStep(this, NpcID.PENG_PING, new WorldPoint(2668,10396,0), "Talk to Ping or Pong in the room to the east.");
		((NpcStep) pingPong1).addAlternateNpcs(NpcID.PENG_PONG);
		pingPong1.addSubSteps(tuxedoTimeForPingPong, enterAvalanche2);

		removePenguinSuitForBongos = new DetailedQuestStep(this, "Remove the penguin suit.");

		makeBongos = new DetailedQuestStep(this, "Use the mahogany plank on the leather to make bongos.", mahoganyPlankHighlight, leatherHighlight);

		stealCowbellForBand = new ObjectStep(this, ObjectID.FAT_COW, "Steal a cowbell from a dairy cow. " +
			"The closest ones are in south-east Rellekka and in Zanaris.");
		((ObjectStep) stealCowbellForBand).addAlternateObjects(ObjectID.FAIRY_FAT_COW);
		makeBongos.addSubSteps(removePenguinSuitForBongos, stealCowbellForBand);

		pingPong2 = new NpcStep(this, NpcID.PENG_PING, new WorldPoint(2668,10396,0), "Return to Ping or Pong to give them the bongos and cowbells.", bongos, cowbell);
		((NpcStep) pingPong2).addAlternateNpcs(NpcID.PENG_PONG);
		pingPong2.addDialogStep("Yes.");
		pingPong3 = new NpcStep(this, NpcID.PENG_PING, new WorldPoint(2668,10396,0), "Return to Ping or Pong.");
		((NpcStep) pingPong3).addAlternateNpcs(NpcID.PENG_PONG);
		pingPong3.addDialogStep("Yes.");
		pingPong2.addSubSteps(tuxedoTimeForBand, enterAvalanche3, pingPong3);

		openControlDoor = new ObjectStep(this, ObjectID.PENG_BASE_BOOTH_FRONT, "Open the control room doors via the control panel.");

		enterWarRoom = new ObjectStep(this, ObjectID.PENG_BASE_DOOR, new WorldPoint(2671, 10418, 0), "Enter the war room and walk a few steps in to be captured.");

		killIcelords = new NpcStep(this, NpcID.PENG_ICELORD_WARRIOR01, new WorldPoint(2647, 10425, 0), "Kill icelords until you are able to leave through the door to the west. May take up to 3 kills, " +
			"and each kill gives 40 Attack experience.", true);
		((NpcStep) killIcelords).addAlternateNpcs(NpcID.PENG_ICELORD_WARRIOR02, NpcID.PENG_ICELORD_WARRIOR03, NpcID.PENG_ICELORD_WARRIOR04);
		exitIcelordPen = new ObjectStep(this, ObjectID.PENG_ICELORD_PEN_DOOR, new WorldPoint(2639, 10424, 0), "Leave through the door to the west.");
		killIcelords.addSubSteps(exitIcelordPen);

		useChasm = new ObjectStep(this, ObjectID.PENG_BASE_CHASM, new WorldPoint(2657, 10423, 0), "Use the chasm to exit the cave.");

		tellLarryPlans = new NpcStep(this, NpcID.PENG_LARRY_ICE,  new WorldPoint(2670,3988,1), "Return to Larry to finish the quest.");
	}

	@Override
	public List<ItemRequirement> getItemRequirements()
	{
		return Arrays.asList(oakPlanks, steelNails, hammer, spade, clockworkOrSteelBar, plank, silk, rawCodOrCharos, swampTar, feathers, mahoganyPlank, leather);
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		ArrayList<ItemRequirement> reqs = new ArrayList<>();
		reqs.add(teleportArdougne);
		reqs.add(teleportHouse);
		reqs.add(teleportLumbridge2);
		reqs.add(combatGear);
		return reqs;
	}

	@Override
	public List<String> getCombatRequirements()
	{
		ArrayList<String> reqs = new ArrayList<>();
		reqs.add("1-3 Icelords (level 51)");
		return reqs;
	}

	@Override
	public QuestPointReward getQuestPointReward()
	{
		return new QuestPointReward(1);
	}

	@Override
	public List<ExperienceReward> getExperienceRewards()
	{
		return Arrays.asList(
				new ExperienceReward(Skill.CRAFTING, 2000),
				new ExperienceReward(Skill.AGILITY, 5000),
				new ExperienceReward(Skill.CONSTRUCTION, 1500),
				new ExperienceReward(Skill.ATTACK, 40));
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return Arrays.asList(
				new UnlockReward("Ability to create Penguin Suits"),
				new UnlockReward("Ability to use the Penguin Agility Course"),
				new UnlockReward("Ability to make Bongo Drums"));
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		List<PanelDetails> allSteps = new ArrayList<>();

		allSteps.add(new PanelDetails("Larry's Story", Arrays.asList(talkToLarry, talkToLarryAgain), oakPlanks, steelNails, hammer, spade));
		allSteps.add(new PanelDetails("Penguin Stake-out", Arrays.asList(usePlankOnFirmSnow, useSpadeOnBirdHide, learnPenguinEmotes, talkToLarryAfterEmotes, returnToRellekka), oakPlanks, steelNails, hammer, spade));
		allSteps.add(new PanelDetails("A Clockwork Penguin", Arrays.asList(talkToLarryInRellekka, enterPoh, makeClockwork, makePenguin, bringSuitToLarry, talkToLarryOnIcebergWithSuit), plank, clockworkOrSteelBar, silk));
		allSteps.add(new PanelDetails("Ardougne Mission Report", Arrays.asList(tuxedoTime, enterPenguinPen, talkToZooPenguin, leavePenguinPen, exitSuit), clockworkSuit));
		allSteps.add(new PanelDetails("Lumbridge Mission Report", Arrays.asList(tuxedoTimeLumbridge, talkToThing, returnToZooPenguin, returnToThing, fredTheFarmer, stealCowbell, askThingAboutOutpost), clockworkSuit, rawCodOrCharos, feathers, swampTar, mahoganyPlank, leather, combatGear));
		allSteps.add(new PanelDetails("Penguin Outpost", Arrays.asList(tellLarryAboutOutpost, kgpAgent, noodle1, noodle2, kgpAgent2, enterAvalanche), clockworkSuit, feathers, swampTar, mahoganyPlank, leather, combatGear));
		allSteps.add(new PanelDetails("Briefing and Agility", Arrays.asList(kgpAgentInAvalanche, agilityCourse, tellLarryAboutArmy), clockworkSuit, mahoganyPlank, leather, combatGear));
		allSteps.add(new PanelDetails("Musical Penguins", Arrays.asList(pingPong1, makeBongos, pingPong2), clockworkSuit, mahoganyPlank, leather,
				combatGear));
		allSteps.add(new PanelDetails("The War Room", Arrays.asList(openControlDoor, enterWarRoom, killIcelords, useChasm, tellLarryPlans), clockworkSuit, combatGear));

		return allSteps;
	}

	@Override
	public List<Requirement> getGeneralRequirements()
	{
		ArrayList<Requirement> req = new ArrayList<>();
		req.add(new SkillRequirement(Skill.HUNTER, 10));
		req.add(new SkillRequirement(Skill.AGILITY, 30));
		req.add(new SkillRequirement(Skill.CRAFTING, 30));
		req.add(new SkillRequirement(Skill.CONSTRUCTION, 34));
		req.add(new SkillRequirement(Skill.THIEVING, 15));
		req.add(new ItemRequirement("Access to a Crafting Table 3", -1, -1));
		return req;
	}
}
