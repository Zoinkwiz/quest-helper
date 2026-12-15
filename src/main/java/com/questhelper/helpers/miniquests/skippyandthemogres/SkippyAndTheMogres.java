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
package com.questhelper.helpers.miniquests.skippyandthemogres;

import com.questhelper.collections.ItemCollections;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.item.ItemRequirements;
import com.questhelper.requirements.player.SkillRequirement;
import com.questhelper.requirements.util.LogicType;
import com.questhelper.rewards.UnlockReward;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.NpcStep;
import com.questhelper.steps.ObjectStep;
import com.questhelper.steps.QuestStep;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

import java.util.*;

public class SkippyAndTheMogres extends BasicQuestHelper
{
	//Items Required
	ItemRequirement bucketOfWater, nettleTea, chocolateDust, bucketOfMilk, snapeGrass, chocolateMilk, hangoverCure;

	ItemRequirement gloves, nettles, bowlOfWater, nettleWater;

	ItemRequirements nettleTeaOrIngredients;

	QuestStep soberSkippy, useTeaOnSkippy, useChocolateDustOnMilk, useSnapeGrassOnMilk, useHangoverCure;

	QuestStep pickNettles, useNettlesOnBowl, cookNettleWater;

	@Override
	public Map<Integer, QuestStep> loadSteps()
	{
		initializeRequirements();
		setupSteps();
		Map<Integer, QuestStep> steps = new HashMap<>();

		// Nettles and nettle tea are untradeable, so make the tea before going to Skippy
		ConditionalStep startQuest = new ConditionalStep(this, pickNettles);
		startQuest.addStep(nettleTea.alsoCheckBank(), soberSkippy);
		startQuest.addStep(nettleWater.alsoCheckBank(), cookNettleWater);
		startQuest.addStep(nettles.alsoCheckBank(), useNettlesOnBowl);
		steps.put(0, startQuest);

		ConditionalStep makeAndGiveTea = new ConditionalStep(this, pickNettles);
		makeAndGiveTea.addStep(nettleTea, useTeaOnSkippy);
		makeAndGiveTea.addStep(nettleWater, cookNettleWater);
		makeAndGiveTea.addStep(nettles, useNettlesOnBowl);
		steps.put(1, makeAndGiveTea);

		ConditionalStep makeAndUseCure = new ConditionalStep(this, useChocolateDustOnMilk);
		makeAndUseCure.addStep(hangoverCure, useHangoverCure);
		makeAndUseCure.addStep(chocolateMilk, useSnapeGrassOnMilk);

		steps.put(2, makeAndUseCure);

		return steps;
	}

	@Override
	protected void setupRequirements()
	{
		bucketOfMilk = new ItemRequirement("Bucket of milk", ItemID.BUCKET_MILK);
		bucketOfMilk.addAlternates(ItemID.BOTTOMLESS_MILK_BUCKET_FILLED);
		bucketOfMilk.setHighlightInInventory(true);
		bucketOfWater = new ItemRequirement("Bucket of water", ItemID.BUCKET_WATER);
		bucketOfWater.setHighlightInInventory(true);
		hangoverCure = new ItemRequirement("Hangover cure", ItemID.HANGOVER_CURE);
		hangoverCure.setHighlightInInventory(true);
		chocolateDust = new ItemRequirement("Chocolate dust", ItemID.CHOCOLATE_DUST);
		chocolateDust.setHighlightInInventory(true);
		nettleTea = new ItemRequirement("Nettle tea", ItemID.BOWL_NETTLETEA);
		nettleTea.setTooltip("You can make this by using nettles on a bowl of water, then cooking it");
		gloves = new ItemRequirement("Gloves", ItemCollections.BELLADONNA_GLOVES, 1, true).isNotConsumed();
		gloves.setTooltip("Any gloves let you pick nettles. A pair of leather gloves spawns near the nettles in Edgeville.");
		nettles = new ItemRequirement("Nettles", ItemID.NETTLES_PICKED);
		nettles.setHighlightInInventory(true);
		nettles.setTooltip("Pick them whilst wearing gloves, for example south of the Draynor Village jail or near the yew trees in Edgeville. " +
			"Get a few in case the tea boils over.");
		bowlOfWater = new ItemRequirement("Bowl of water", ItemID.BOWL_WATER);
		bowlOfWater.setHighlightInInventory(true);
		bowlOfWater.setTooltip("Fill a bowl at a sink, fountain or well");
		nettleWater = new ItemRequirement("Nettle-water", ItemID.BOWL_NETTLEWATER);
		nettleWater.setHighlightInInventory(true);
		nettleTeaOrIngredients = new ItemRequirements(LogicType.OR, "Nettle tea, or nettles and a bowl of water", nettleTea, nettleWater,
			new ItemRequirements("Nettles and a bowl of water", nettles, bowlOfWater));
		nettleTeaOrIngredients.setTooltip("Nettles and nettle tea are untradeable. Pick the nettles whilst wearing gloves, " +
			"use them on a bowl of water and cook it on a range or fire.");
		snapeGrass = new ItemRequirement("Snape grass", ItemID.SNAPE_GRASS);
		snapeGrass.setHighlightInInventory(true);
		chocolateMilk = new ItemRequirement("Chocolatey milk", ItemID.CHOCOLATY_MILK);
		chocolateMilk.setHighlightInInventory(true);
	}

