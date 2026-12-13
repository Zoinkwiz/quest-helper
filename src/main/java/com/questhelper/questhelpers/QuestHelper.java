/*
 * Copyright (c) 2019, Trevor <https://github.com/Trevor159>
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
package com.questhelper.questhelpers;

import com.google.gson.Gson;
import com.google.inject.Binder;
import com.google.inject.CreationException;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.questhelper.QuestHelperConfig;
import com.questhelper.QuestHelperPlugin;
import com.questhelper.panel.ManualStepSkipStore;
import com.questhelper.panel.PanelDetails;
import com.questhelper.questinfo.ExternalQuestResources;
import com.questhelper.questinfo.HelperConfig;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.rewards.*;
import com.questhelper.runeliteobjects.extendedruneliteobjects.RuneliteObjectManager;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.OwnerStep;
import com.questhelper.steps.QuestStep;
import com.questhelper.util.TranslationService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.QuestState;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.annotation.Nonnull;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Slf4j
public abstract class QuestHelper implements Module, QuestDebugRenderer
{
	@Inject
	protected Client client;

	@Inject
	@Getter
	protected ConfigManager configManager;

	@Inject
	protected TranslationService translationService;

	@Inject
	protected RuneliteObjectManager runeliteObjectManager;

	@Getter
	@Setter
	protected QuestHelperConfig config;

	@Inject
	private EventBus eventBus;

	@Inject
	public Gson gson;

	@Getter
	private QuestStep currentStep;

	@Getter
	@Setter
	private QuestHelperQuest quest;

	/**
	 * When set (e.g. construct preview / imported player guides), used for sidebar and step overlays
	 * instead of {@link QuestHelperQuest#getName()} from {@link #quest}.
	 */
	@Getter
	@Setter
	private String playerFacingQuestName;

	@Setter
	private Injector injector;

	@Setter
	@Getter
	protected QuestHelperPlugin questHelperPlugin;

	private boolean hasInitialized;

	@Getter
	@Setter
	protected List<Integer> sidebarOrder;

	protected QuestState lastQuestState;

	@Override
	public void configure(Binder binder)
	{
	}

	/**
	 * Translates a user-facing string using this quest's messages file.
	 */
	public String t(@Nonnull String text)
	{
		if (quest == null)
		{
			return text;
		}

		return translationService.t(quest.name().toLowerCase(Locale.ROOT), text);
	}

	public abstract void init();

	public abstract void startUp(QuestHelperConfig config);

	public void shutDown()
	{
		removeRuneliteObjects();
	}

	public void removeRuneliteObjects()
	{
		runeliteObjectManager.removeGroupAndSubgroups(toString());
	}

	/**
	 * Human-readable quest title for UI (sidebar, overlays). Uses {@link #playerFacingQuestName} when set,
	 * otherwise the linked {@link QuestHelperQuest} name, otherwise a generic label.
	 */
	public String getDisplayedQuestName()
	{
		if (playerFacingQuestName != null && !playerFacingQuestName.isBlank())
		{
			return playerFacingQuestName.trim();
		}
		if (quest != null)
		{
			return quest.getName();
		}
		return "Quest Helper";
	}

	/**
	 * Persists a manual skip flag for one step (sidebar checkbox) and notifies the helper to refresh branch logic.
	 */
	public void notifyManualSidebarSkipChanged(String persistenceKey, boolean skipped)
	{
		if (persistenceKey == null || persistenceKey.isBlank())
		{
			return;
		}
		ManualStepSkipStore.put(configManager, gson, getDisplayedQuestName(), persistenceKey, skipped);
		onManualSidebarSkipsPersistedChanged();
	}

	public void resetAllManualSidebarSkips()
	{
		ManualStepSkipStore.clearAll(configManager, getDisplayedQuestName());
		onManualSidebarSkipsPersistedChanged();
	}

	/**
	 * Hook for helpers that merge persisted skips with runtime state (e.g. maker preview).
	 */
	protected void onManualSidebarSkipsPersistedChanged()
	{
	}

	public abstract boolean updateQuest();

	public void debugStartup(QuestHelperConfig config)
	{
	}

	protected void startUpStep(QuestStep step)
	{
		if (step != null)
		{
			currentStep = step;
			currentStep.startUp();
			eventBus.register(currentStep);
		}
		else if (!hasQuestStateBecomeFinished() && getState(client) == QuestState.FINISHED)
		{
			currentStep = new DetailedQuestStep(this, "Quest completed!");
			instantiateStep(currentStep);
			currentStep.startUp();
			eventBus.register(currentStep);
		}
		else
		{
			currentStep = null;
		}
	}

	protected void shutDownStep()
	{
		if (currentStep != null)
		{
			eventBus.unregister(currentStep);
			currentStep.shutDown();
			currentStep = null;
		}
	}

	protected void instantiateSteps(Collection<QuestStep> steps)
	{
		instantiateSteps(steps, new HashSet<>());
	}

	private void instantiateSteps(Collection<QuestStep> steps, Set<QuestStep> visited)
	{
		if (steps == null)
		{
			return;
		}

		for (QuestStep step : steps)
		{
			if (step == null || !visited.add(step))
			{
				continue;
			}

			instantiateStep(step);
			if (step instanceof OwnerStep)
			{
				instantiateSteps(((OwnerStep) step).getSteps(), visited);
			}
			instantiateSteps(step.getSubsteps(), visited);
		}
	}

	public void instantiateStep(QuestStep questStep)
	{
		try
		{
			if (questStep != null)
			{
				injector.injectMembers(questStep);
			}
		}
		catch (CreationException ex)
		{
			log.error("Error instantiating step", ex);
		}
	}

	public boolean isCompleted()
	{
		return getState(client) == QuestState.FINISHED;
	}

	public QuestState getState(Client client)
	{
		return quest.getState(client, configManager);
	}

	public boolean clientMeetsRequirements()
	{
		if (getGeneralRequirements() == null)
		{
			return true;
		}

		return getGeneralRequirements().stream().filter(Objects::nonNull).allMatch(r ->
			!r.shouldConsiderForFilter() || r.check(client));
	}

	@Override
	public void renderDebugOverlay(Graphics graphics, QuestHelperPlugin plugin, PanelComponent panelComponent)
	{
		if (!plugin.isDeveloperMode())
		{
			return;
		}
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Quest")
			.leftColor(ColorScheme.BRAND_ORANGE_TRANSPARENT)
			.right("Var")
			.rightColor(ColorScheme.BRAND_ORANGE_TRANSPARENT)
			.build()
		);
		panelComponent.getChildren().add(LineComponent.builder()
			.left(getDisplayedQuestName())
			.leftColor(getConfig().debugColor())
			.right(getQuest() != null ? String.valueOf(getVar()) : "—")
			.rightColor(getConfig().debugColor())
			.build()
		);
	}

	public int getVar()
	{
		if (quest == null)
		{
			return 0;
		}
		return quest.getVar(client);
	}

	public boolean hasQuestStateBecomeFinished()
	{
		var currentQuestState = getState(client);
		if (lastQuestState == null) lastQuestState = currentQuestState;
		boolean questStateEnteredFinished = currentQuestState == QuestState.FINISHED && lastQuestState != QuestState.FINISHED;
		lastQuestState = currentQuestState;
		return questStateEnteredFinished;
	}

	protected void setupZones()
	{

	}

	/**
	 * This method should not be called directly.
	 * It is used internally by {@link #initializeRequirements()}.
	 */
	protected abstract void setupRequirements();

	/**
	 * The expected interface to be used to initialize Quest Helper's Requirements
	 *
	 */
	public void initializeRequirements()
	{
		if (hasInitialized)
		{
			return;
		}
		setupZones();
		setupRequirements();
		hasInitialized = true;
	}

	/// Uninitialize requirements, meaning next time the quest is started it'll recreate all zones & requirements.
	///
	/// Intended for developer mode
	public void uninitializeRequirements()
	{
		hasInitialized = false;
	}

	public List<ItemRequirement> getItemRequirements()
	{
		return null;
	}

	public List<Requirement> getGeneralRequirements()
	{
		return null;
	}

	public List<ItemRequirement> getItemRecommended()
	{
		return null;
	}

	public List<Requirement> getGeneralRecommended()
	{
		return null;
	}

	public List<String> getCombatRequirements()
	{
		return null;
	}

	public List<String> getNotes()
	{
		return null;
	}

	public QuestPointReward getQuestPointReward()
	{
		return null;
	}

	public List<ItemReward> getItemRewards()
	{
		return null;
	}

	public List<ExperienceReward> getExperienceRewards()
	{
		return null;
	}

	public List<UnlockReward> getUnlockRewards()
	{
		return null;
	}

	/**
	 * @return a list of all the quest's rewards
	 */
	public List<Reward> getQuestRewards()
	{
		var rewards = new ArrayList<Reward>();

		if (getQuestPointReward() != null)
		{
			rewards.add(getQuestPointReward());
		}

		if (getExperienceRewards() != null)
		{
			rewards.addAll(getExperienceRewards());
		}

		if (getItemRewards() != null)
		{
			rewards.addAll(getItemRewards());
		}

		if (getUnlockRewards() != null)
		{
			rewards.addAll(getUnlockRewards());
		}

		return rewards;
	}

	public List<String> getQuestRewardsText()
	{
		List<String> rewards = new ArrayList<>();

		QuestPointReward questPointReward = getQuestPointReward();
		if (questPointReward != null)
		{
			rewards.add(questPointReward.getDisplayText());
			rewards.add("\n");
		}

		List<ItemReward> itemRewards = getItemRewards();
		if (itemRewards != null)
		{
			itemRewards.forEach((itemReward -> rewards.add(itemReward.getDisplayText())));
			rewards.add("</br>");
		}

		List<ExperienceReward> experienceReward = getExperienceRewards();
		if (experienceReward != null)
		{
			experienceReward.forEach((expReward -> rewards.add(expReward.getDisplayText())));
			rewards.add("</br>");
		}

		List<UnlockReward> unlockRewards = getUnlockRewards();
		if (unlockRewards != null)
		{
			unlockRewards.forEach((unlockReward -> rewards.add(unlockReward.getDisplayText())));
			rewards.add("</br>");
		}

		return rewards;
	}

	public List<ExternalQuestResources> getExternalResources()
	{
		return null;
	}

	public List<HelperConfig> getConfigs()
	{
		return null;
	}

	public abstract List<PanelDetails> getPanels();

	/// Returns a list of all of the clearly defined requirements or conditions for this helper.
	public abstract @Nullable List<Requirement> getAllRequirements();
}
