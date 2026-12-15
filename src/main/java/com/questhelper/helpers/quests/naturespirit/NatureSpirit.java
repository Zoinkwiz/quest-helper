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
package com.questhelper.helpers.quests.naturespirit;

import com.questhelper.bank.banktab.BankSlotIcons;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.ChatMessageRequirement;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.Conditions;
import com.questhelper.requirements.conditional.NpcCondition;
import com.questhelper.requirements.item.ItemOnTileRequirement;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.player.PrayerPointRequirement;
import com.questhelper.requirements.quest.QuestRequirement;
import com.questhelper.requirements.util.LogicType;
import com.questhelper.requirements.widget.WidgetTextRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import com.questhelper.rewards.ExperienceReward;
import com.questhelper.rewards.QuestPointReward;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.NpcStep;
import com.questhelper.steps.ObjectStep;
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

public class NatureSpirit extends BasicQuestHelper
{
	// Required items
	ItemRequirement ghostspeak;
	ItemRequirement silverSickle;

	// Recommended items
	ItemRequirement combatGear;
	ItemRequirement salveTele;

	// Mid-quest requirements
	ItemRequirement washingBowl;
	ItemRequirement mirror;
	ItemRequirement journal;
	ItemRequirement druidicSpell;
	ItemRequirement druidPouch;
	ItemRequirement blessedSickle;
	ItemRequirement spellCard;
	ItemRequirement mirrorHighlighted;
	ItemRequirement journalHighlighted;
	ItemRequirement mushroom;
	ItemRequirement mushroomHighlighted;
	ItemRequirement druidPouchFull;

	// Zones
	Zone underground;
	Zone orangeStone;
	Zone grotto;

	// Miscellaneous requirements
	ZoneRequirement inUnderground;
	NpcCondition fillimanNearby;
	ItemOnTileRequirement mirrorNearby;
	Conditions usedMushroom;
	ZoneRequirement onOrange;
	Conditions usedCard;
	ZoneRequirement inGrotto;
	NpcCondition natureSpiritNearby;
	NpcCondition ghastNearby;
	PrayerPointRequirement prayerPoints;

	// Steps
	ObjectStep goDownToDrezel;
	NpcStep talkToDrezel;
	ObjectStep leaveDrezel;
	ObjectStep enterSwamp;
	ObjectStep tryToEnterGrotto;
	NpcStep talkToFilliman;
	DetailedQuestStep takeWashingBowl;
	DetailedQuestStep takeMirror;
	NpcStep useMirrorOnFilliman;
	ObjectStep searchGrotto;
	NpcStep useJournalOnFilliman;
	ObjectStep goBackDownToDrezel;
	NpcStep talkToDrezelForBlessing;
	DetailedQuestStep castSpellAndGetMushroom;
	ObjectStep useMushroom;
	ObjectStep useSpellCard;
	DetailedQuestStep standOnOrange;
	NpcStep tellFillimanToCast;
	ObjectStep enterGrotto;
	ObjectStep searchAltar;
	NpcStep blessSickle;
	DetailedQuestStep fillPouches;
	ObjectStep leaveGrottoForFungi, bloomAtTwoLogs, bloomAtThreeLogs;
	DetailedQuestStep fillPouchWithFungi, restorePrayerForBloom;
	ItemRequirement threeFungi;
	PrayerPointRequirement lowPrayer;
	NpcStep killGhasts;
	NpcStep killGhast;
	ObjectStep enterGrottoAgain;
	ObjectStep touchAltarAgain;
	NpcStep talkToNatureSpiritToFinish;
	ObjectStep spawnFillimanForRitual;
	NpcStep talkToFillimanInGrotto;

	@Override
	protected void setupZones()
	{
		underground = new Zone(new WorldPoint(3402, 9880, 0), new WorldPoint(3443, 9907, 0));
		orangeStone = new Zone(new WorldPoint(3440, 3335, 0), new WorldPoint(3440, 3335, 0));
		grotto = new Zone(new WorldPoint(3435, 9733, 0), new WorldPoint(3448, 9746, 0));
	}