	public void setupSteps()
	{
		pickNettles = new ObjectStep(this, ObjectID.NETTLES, "Pick some nettles whilst wearing gloves. You can find them south of the " +
			"Draynor Village jail or near the yew trees in Edgeville. Pick a few in case the tea boils over.", true, gloves)
			.addAlternateObjects(ObjectID.NETTLES1, ObjectID.NETTLES2, ObjectID.NETTLES3, ObjectID.NETTLES4, ObjectID.NETTLES5, ObjectID.NETTLES6);
		useNettlesOnBowl = new DetailedQuestStep(this, "Use the nettles on a bowl of water. Make a few in case the tea boils over when you cook it.", nettles, bowlOfWater);
		cookNettleWater = new ObjectStep(this, ObjectID.RIMMINGTON_POOR_RANGE, new WorldPoint(2970, 3209, 0),
			"Cook the nettle-water to make nettle tea. You can use the range in Rimmington near Skippy, or any other range or fire.", nettleWater);
		cookNettleWater.addIcon(ItemID.BOWL_NETTLEWATER);

		soberSkippy = new NpcStep(this, NpcID.SKIPPY, new WorldPoint(2982, 3194, 0), "Right-click 'sober-up' on Skippy south west of Port Sarim.", bucketOfWater);
		soberSkippy.addIcon(ItemID.BUCKET_WATER);
		soberSkippy.addDialogStep("Throw the water!");
		useTeaOnSkippy = new NpcStep(this, NpcID.DAMP_SKIPPY, new WorldPoint(2982, 3194, 0), "Talk to Skippy.", nettleTea);
		useChocolateDustOnMilk = new DetailedQuestStep(this, "Use some chocolate dust on a bucket of milk.", chocolateDust, bucketOfMilk);
		useSnapeGrassOnMilk = new DetailedQuestStep(this, "Use some snape grass on the chocolatey milk.", snapeGrass, chocolateMilk);
		useHangoverCure = new NpcStep(this, NpcID.HUNGOVER_SKIPPY, new WorldPoint(2982, 3194, 0), "Use the hangover cure on Skippy.", hangoverCure);
		useHangoverCure.addIcon(ItemID.HANGOVER_CURE);
	}

	@Override
	public List<ItemRequirement> getItemRequirements()
	{
		ArrayList<ItemRequirement> reqs = new ArrayList<>();
		reqs.add(bucketOfWater);
		reqs.add(nettleTeaOrIngredients);
		reqs.add(bucketOfMilk);
		reqs.add(chocolateDust);
		reqs.add(snapeGrass);
		return reqs;
	}

	@Override
	public List<Requirement> getGeneralRequirements()
	{
		ArrayList<Requirement> req = new ArrayList<>();
		req.add(new SkillRequirement(Skill.COOKING, 20));
		return req;
	}

	@Override
	public List<UnlockReward> getUnlockRewards()
	{
		return Arrays.asList(
				new UnlockReward("Ability to kill Mogres"),
				new UnlockReward("Ability to receive Mogres as a Slayer task"));
	}

	@Override
	public List<PanelDetails> getPanels()
	{
		List<PanelDetails> allSteps = new ArrayList<>();
		allSteps.add(new PanelDetails("Make nettle tea", Arrays.asList(pickNettles, useNettlesOnBowl, cookNettleWater), gloves, bowlOfWater));
		allSteps.add(new PanelDetails("Help Skippy", Arrays.asList(soberSkippy, useTeaOnSkippy,
			useChocolateDustOnMilk, useSnapeGrassOnMilk, useHangoverCure), bucketOfWater, nettleTeaOrIngredients, bucketOfMilk, chocolateDust, snapeGrass));
		return allSteps;
	}
}
