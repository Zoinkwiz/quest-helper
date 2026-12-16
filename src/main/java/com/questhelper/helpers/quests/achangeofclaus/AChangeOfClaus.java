/*
 * Copyright (c) 2026, herrabanani69 <https://github.com/herrabanani69>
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
package com.questhelper.helpers.quests.achangeofclaus;

import com.questhelper.helpers.quests.deserttreasureii.ChestCodeStep;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.requirements.item.ItemRequirement;
import static com.questhelper.requirements.util.LogicHelper.not;
import com.questhelper.requirements.var.VarbitRequirement;
import com.questhelper.requirements.widget.WidgetPresenceRequirement;
import com.questhelper.steps.PuzzleWrapperStep;
import com.questhelper.rewards.ItemReward;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.NpcStep;
import com.questhelper.steps.ObjectStep;
import com.questhelper.steps.QuestStep;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;

/**
 * The 2026 Christmas event. IDs are raw numbers as they are newer than RuneLite's gameval lists.
 * Progress is varbit 17000: 0, 5 (started), 10 (decorations up), 15 (letter), 20 (presents taken),
 * 25 (presents delivered), 30 (after the cutscene), 32 (magic dust), 35 (minions gone), 40 (done).
 * <a href="https://oldschool.runescape.wiki/w/2026_Christmas_event">The OSRS wiki guide</a> was referenced for this guide.
 */
public class AChangeOfClaus extends BasicQuestHelper
{
	// NPCs (Anti-Santa is 17006 at the start and the end, 17007 in between)
	static final int[] ANTI_SANTA = {17006, 17007};
	static final int ROLAND = 17014;
	static final int FELIX = 17012;
	static final int MADELINE = 17013;
	static final int ICEFIEND = 17024;
	static final int SPIDER_MINION = 17022;
	static final int CRAB_MINION = 17020;

	// Objects
	static final int DECORATION_BOX_ANTI_SANTA = 63575;
	static final int DECORATION_BOX_2 = 63589;
	static final int DECORATION_BOX_3 = 63576;
	static final int DECORATION_BOX_4 = 63580;
	static final int BOX_OF_PRESENTS = 63943;
	// Each box has its own id, so the box steps look anywhere near their point (the points are approximate).

	// Items
	static final int LETTER_FROM_SANTA = 35080;
	static final int MAGIC_DUST = 35081;

	ItemRequirement letter;
	ItemRequirement presentForFelix;
	ItemRequirement presentForMadeline;
	ItemRequirement presentForRoland;
	ItemRequirement magicDust;
	ItemRequirement varrockTeleport;

	WidgetPresenceRequirement lockOpen;
	VarbitRequirement box1Done;
	VarbitRequirement box2Done;
	VarbitRequirement box3Done;
	VarbitRequirement felixDone;
	VarbitRequirement madelineDone;
	VarbitRequirement rolandDone;
	VarbitRequirement icefiendThere;
	VarbitRequirement spiderThere;
	VarbitRequirement crabThere;

	NpcStep talkToAntiSanta;
	ObjectStep decorateBox1;
	ObjectStep decorateBox2;
	ObjectStep decorateBox3;
	ObjectStep decorateBox4;
	ConditionalStep putUpDecorations;
	NpcStep talkToAntiSantaAfterDecorating;
	ObjectStep openBoxOfPresents;
	PuzzleWrapperStep solveLock;
	ConditionalStep openBox;
	NpcStep giveRoland;
	NpcStep giveFelix;
	NpcStep giveMadeline;
	ConditionalStep deliverPresents;
	NpcStep findAntiSanta;
	NpcStep talkToAntiSantaInSquare;
	NpcStep dustIcefiend;
	NpcStep dustSpider;
	NpcStep dustCrab;
	ConditionalStep sendMinionsHome;
	NpcStep finishWithAntiSanta;