	@Override
	protected void setupRequirements()
	{
		ghostspeak = new ItemRequirement("Ghostspeak amulet", ItemID.AMULET_OF_GHOSTSPEAK, 1, true).isNotConsumed();
		silverSickle = new ItemRequirement("Silver sickle", ItemID.SILVER_SICKLE);
		washingBowl = new ItemRequirement("Washing bowl", ItemID.BOWL_EMPTY_FILLIMAN);
		mirror = new ItemRequirement("Mirror", ItemID.MIRROR);
		mirrorHighlighted = new ItemRequirement("Mirror", ItemID.MIRROR);
		mirrorHighlighted.setHighlightInInventory(true);
		journal = new ItemRequirement("Journal", ItemID.FILLIMAN_JOURNAL);
		journalHighlighted = new ItemRequirement("Journal", ItemID.FILLIMAN_JOURNAL);
		journalHighlighted.setHighlightInInventory(true);
		druidicSpell = new ItemRequirement("Druidic spell", ItemID.BLOOM_SPELL);
		druidicSpell.setTooltip("You can get another from Filliman");
		druidPouch = new ItemRequirement("Druidic pouch", ItemID.DRUID_POUCH_EMPTY);
		druidPouch.setTooltip("You can get one from inside the Grotto");
		druidPouchFull = new ItemRequirement("Druidic pouch", ItemID.DRUID_POUCH);
		blessedSickle = new ItemRequirement("Silver sickle (b)", ItemID.SILVER_SICKLE_BLESSED);
		blessedSickle.setTooltip("You can bless another silver sickle with the nature spirit");
		spellCard = new ItemRequirement("A used spell or druidic spell", ItemID.USED_BLOOM_SPELL);
		spellCard.addAlternates(ItemID.BLOOM_SPELL);
		spellCard.setTooltip("You can get another spell from Filliman");
		mushroom = new ItemRequirement("Mort myre fungus", ItemID.MORTMYREMUSHROOM);
		mushroomHighlighted = mushroom.highlighted();
		salveTele = new ItemRequirement("Salve Graveyard Teleports", ItemID.TELETAB_SALVE, 2);
		combatGear = new ItemRequirement("Combat gear to kill the ghasts", -1, -1).isNotConsumed();
		combatGear.setDisplayItemId(BankSlotIcons.getCombatGear());
		inUnderground = new ZoneRequirement(underground);
		onOrange = new ZoneRequirement(orangeStone);
		inGrotto = new ZoneRequirement(grotto);
		fillimanNearby = new NpcCondition(NpcID.FILLIMAN_TARLOCK_SPIRIT);
		natureSpiritNearby = new NpcCondition(NpcID.FILLIMAN_TARLOCK_NS);
		mirrorNearby = new ItemOnTileRequirement(mirror);
		usedMushroom = new Conditions(true, LogicType.OR, new ChatMessageRequirement("The stone seems to absorb the fungus."),
			new WidgetTextRequirement(229, 1, "nature symbol<br>scratched into it. This stone seems complete in some way."),
			new WidgetTextRequirement(InterfaceID.Questjournal.TEXTLAYER, true, "Mort Myre Fungi was absorbed"));
		usedCard = new Conditions(true, LogicType.OR, new ChatMessageRequirement("The stone seems to absorb the used spell scroll."),
			new ChatMessageRequirement("The stone seems to absorb the spell scroll."),
			new WidgetTextRequirement(229, 1, "spirit symbol<br>scratched into it. This stone seems to be complete"),
			new WidgetTextRequirement(InterfaceID.Questjournal.TEXTLAYER, true, "spell scroll was absorbed"));

		ghastNearby = new NpcCondition(NpcID.GHAST_VIS);

		prayerPoints = new PrayerPointRequirement(1);
	}

