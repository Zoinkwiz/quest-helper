/*
 * Copyright (c) 2026, Zoinkwiz <https://github.com/Zoinkwiz>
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
package com.questhelper.helpers.activities.charting;

import com.questhelper.MockedTest;
import com.questhelper.QuestHelperConfig;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.QuestStep;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class ChartingHelperTest extends MockedTest
{
	private static final String OCEAN_FILTER = "chartingOceanFilter";

	private String oceanFilter;

	@Override
	@BeforeEach
	protected void setUp()
	{
		super.setUp();
		oceanFilter = "ALL";
		when(configManager.getRSProfileConfiguration(eq(QuestHelperConfig.QUEST_BACKGROUND_GROUP), eq(OCEAN_FILTER)))
			.thenAnswer(invocation -> oceanFilter);
		when(configManager.getRSProfileConfiguration(eq(QuestHelperConfig.QUEST_BACKGROUND_GROUP), eq("chartingSelectionMethod")))
			.thenReturn("SORTED_ORDER");
		when(client.getRealSkillLevel(any())).thenReturn(99);
		when(client.getBoostedSkillLevel(any())).thenReturn(99);
		when(client.getVarbitValue(anyInt())).thenReturn(0);
	}

	@Test
	void oceanFilterLimitsSelectableAndVisibleSteps()
	{
		var helper = (ChartingHelper) QuestHelperQuest.SEA_CHARTING.getQuestHelper();
		helper.setQuest(QuestHelperQuest.SEA_CHARTING);
		injector.injectMembers(helper);
		helper.setQuestHelperPlugin(questHelperPlugin);
		helper.setConfig(questHelperConfig);

		var loaded = (ConditionalStep) helper.loadStep();

		List<String> oceans = new ArrayList<>();
		for (ChartingSeaSection section : ChartingTasksData.getSections())
		{
			for (ChartingTaskDefinition definition : section.getTasks())
			{
				oceans.add(definition.getOcean());
			}
		}

		List<Map.Entry<Requirement, QuestStep>> entries = new ArrayList<>();
		for (var entry : loaded.getStepsMap().entrySet())
		{
			if (entry.getKey() != null)
			{
				entries.add(entry);
			}
		}
		assertEquals(oceans.size(), entries.size());

		List<Boolean> selectableWithAll = new ArrayList<>();
		for (var entry : entries)
		{
			selectableWithAll.add(entry.getKey().check(client));
			assertFalse(entry.getValue().getConditionToHide().check(client));
		}
		assertTrue(selectableWithAll.contains(true));

		assertOnlyOceanShown("ARDENT_OCEAN", "Ardent Ocean", oceans, entries, selectableWithAll);
		assertOnlyOceanShown("BONUS", "", oceans, entries, selectableWithAll);
	}

	private void assertOnlyOceanShown(String filter, String ocean, List<String> oceans,
		List<Map.Entry<Requirement, QuestStep>> entries, List<Boolean> selectableWithAll)
	{
		oceanFilter = filter;
		int shown = 0;
		for (int i = 0; i < entries.size(); i++)
		{
			var entry = entries.get(i);
			boolean inOcean = oceans.get(i).equals(ocean);
			assertEquals(inOcean && selectableWithAll.get(i), entry.getKey().check(client),
				filter + " selectable mismatch for task " + i + " in '" + oceans.get(i) + "'");
			assertEquals(!inOcean, entry.getValue().getConditionToHide().check(client),
				filter + " hidden mismatch for task " + i + " in '" + oceans.get(i) + "'");
			if (inOcean)
			{
				shown++;
			}
		}
		assertTrue(shown > 0);
	}
}