	@Override
	protected void setupRequirements()
	{
		letter = new ItemRequirement("Letter from Santa", LETTER_FROM_SANTA);
		presentForRoland = new ItemRequirement("Christmas present (east)", 35079);
		presentForFelix = new ItemRequirement("Christmas present (south)", 35077);
		presentForMadeline = new ItemRequirement("Christmas present (south-west)", 35078);
		magicDust = new ItemRequirement("Magic dust", MAGIC_DUST);
		varrockTeleport = new ItemRequirement("Varrock teleport", ItemID.POH_TABLET_VARROCKTELEPORT);

		lockOpen = new WidgetPresenceRequirement(InterfaceID.CombinationLock.CONTENTS);
		box1Done = new VarbitRequirement(17005, 1);
		box2Done = new VarbitRequirement(17008, 1);
		box3Done = new VarbitRequirement(17006, 1);
		felixDone = new VarbitRequirement(17001, 1);
		madelineDone = new VarbitRequirement(17002, 1);
		rolandDone = new VarbitRequirement(17003, 1);
		icefiendThere = new VarbitRequirement(17009, 1);
		spiderThere = new VarbitRequirement(17010, 1);
		crabThere = new VarbitRequirement(17011, 1);
	}

	public void setupSteps()
	{
		talkToAntiSanta = new NpcStep(this, ANTI_SANTA, new WorldPoint(3214, 3436, 0),
			"Talk to Anti-Santa by the south gates of Varrock Castle.");

		decorateBox1 = new ObjectStep(this, DECORATION_BOX_ANTI_SANTA, new WorldPoint(3210, 3438, 0),
			"Set up the decorations from the box by Anti-Santa.", true);
		decorateBox1.setMaxObjectDistance(30);
		decorateBox2 = new ObjectStep(this, DECORATION_BOX_2, new WorldPoint(3213, 3419, 0),
			"Set up the decorations from the box by the General Store.", true);
		decorateBox2.setMaxObjectDistance(30);
		decorateBox3 = new ObjectStep(this, DECORATION_BOX_3, new WorldPoint(3224, 3416, 0),
			"Set up the decorations from the box next to Toby and the three cages.", true);
		decorateBox3.setMaxObjectDistance(30);
		decorateBox4 = new ObjectStep(this, DECORATION_BOX_4, new WorldPoint(3221, 3407, 0),
			"Set up the decorations from the box by the Blue Moon Inn.", true);
		decorateBox4.setMaxObjectDistance(30);
		putUpDecorations = new ConditionalStep(this, decorateBox4,
			"Set up the decorations from the four boxes around Varrock Square.");
		putUpDecorations.addStep(not(box1Done), decorateBox1);
		putUpDecorations.addStep(not(box2Done), decorateBox2);
		putUpDecorations.addStep(not(box3Done), decorateBox3);

		talkToAntiSantaAfterDecorating = new NpcStep(this, ANTI_SANTA, new WorldPoint(3219, 3422, 0),
			"Talk to Anti-Santa in Varrock Square. A letter from Santa will fall from the sky.");

		openBoxOfPresents = new ObjectStep(this, BOX_OF_PRESENTS, new WorldPoint(3236, 3432, 0),
			"Open the Box of Presents by the fountain next to Horvik's Armour Shop. The code is JOLLY.", true);
		openBoxOfPresents.setMaxObjectDistance(30);
		openBoxOfPresents.addTeleport(varrockTeleport);
		// Dial positions for J-O-L-L-Y (each dial has 10 letters and starts at 0)
		solveLock = new ChestCodeStep(this, "Box of Presents", "JOLLY", 10, 5, 6, 4, 3, 9)
			.puzzleWrapStepWithDefaultText("Enter the code JOLLY on the Box of Presents.");
		openBoxOfPresents.addSubSteps(solveLock);
		openBox = new ConditionalStep(this, openBoxOfPresents);
		openBox.addStep(lockOpen, solveLock);

		giveRoland = new NpcStep(this, ROLAND, new WorldPoint(3260, 3402, 0),
			"Give Roland his present. He's in east Varrock, in the building north of the Zamorakian temple.",
			presentForRoland);
		giveFelix = new NpcStep(this, FELIX, new WorldPoint(3220, 3386, 0),
			"Give Felix his present. He's in south Varrock, in the building south of the Blue Moon Inn.",
			presentForFelix);
		giveMadeline = new NpcStep(this, MADELINE, new WorldPoint(3185, 3408, 0),
			"Give Madeline her present. She's in south-west Varrock, next to the apothecary.",
			presentForMadeline);
		// West to east, so you finish near Anti-Santa in south-east Varrock (any order works)
		deliverPresents = new ConditionalStep(this, giveRoland,
			"Deliver the presents to the three children, in the houses with Wintumber trees.");
		deliverPresents.addStep(not(madelineDone), giveMadeline);
		deliverPresents.addStep(not(felixDone), giveFelix);

		findAntiSanta = new NpcStep(this, ANTI_SANTA, new WorldPoint(3238, 3411, 0),
			"Talk to Anti-Santa in south-east Varrock, east of the cages.");

		talkToAntiSantaInSquare = new NpcStep(this, ANTI_SANTA, new WorldPoint(3217, 3427, 0),
			"Talk to Anti-Santa in Varrock Square.");

		dustIcefiend = new NpcStep(this, ICEFIEND, new WorldPoint(3219, 3430, 0),
			"Use the magic dust on the Icefiend next to Anti-Santa.", magicDust.highlighted());
		dustIcefiend.addIcon(MAGIC_DUST);
		dustSpider = new NpcStep(this, SPIDER_MINION, new WorldPoint(3242, 3406, 0),
			"Use the magic dust on the Spider Minion west of Aubury's Rune Shop.", magicDust.highlighted());
		dustSpider.addIcon(MAGIC_DUST);
		dustCrab = new NpcStep(this, CRAB_MINION, new WorldPoint(3208, 3406, 0),
			"Use the magic dust on the Crab Minion on the road to the south entrance, south of Thessalia's.",
			magicDust.highlighted());
		dustCrab.addIcon(MAGIC_DUST);
		sendMinionsHome = new ConditionalStep(this, talkToAntiSantaInSquare,
			"Use the magic dust on Anti-Santa's three minions around Varrock.");
		sendMinionsHome.addStep(icefiendThere, dustIcefiend);
		sendMinionsHome.addStep(crabThere, dustCrab);
		sendMinionsHome.addStep(spiderThere, dustSpider);

		finishWithAntiSanta = new NpcStep(this, ANTI_SANTA, new WorldPoint(3214, 3436, 0),
			"Talk to Anti-Santa in Varrock Square to finish the event.");
	}

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupSteps();