	public void setupSteps()
	{
		goDownToDrezel = new ObjectStep(this, ObjectID.TRAPDOOR, new WorldPoint(3405, 3507, 0), "Talk to Drezel under the Paterdomus Temple.");
		goDownToDrezel.addAlternateObjects(ObjectID.TRAPDOOR_OPEN);
		talkToDrezel = new NpcStep(this, NpcID.PRIESTPERILTRAPPEDMONK_VIS, new WorldPoint(3439, 9896, 0), "Talk to Drezel under the Paterdomus Temple.");
		talkToDrezel.addDialogSteps("Well, what is it, I may be able to help?", "Yes.");
		talkToDrezel.addSubSteps(goDownToDrezel);
		leaveDrezel = new ObjectStep(this, ObjectID.PIP_UNDERGROUND_WALL_SIDE_WITHPORTAL, new WorldPoint(3440, 9886, 0), "Enter the Mort Myre from the north gate.");
		enterSwamp = new ObjectStep(this, ObjectID.MORTMYRE_METALGATECLOSED_L, new WorldPoint(3444, 3458, 0), "Enter the Mort Myre from the north gate.", ghostspeak);
		enterSwamp.addSubSteps(leaveDrezel);
		tryToEnterGrotto = new ObjectStep(this, ObjectID.GROTTO_DOOR_DRUIDICSPIRIT, new WorldPoint(3440, 3337, 0), "Attempt to enter the Grotto in the south of Mort Myre.", ghostspeak);
		tryToEnterGrotto.addDialogStep("How long have you been a ghost?");
		talkToFilliman = new NpcStep(this, NpcID.FILLIMAN_TARLOCK_SPIRIT, new WorldPoint(3440, 3336, 0), "Talk to Filliman Tarlock.", ghostspeak);
		talkToFilliman.addDialogStep("How long have you been a ghost?");
		takeWashingBowl = new DetailedQuestStep(this, new WorldPoint(3437, 3337, 0), "Pick up the washing bowl.", washingBowl);
		takeMirror = new DetailedQuestStep(this, new WorldPoint(3437, 3337, 0), "Pick up the mirror.", mirror);
		useMirrorOnFilliman = new NpcStep(this, NpcID.FILLIMAN_TARLOCK_SPIRIT, new WorldPoint(3440, 3336, 0), "Use the mirror on Filliman Tarlock.", ghostspeak, mirrorHighlighted);
		useMirrorOnFilliman.addDialogStep("How long have you been a ghost?");
		useMirrorOnFilliman.addIcon(ItemID.MIRROR);
		searchGrotto = new ObjectStep(this, ObjectID.GROTTO_DRUIDICSPIRIT, new WorldPoint(3440, 3339, 0), "Right-click search the grotto tree.");
		useJournalOnFilliman = new NpcStep(this, NpcID.FILLIMAN_TARLOCK_SPIRIT, new WorldPoint(3440, 3336, 0), "Use the journal on Filliman Tarlock.", ghostspeak, journalHighlighted);
		useJournalOnFilliman.addIcon(ItemID.FILLIMAN_JOURNAL);
		useJournalOnFilliman.addDialogStep("How can I help?");
		goBackDownToDrezel = new ObjectStep(this, ObjectID.PIPEASTSIDETRAPDOOR, new WorldPoint(3422, 3485, 0), "Return to Drezel under the Paterdomus Temple to get blessed.");
		goBackDownToDrezel.addAlternateObjects(ObjectID.PIPEASTSIDETRAPDOOR_OPEN);
		talkToDrezelForBlessing = new NpcStep(this, NpcID.PRIESTPERILTRAPPEDMONK_VIS, new WorldPoint(3439, 9896, 0), "Return to Drezel under the Paterdomus Temple to get blessed.");
		talkToDrezelForBlessing.addSubSteps(goBackDownToDrezel);
		talkToDrezelForBlessing.addSubSteps(goBackDownToDrezel);
		castSpellAndGetMushroom = new ObjectStep(this, ObjectID.LOG_DRUIDICSPIRIT2, "Cast the druidic spell next to a rotten log in Mort Myre to grow a mushroom. Pick it. If you already have, open the quest journal to re-sync your state.", druidicSpell);
		castSpellAndGetMushroom.addDialogStep("Could I have another bloom scroll please?");
		useMushroom = new ObjectStep(this, ObjectID.STONEDISC_DS_NATURE, new WorldPoint(3439, 3336, 0), "Use the mushroom on the brown stone outside the grotto. If you already have, search it instead.", mushroomHighlighted);
		useMushroom.addIcon(ItemID.MORTMYREMUSHROOM);
		useSpellCard = new ObjectStep(this, ObjectID.STONEDISC_DS_SPIRIT, new WorldPoint(3441, 3336, 0), "Use the used spell on the gray stone outside the grotto. If you already have, search it instead.", spellCard);
		useSpellCard.addIcon(ItemID.USED_BLOOM_SPELL);
		standOnOrange = new DetailedQuestStep(this, new WorldPoint(3440, 3335, 0), "Stand on the orange stone outside the grotto.");
		tellFillimanToCast = new NpcStep(this, NpcID.FILLIMAN_TARLOCK_SPIRIT, new WorldPoint(3440, 3336, 0), "Tell Filliman Tarlock you're ready.", ghostspeak);
		tellFillimanToCast.addDialogStep("I think I've solved the puzzle!");
		spawnFillimanForRitual = new ObjectStep(this, ObjectID.GROTTO_DOOR_DRUIDICSPIRIT, new WorldPoint(3440, 3337, 0), "Attempt to enter the Grotto in the south of Mort Myre to spawn Filliman.", ghostspeak);
		spawnFillimanForRitual.addDialogStep("I think I've solved the puzzle!");
		tellFillimanToCast.addSubSteps(spawnFillimanForRitual);
		enterGrotto = new ObjectStep(this, ObjectID.GROTTO_DOOR_DRUIDICSPIRIT, new WorldPoint(3440, 3337, 0), "Enter the Grotto in the south of Mort Myre.", ghostspeak, silverSickle);

		searchAltar = new ObjectStep(this, ObjectID.DRUIDIC_SPIRIT_GROTTO, new WorldPoint(3442, 9741, 0), "Search the grotto inside.", ghostspeak);
		talkToFillimanInGrotto = new NpcStep(this, NpcID.FILLIMAN_TARLOCK_SPIRIT, new WorldPoint(3441, 9738, 0), "Talk to Filliman in the grotto to bless your sickle.", ghostspeak, silverSickle);
		blessSickle = new NpcStep(this, NpcID.FILLIMAN_TARLOCK_NS, new WorldPoint(3441, 9738, 0), "Talk to the Nature Spirit in the grotto to bless your sickle.", ghostspeak, silverSickle);
		fillPouches = new DetailedQuestStep(this,
			"Right-click 'bloom' the blessed sickle next to rotten logs for mort myre fungi. Use these to fill the druid pouch.", blessedSickle, prayerPoints
			, druidPouch);
		// Blooming costs prayer every cast, so stand where one cast grows fungi on as many logs as possible.
		leaveGrottoForFungi = new ObjectStep(this, 3525, new WorldPoint(3441, 9734, 0),
			"Leave the grotto to collect mort myre fungi from the rotten logs outside.", true);
		// (true: an object step otherwise only lights up the object on its exact tile.)
		leaveGrottoForFungi.setMaxObjectDistance(15);
		threeFungi = mushroom.quantity(3);
		lowPrayer = new PrayerPointRequirement(20);
		ItemRequirement sickleHighlighted = blessedSickle.highlighted();
		bloomAtTwoLogs = standSpotLogStep(new WorldPoint(3423, 3336, 0),
			"Stand on the marked tile between two rotten logs, right-click 'Bloom' the blessed sickle, then pick the"
				+ " fungi that grow. Each bloom costs prayer, so blooming next to two logs gets you more fungi for it."
				+ " You need 3 fungi to fill the druid pouch.", sickleHighlighted, prayerPoints, druidPouch);
		bloomAtThreeLogs = standSpotLogStep(new WorldPoint(3413, 3360, 0),
			"You're under 20 prayer, so use this spot next to three rotten logs to get the most fungi per bloom."
				+ " Right-click 'Bloom' the blessed sickle, then pick the fungi. You need 3 fungi to fill the druid pouch.",
			sickleHighlighted, prayerPoints, druidPouch);
		ItemRequirement pouchHighlighted = druidPouch.highlighted();
		fillPouchWithFungi = new DetailedQuestStep(this, "Use the mort myre fungi on the druid pouch to fill it.",
			mushroom.highlighted().quantity(3), pouchHighlighted);
		restorePrayerForBloom = new DetailedQuestStep(this, "You're out of prayer, and blooming the sickle needs it. Drink"
			+ " a prayer potion, or restore your prayer at an altar, then come back to the rotten logs.", blessedSickle);
		fillPouches.addSubSteps(leaveGrottoForFungi, bloomAtTwoLogs, bloomAtThreeLogs, fillPouchWithFungi, restorePrayerForBloom);
		// Steps that can be done anywhere still point at the grotto, so someone who's left the area (or hopped
		// away) can see where the quest is.
		WorldPoint grottoOutside = new WorldPoint(3440, 3339, 0);
		fillPouches.setWorldPoint(grottoOutside);
		fillPouchWithFungi.setWorldPoint(grottoOutside);
		restorePrayerForBloom.setWorldPoint(grottoOutside);

		killGhasts = new NpcStep(this, NpcID.GHAST_INVIS, "Use the filled druid pouch on a ghast to make it attackable and kill it. You'll need to kill 3.", druidPouchFull);
		killGhast = new NpcStep(this, NpcID.GHAST_VIS, "Kill the ghast.", druidPouchFull);
		killGhasts.addSubSteps(killGhast);
		// Ghasts roam all of Mort Myre: point at the grotto, but don't limit which ghasts get highlighted to near it.
		killGhasts.setWorldPoint(new WorldPoint(3440, 3339, 0));
		killGhasts.setMaxRoamRange(1000);
		enterGrottoAgain = new ObjectStep(this, ObjectID.GROTTO_DOOR_DRUIDICSPIRIT, new WorldPoint(3440, 3337, 0), "Enter the Grotto in the south of Mort Myre.", ghostspeak);
		touchAltarAgain = new ObjectStep(this, ObjectID.DRUIDIC_SPIRIT_GROTTO, new WorldPoint(3442, 9741, 0), "Search the grotto inside.", ghostspeak);
		talkToNatureSpiritToFinish = new NpcStep(this, NpcID.FILLIMAN_TARLOCK_NS, new WorldPoint(3441, 9738, 0), "Talk to the Nature Spirit in the grotto to finish the quest!", ghostspeak);
		talkToNatureSpiritToFinish.addSubSteps(touchAltarAgain);
	}

