/*
 * Copyright (c) 2026, maskarauder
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
package com.questhelper.helpers.quests.ashellofafriend;
import com.questhelper.bank.banktab.BankSlotIcons;
import com.questhelper.collections.ItemCollections;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.NpcCondition;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.item.TeleportItemRequirement;
import com.questhelper.requirements.player.CombatLevelRequirement;
import com.questhelper.requirements.player.FreeInventorySlotRequirement;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.quest.QuestRequirement;
import static com.questhelper.requirements.util.LogicHelper.and;
import static com.questhelper.requirements.util.LogicHelper.not;
import static com.questhelper.requirements.util.LogicHelper.or;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import com.questhelper.rewards.ExperienceReward;
import com.questhelper.rewards.ItemReward;
import com.questhelper.rewards.QuestPointReward;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.ItemStep;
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
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

public class AShellOfAFriend extends BasicQuestHelper
{
	// Initial Reqs
	QuestRequirement priestInPeril;
	QuestRequirement druidicRitual;
	SkillRequirement herbloreLevel;
	SkillRequirement constructionLevel;
	CombatLevelRequirement combatLevel;
	ItemRequirement axe;
	ItemRequirement combatGear;
	ItemRequirement food;
	TeleportItemRequirement hauntedWoodsTeleport;
	FreeInventorySlotRequirement fiveSlots, oneSlot;

	// Zones
	Zone islandZone;

	// Quest Reqs
	ZoneRequirement onIsland;
	ItemRequirement freshLeaves, fiveFreshLeaves;
	ItemRequirement dewCoveredBranch, fiveDewCoveredBranches;
	ItemRequirement restorativeDew, tenRestorativeDew;
	ItemRequirement fiveStrongSticks;
	Requirement canMakeTenDew;
	NpcCondition leechPresent;

	// Steps
	ObjectStep startTheQuest;
	ObjectStep leaveIslandFirstLeaves, leaveIslandBranches, leaveIslandStrongSticks, leaveIslandSecondLeaves;
	ObjectStep returnToIslandLeech, returnToIslandFeedSnail, returnToIslandHealSnail, returnToIslandNameSnail,
		returnToIslandBuildShelter, returnToIslandAfterShelter, returnToIslandGetSnelmed, returnToIslandKillSnelmLover;
	NpcStep talkToSnail, killLeech, feedSnail, healSnail, nameSnail, talkToSnailAfterShelter, killSnelmLover;
	ItemStep pickUpFirstLeaves, pickUpBranches, stripBranches, pickUpBronzeAxe, pickUpStrongSticks, pickUpSecondLeaves;
	ObjectStep buildShelter;

	@Override
	protected void setupZones()
	{
		islandZone = new Zone(new WorldPoint(3561, 3489, 0), new WorldPoint(3567, 3496, 0));
	}

	@Override
	protected void setupRequirements()
	{
		priestInPeril = new QuestRequirement(QuestHelperQuest.PRIEST_IN_PERIL, QuestState.FINISHED);
		druidicRitual = new QuestRequirement(QuestHelperQuest.DRUIDIC_RITUAL, QuestState.FINISHED);
		herbloreLevel = new SkillRequirement(Skill.HERBLORE, 16, false);
		constructionLevel = new SkillRequirement(Skill.CONSTRUCTION, 15, false);
		combatLevel = new CombatLevelRequirement(40);

		axe = new ItemRequirement("Any axe", ItemCollections.AXES).isNotConsumed();
		axe.canBeObtainedDuringQuest();

		combatGear = new ItemRequirement("Combat gear", -1, -1).isNotConsumed();
		combatGear.setDisplayItemId(BankSlotIcons.getCombatGear());

		food = new ItemRequirement("Food", -1, -1);
		food.setDisplayItemId(BankSlotIcons.getFood());

		hauntedWoodsTeleport = new TeleportItemRequirement("Haunted Woods teleport (Fairy ring ALQ)", ItemCollections.FAIRY_STAFF);
		hauntedWoodsTeleport.addAlternates(ItemID.ECTOPHIAL, ItemID.TELETAB_FENK);

		fiveSlots = new FreeInventorySlotRequirement(5);
		oneSlot = new FreeInventorySlotRequirement(1);

		onIsland = new ZoneRequirement(islandZone);

		freshLeaves = new ItemRequirement("Fresh leaves", ItemID.SNAILQUEST_FOOD);
		fiveFreshLeaves = freshLeaves.quantity(5);

		dewCoveredBranch = new ItemRequirement("Dew-covered branch", ItemID.SNAILQUEST_HEALING_BRANCH);
		fiveDewCoveredBranches = dewCoveredBranch.quantity(5);

		restorativeDew = new ItemRequirement("Restorative dew", ItemID.SNAILQUEST_HEALING_DEW);
		tenRestorativeDew = restorativeDew.quantity(10);

		fiveStrongSticks = new ItemRequirement("Strong sticks", ItemID.SNAILQUEST_SHELTER, 5);

		canMakeTenDew = or(
			fiveDewCoveredBranches,
			and(dewCoveredBranch.quantity(4), restorativeDew.quantity(2)),
			and(dewCoveredBranch.quantity(3), restorativeDew.quantity(4)),
			and(dewCoveredBranch.quantity(2), restorativeDew.quantity(6)),
			and(dewCoveredBranch.quantity(1), restorativeDew.quantity(8))
		);

		leechPresent = new NpcCondition(NpcID.SNAILQUEST_LEECH);
	}

	private ObjectStep leaveIslandStep()
	{
		return new ObjectStep(this,
			ObjectID.SNAILQUEST_STEPPING_STONE,
			new WorldPoint(3568, 3488, 0),
			"Cross the stepping stone to leave the island.");
	}

	private ObjectStep returnToIslandStep(Requirement... requirements)
	{
		return new ObjectStep(this,
			ObjectID.SNAILQUEST_STEPPING_STONE,
			new WorldPoint(3568, 3488, 0),
			"Cross the stepping stone to return to the island.",
			requirements);
	}

	public void setupSteps()
	{
		startTheQuest = new ObjectStep(this,
			ObjectID.SNAILQUEST_STEPPING_STONE,
			new WorldPoint(3568, 3488, 0),
			"Cross the stepping stone to reach a small island in the Haunted Woods. (West of fairy ring ALQ)",
			herbloreLevel, constructionLevel);

		talkToSnail = new NpcStep(this,
			NpcID.SNAILQUEST_SNAIL,
			new WorldPoint(3564, 3493, 0),
			"Talk to the Juvenile Snail.");
		talkToSnail.addDialogStep("Yes.");

		leaveIslandFirstLeaves = leaveIslandStep();

		pickUpFirstLeaves = new ItemStep(this,
			new WorldPoint(3575, 3508, 0),
			"Pick up 5 fresh leaves north-east of the island.",
			fiveFreshLeaves, oneSlot);
		pickUpFirstLeaves.addSubSteps(leaveIslandFirstLeaves);

		returnToIslandLeech = returnToIslandStep(fiveFreshLeaves, combatGear);

		killLeech = new NpcStep(this,
			NpcID.SNAILQUEST_LEECH,
			new WorldPoint(3565, 3493, 0),
			"Defeat the Leech (level 39) attacking the snail. It will not attack you.",
			combatGear);
		killLeech.addSubSteps(returnToIslandLeech);

		returnToIslandFeedSnail = returnToIslandStep(fiveFreshLeaves);

		feedSnail = new NpcStep(this,
			NpcID.SNAILQUEST_SNAIL,
			new WorldPoint(3564, 3493, 0),
			"Talk to the snail to feed it the leaves.",
			fiveFreshLeaves);
		feedSnail.addSubSteps(returnToIslandFeedSnail);

		leaveIslandBranches = leaveIslandStep();

		pickUpBranches = new ItemStep(this,
			new WorldPoint(3575, 3483, 0),
			"Pick up 5 dew-covered branches south-east of the island.",
			fiveDewCoveredBranches, oneSlot);
		pickUpBranches.addSubSteps(leaveIslandBranches);

		stripBranches = new ItemStep(this,
			"Strip the dew-covered branches in your inventory to get 10 restorative dew.",
			dewCoveredBranch.highlighted());

		returnToIslandHealSnail = returnToIslandStep(tenRestorativeDew);

		healSnail = new NpcStep(this,
			NpcID.SNAILQUEST_SNAIL,
			new WorldPoint(3564, 3493, 0),
			"Talk to the snail to heal its wounds with the dew.",
			tenRestorativeDew);
		healSnail.addSubSteps(returnToIslandHealSnail);

		returnToIslandNameSnail = returnToIslandStep();

		nameSnail = new NpcStep(this,
			NpcID.SNAILQUEST_SNAIL,
			new WorldPoint(3564, 3493, 0),
			"Talk to the snail to choose a name for it.");
		nameSnail.addDialogStep("Sprout.");
		nameSnail.addSubSteps(returnToIslandNameSnail);

		leaveIslandStrongSticks = leaveIslandStep();

		pickUpBronzeAxe = new ItemStep(this,
			new WorldPoint(3581, 3486, 0),
			"Pick up the bronze axe east of the island.",
			axe, oneSlot);

		pickUpStrongSticks = new ItemStep(this,
			new WorldPoint(3581, 3486, 0),
			"Pick up 5 strong sticks east of the island.",
			fiveStrongSticks, oneSlot);
		pickUpStrongSticks.addSubSteps(leaveIslandStrongSticks);

		returnToIslandBuildShelter = returnToIslandStep(axe, fiveStrongSticks);

		buildShelter = new ObjectStep(this,
			ObjectID.SNAILQUEST_TREE_MULTI,
			new WorldPoint(3563, 3492, 0),
			"Build a shelter for the snail on the island.",
			axe, fiveStrongSticks);
		buildShelter.addAlternateObjects(ObjectID.SNAILQUEST_TREE_BUILDABLE);
		buildShelter.addSubSteps(returnToIslandBuildShelter);

		returnToIslandAfterShelter = returnToIslandStep();

		talkToSnailAfterShelter = new NpcStep(this,
			NpcID.SNAILQUEST_SNAIL,
			new WorldPoint(3564, 3493, 0),
			"Talk to the snail on the island.");
		talkToSnailAfterShelter.addSubSteps(returnToIslandAfterShelter);

		leaveIslandSecondLeaves = leaveIslandStep();

		pickUpSecondLeaves = new ItemStep(this,
			new WorldPoint(3575, 3508, 0),
			"Pick up 5 more fresh leaves north-east of the island.",
			fiveFreshLeaves, oneSlot);
		pickUpSecondLeaves.addSubSteps(leaveIslandSecondLeaves);

		returnToIslandGetSnelmed = returnToIslandStep(fiveFreshLeaves, combatGear, food);
		returnToIslandKillSnelmLover = returnToIslandStep(combatGear, food);

		killSnelmLover = new NpcStep(this,
			NpcID.SNAILQUEST_SNELMLOVER_COMBAT,
			new WorldPoint(3564, 3493, 0),
			"Defeat SnelmLover500 (level 50) on the island to finish the quest.",
			combatGear, food);
		killSnelmLover.addAlternateNpcs(NpcID.SNAILQUEST_SNELMLOVER);
		killSnelmLover.addSubSteps(returnToIslandGetSnelmed, returnToIslandKillSnelmLover);
	}

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupSteps();

		var steps = new HashMap<Integer, QuestStep>();

		var cOnIsland = new ConditionalStep(this, talkToSnail);
		cOnIsland.addStep(not(onIsland), startTheQuest);
		steps.put(0, cOnIsland);

		var cLeech = new ConditionalStep(this, killLeech);
		cLeech.addStep(and(onIsland, leechPresent), killLeech);
		cLeech.addStep(and(not(fiveFreshLeaves), onIsland), leaveIslandFirstLeaves);
		cLeech.addStep(not(fiveFreshLeaves), pickUpFirstLeaves);
		cLeech.addStep(not(onIsland), returnToIslandLeech);
		steps.put(2, cLeech);

		var cFood = new ConditionalStep(this, feedSnail);
		cFood.addStep(and(not(fiveFreshLeaves), onIsland), leaveIslandFirstLeaves);
		cFood.addStep(not(fiveFreshLeaves), pickUpFirstLeaves);
		cFood.addStep(not(onIsland), returnToIslandFeedSnail);
		steps.put(4, cFood);

		var cSnail = new ConditionalStep(this, pickUpBranches);
		cSnail.addStep(and(tenRestorativeDew, not(onIsland)), returnToIslandHealSnail);
		cSnail.addStep(tenRestorativeDew, healSnail);
		cSnail.addStep(or(canMakeTenDew, and(not(oneSlot), dewCoveredBranch)), stripBranches);
		cSnail.addStep(onIsland, leaveIslandBranches);
		steps.put(6, cSnail);

		var cName = new ConditionalStep(this, nameSnail);
		cName.addStep(not(onIsland), returnToIslandNameSnail);
		steps.put(8, cName);
		steps.put(10, cName);

		var cBuild = new ConditionalStep(this, buildShelter);
		cBuild.addStep(and(or(not(axe), not(fiveStrongSticks)), onIsland), leaveIslandStrongSticks);
		cBuild.addStep(not(axe), pickUpBronzeAxe);
		cBuild.addStep(not(fiveStrongSticks), pickUpStrongSticks);
		cBuild.addStep(not(onIsland), returnToIslandBuildShelter);
		steps.put(12, cBuild);

		var cHouse = new ConditionalStep(this, talkToSnailAfterShelter);
		cHouse.addStep(not(onIsland), returnToIslandAfterShelter);
		steps.put(14, cHouse);
		steps.put(16, cHouse);

		var cLeaves = new ConditionalStep(this, pickUpSecondLeaves);
		cLeaves.addStep(onIsland, leaveIslandSecondLeaves);
		steps.put(18, cLeaves);

		var cGetSnelmed = new ConditionalStep(this, killSnelmLover);
		cGetSnelmed.addStep(and(not(fiveFreshLeaves), onIsland), leaveIslandSecondLeaves);
		cGetSnelmed.addStep(not(fiveFreshLeaves), pickUpSecondLeaves);
		cGetSnelmed.addStep(not(onIsland), returnToIslandGetSnelmed);
		steps.put(20, cGetSnelmed);

		var cBecomeTheSnelmer = new ConditionalStep(this, killSnelmLover);
		cBecomeTheSnelmer.addStep(not(onIsland), returnToIslandKillSnelmLover);
		steps.put(22, cBecomeTheSnelmer);

		return steps;
	}

	@Override
	public List<ItemRequirement> getItemRecommended()
	{
		return List.of(
			combatGear,
			food,
			hauntedWoodsTeleport,
			axe
		);
	}

	@Override
	public List<Requirement> getGeneralRequirements()
	{
		return List.of(
			priestInPeril,
			druidicRitual,
			herbloreLevel,
			constructionLevel,
			fiveSlots
		);
	}

	@Override
	public List<Requirement> getGeneralRecommended()
	{
		return List.of(
			combatLevel
		);
	}

	@Override
	public List<String> getCombatRequirements()
	{
		return List.of(
			"Leech (level 39)",
			"SnelmLover500 (level 50)"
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
			new ExperienceReward(Skill.HERBLORE, 2500),
			new ExperienceReward(Skill.CONSTRUCTION, 2500)
		);
	}

	@Override
	public List<ItemReward> getItemRewards()
	{
		return List.of(
			new ItemReward("Pink snelm", ItemID.SNAILQUEST_SNELM, 1)
		);
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		var sections = new ArrayList<PanelDetails>();

		sections.add(new PanelDetails("Starting off", List.of(
			startTheQuest,
			talkToSnail
		), List.of(), List.of(hauntedWoodsTeleport)));

		sections.add(new PanelDetails("Help the snail", List.of(
			pickUpFirstLeaves,
			killLeech,
			feedSnail,
			pickUpBranches,
			stripBranches,
			healSnail,
			nameSnail
		), List.of(fiveSlots), List.of(combatGear)));

		sections.add(new PanelDetails("Building a shell-ter", List.of(
			pickUpBronzeAxe,
			pickUpStrongSticks,
			buildShelter,
			talkToSnailAfterShelter
		), axe, fiveSlots));

		sections.add(new PanelDetails("Finishing up", List.of(
			pickUpSecondLeaves,
			killSnelmLover
		), List.of(fiveSlots), List.of(combatGear, food)));

		return sections;
	}
}