		var steps = new HashMap<Integer, QuestStep>();
		steps.put(0, talkToAntiSanta);
		steps.put(5, putUpDecorations);
		steps.put(10, talkToAntiSantaAfterDecorating);
		steps.put(15, openBox);
		steps.put(20, deliverPresents);
		steps.put(25, findAntiSanta);
		steps.put(30, talkToAntiSantaInSquare);
		steps.put(32, sendMinionsHome);
		steps.put(35, finishWithAntiSanta);
		return steps;
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		return List.of(varrockTeleport);
	}

	@Override
	public List<ItemReward> getItemRewards()
	{
		return List.of(
			new ItemReward("Wrapping paper", 35084),
			new ItemReward("Pyjama top", 35092),
			new ItemReward("Pyjama bottoms", 35094)
		);
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return List.of(
			new UnlockReward("All previous Christmas event rewards, claimable from Diango in Draynor Village"),
			new UnlockReward("The Cosy Cabin wallkit for your player-owned house")
		);
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		var sections = new ArrayList<PanelDetails>();
		sections.add(new PanelDetails("Decorating Varrock", List.of(
			talkToAntiSanta,
			putUpDecorations,
			talkToAntiSantaAfterDecorating
		)));
		sections.add(new PanelDetails("Delivering presents", List.of(
			openBoxOfPresents,
			deliverPresents,
			findAntiSanta
		)));
		sections.add(new PanelDetails("Sending the minions home", List.of(
			talkToAntiSantaInSquare,
			sendMinionsHome,
			finishWithAntiSanta
		)));
		return sections;
	}
}