	/**
	 * A "stand here and bloom" step: the rotten logs right next to the spot are highlighted, but the arrows point at
	 * the tile to stand on rather than at the nearest log.
	 */
	private ObjectStep standSpotLogStep(WorldPoint spot, String text, com.questhelper.requirements.Requirement... reqs)
	{
		ObjectStep step = new ObjectStep(this, 3508, spot, text, true, reqs)
		{
			@Override
			public void renderArrow(java.awt.Graphics2D graphics)
			{
				if (!getQuestHelper().getConfig().showMiniMapArrow() || definedPoint == null)
				{
					return;
				}
				for (net.runelite.api.coords.LocalPoint lp : definedPoint.resolveLocalPoints(client))
				{
					java.awt.Polygon poly = net.runelite.api.Perspective.getCanvasTilePoly(client, lp, 30);
					if (poly == null)
					{
						return;
					}
					java.awt.Rectangle b = poly.getBounds();
					com.questhelper.steps.overlay.DirectionArrow.drawWorldArrow(graphics,
						getQuestHelper().getConfig().targetOverlayColor(), b.x + b.width / 2, b.y + b.height / 2);
				}
			}

			@Override
			public void renderMinimapArrow(java.awt.Graphics2D graphics)
			{
				if (!getQuestHelper().getConfig().showMiniMapArrow() || definedPoint == null)
				{
					return;
				}
				com.questhelper.steps.overlay.DirectionArrow.renderMinimapArrow(graphics, client, definedPoint,
					getQuestHelper().getConfig().targetOverlayColor());
			}
		};
		// Only the logs touching the spot (one blooming reaches those).
		step.setMaxObjectDistance(2);
		step.addAlternateObjects(ObjectID.LOG_DRUIDICSPIRIT2);
		step.addTileMarkers(spot);
		return step;
	}

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupSteps();

