/*
 * Copyright (c) 2026, ChristopherDPotter <https://github.com/ChristopherDPotter>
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
package com.questhelper.config;

import com.questhelper.QuestHelperConfig;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.rewards.ExperienceReward;
import net.runelite.api.Skill;
import net.runelite.client.config.ConfigManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RewardFilteringTest
{
	private ConfigManager configManager;

	@BeforeEach
	void setUp()
	{
		configManager = mock(ConfigManager.class);
	}

	private QuestHelper questRewarding(List<ExperienceReward> rewards)
	{
		QuestHelper questHelper = mock(QuestHelper.class);
		when(questHelper.getConfigManager()).thenReturn(configManager);
		when(questHelper.getExperienceRewards()).thenReturn(rewards);
		return questHelper;
	}

	private void select(Skill skill)
	{
		when(configManager.getConfiguration(QuestHelperConfig.QUEST_BACKGROUND_GROUP, RewardFiltering.CONFIG_KEY_PREFIX + skill.getName()))
			.thenReturn("true");
	}

	@Test
	void passesEverythingWhenNoSkillsSelected()
	{
		assertTrue(RewardFiltering.passesRewardFilter(questRewarding(null)));
		assertTrue(RewardFiltering.passesRewardFilter(questRewarding(List.of(new ExperienceReward(Skill.COOKING, 300)))));
	}

	@Test
	void onlyPassesQuestsRewardingASelectedSkill()
	{
		select(Skill.AGILITY);
		select(Skill.THIEVING);

		assertTrue(RewardFiltering.passesRewardFilter(questRewarding(List.of(new ExperienceReward(Skill.AGILITY, 1000)))));
		assertTrue(RewardFiltering.passesRewardFilter(questRewarding(Arrays.asList(
			new ExperienceReward(Skill.COOKING, 300), new ExperienceReward(Skill.THIEVING, 500, true)))));
		assertFalse(RewardFiltering.passesRewardFilter(questRewarding(List.of(new ExperienceReward(Skill.COOKING, 300)))));
		assertFalse(RewardFiltering.passesRewardFilter(questRewarding(null)));
	}
}
