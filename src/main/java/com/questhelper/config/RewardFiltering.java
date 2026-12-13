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

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * When no skills are selected, all quests pass. When skills are selected,
 * only quests which reward experience in at least one of them are shown.
 */
public class RewardFiltering
{
	public static final String CONFIG_KEY_PREFIX = "rewardfilter";

	public static boolean passesRewardFilter(QuestHelper questHelper)
	{
		List<Skill> selectedSkills = Arrays.stream(Skill.values())
			.filter(skill -> "true".equals(questHelper.getConfigManager().getConfiguration(QuestHelperConfig.QUEST_BACKGROUND_GROUP, CONFIG_KEY_PREFIX + skill.getName())))
			.collect(Collectors.toList());

		if (selectedSkills.isEmpty())
		{
			return true;
		}

		List<ExperienceReward> experienceRewards = questHelper.getExperienceRewards();
		return experienceRewards != null && experienceRewards.stream()
			.anyMatch(reward -> selectedSkills.contains(reward.getSkill()));
	}
}