		var steps = new HashMap<Integer, QuestStep>();

		var startQuest = new ConditionalStep(this, goDownToDrezel);
		startQuest.addStep(inUnderground, talkToDrezel);
		steps.put(0, startQuest);

		var goEnterSwamp = new ConditionalStep(this, enterSwamp);
		goEnterSwamp.addStep(inUnderground, leaveDrezel);
		steps.put(1, goEnterSwamp);
		steps.put(2, goEnterSwamp);
		steps.put(3, goEnterSwamp);
		steps.put(4, goEnterSwamp);
		steps.put(5, goEnterSwamp);

		var goTalkToFilliman = new ConditionalStep(this, tryToEnterGrotto);
		goTalkToFilliman.addStep(fillimanNearby, talkToFilliman);
		steps.put(10, goTalkToFilliman);
		steps.put(15, goTalkToFilliman);

		var showFillimanReflection = new ConditionalStep(this, takeWashingBowl);
		showFillimanReflection.addStep(new Conditions(mirror, fillimanNearby), useMirrorOnFilliman);
		showFillimanReflection.addStep(mirror, tryToEnterGrotto);
		showFillimanReflection.addStep(mirrorNearby, takeMirror);
		steps.put(20, showFillimanReflection);

		var goGetJournal = new ConditionalStep(this, searchGrotto);
		goGetJournal.addStep(new Conditions(journal, fillimanNearby), useJournalOnFilliman);
		goGetJournal.addStep(journal, tryToEnterGrotto);
		steps.put(25, goGetJournal);

		var goOfferHelp = new ConditionalStep(this, tryToEnterGrotto);
		goOfferHelp.addStep(fillimanNearby, useJournalOnFilliman);
		steps.put(30, goOfferHelp);

		var getBlessed = new ConditionalStep(this, goBackDownToDrezel);
		getBlessed.addStep(inUnderground, talkToDrezelForBlessing);
		steps.put(35, getBlessed);

		var performRitual = new ConditionalStep(this, castSpellAndGetMushroom);
		performRitual.addStep(new Conditions(usedMushroom, usedCard, fillimanNearby, onOrange), tellFillimanToCast);
		performRitual.addStep(new Conditions(usedMushroom, usedCard, fillimanNearby), standOnOrange);
		performRitual.addStep(new Conditions(usedMushroom, usedCard), spawnFillimanForRitual);
		performRitual.addStep(usedMushroom, useSpellCard);
		performRitual.addStep(mushroom, useMushroom);
		steps.put(40, performRitual);
		steps.put(45, performRitual);
		steps.put(50, performRitual);
		steps.put(55, performRitual);

		var goTalkInGrotto = new ConditionalStep(this, enterGrotto);
		goTalkInGrotto.addStep(new Conditions(inGrotto, fillimanNearby), talkToFillimanInGrotto);
		goTalkInGrotto.addStep(inGrotto, searchAltar);
		steps.put(60, goTalkInGrotto);

		var goBlessSickle = new ConditionalStep(this, enterGrotto);
		goBlessSickle.addStep(new Conditions(inGrotto, natureSpiritNearby), blessSickle);
		goBlessSickle.addStep(inGrotto, searchAltar);
		steps.put(65, goBlessSickle);
		steps.put(70, goBlessSickle);

		var goKillGhasts = new ConditionalStep(this, fillPouches);
		// TODO: Fix ghast changing form not counting towards becoming nearby
		goKillGhasts.addStep(ghastNearby, killGhast);
		goKillGhasts.addStep(druidPouchFull, killGhasts);
		goKillGhasts.addStep(inGrotto, leaveGrottoForFungi);
		goKillGhasts.addStep(threeFungi, fillPouchWithFungi);
		goKillGhasts.addStep(new Conditions(LogicType.NOR, prayerPoints), restorePrayerForBloom);
		goKillGhasts.addStep(new Conditions(LogicType.NOR, lowPrayer), bloomAtThreeLogs);
		goKillGhasts.addStep(blessedSickle, bloomAtTwoLogs);
		steps.put(75, goKillGhasts);
		steps.put(80, goKillGhasts);
		steps.put(85, goKillGhasts);
		steps.put(90, goKillGhasts);
		steps.put(95, goKillGhasts);
		steps.put(100, goKillGhasts);

		var finishOff = new ConditionalStep(this, enterGrottoAgain);
		finishOff.addStep(new Conditions(inGrotto, natureSpiritNearby), talkToNatureSpiritToFinish);
		finishOff.addStep(inGrotto, touchAltarAgain);
		steps.put(105, finishOff);

		return steps;
	}


	@Override
	public List<Requirement> getGeneralRequirements()
	{
		return List.of(
			new QuestRequirement(QuestHelperQuest.THE_RESTLESS_GHOST, QuestState.FINISHED),
			new QuestRequirement(QuestHelperQuest.PRIEST_IN_PERIL, QuestState.FINISHED)
		);
	}

	@Override
	public List<ItemRequirement> getItemRequirements()
	{
		return List.of(
			ghostspeak,
			silverSickle
		);
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		return List.of(
			salveTele,
			combatGear
		);
	}

	@Override
	public List<String> getCombatRequirements()
	{
		return List.of(
			"3 Ghasts (level 30)"
		);
	}

	@Override
	public List<String> getNotes()
	{
		return List.of(
			"Whilst in Mort Myre, the Ghasts will occasionally rot the food in your inventory."
		);
	}

	@Override
	public QuestPointReward getQuestPointReward()
	{
		return new QuestPointReward(2);
	}

	@Override
	public List<ExperienceReward> getExperienceRewards()
	{
		return List.of(
			new ExperienceReward(Skill.CRAFTING, 3000),
			new ExperienceReward(Skill.DEFENCE, 2000),
			new ExperienceReward(Skill.HITPOINTS, 2000)
		);
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return List.of(
			new UnlockReward("Access to Mort Myre Swamp"),
			new UnlockReward("Ability to fight Ghasts.")
		);
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		var sections = new ArrayList<PanelDetails>();

		sections.add(new PanelDetails("Start the quest", List.of(
			talkToDrezel,
			enterSwamp,
			tryToEnterGrotto,
			talkToFilliman,
			takeWashingBowl,
			takeMirror,
			useMirrorOnFilliman,
			searchGrotto,
			useJournalOnFilliman
		), List.of(
			ghostspeak,
			silverSickle,
			prayerPoints
		)));

		sections.add(new PanelDetails("Helping Filliman", List.of(
			talkToDrezelForBlessing,
			castSpellAndGetMushroom,
			useMushroom,
			useSpellCard,
			standOnOrange,
			tellFillimanToCast,
			enterGrotto,
			searchAltar,
			talkToFillimanInGrotto,
			blessSickle
		), List.of(
			ghostspeak,
			silverSickle
		)));

		sections.add(new PanelDetails("Killing Ghasts", List.of(
			fillPouches,
			killGhasts,
			enterGrottoAgain,
			talkToNatureSpiritToFinish
		), List.of(
			ghostspeak,
			blessedSickle,
			prayerPoints
		)));

		return sections;
	}
}
