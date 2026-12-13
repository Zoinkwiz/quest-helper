// SPDX-FileCopyrightText: 2026 pajlada <rasmus.karlsson@pajlada.com>
//
// SPDX-License-Identifier: BSD-2-Clause

package com.questhelper;

import com.questhelper.requirements.AbstractRequirement;
import java.util.HashSet;

public class DebugRenameRequirements
{
	private static void visit(Object o, HashSet<Object> visited)
	{
		if (!visited.add(o))
		{
			return;
		}

		for (var field : o.getClass().getDeclaredFields())
		{
			try
			{
				field.setAccessible(true);
			}
			catch (Exception e)
			{
				continue;
			}

			try
			{
				var fieldObject = field.get(o);
				if (fieldObject == null)
				{
					continue;
				}
				if (fieldObject instanceof AbstractRequirement)
				{
					var req = (AbstractRequirement) fieldObject;
					req.internalName = field.getName();
				}
				else
				{
					visit(fieldObject, visited);
				}
			}
			catch (IllegalAccessException e)
			{
				System.out.println(e.getMessage());
			}
		}
	}

	/// Recursively, through reflection, go through all the members in the current helper and give them a
	/// reasonable internal name based on their field name
	public static void execute(QuestHelperPlugin questHelperPlugin)
	{
		var currentQuest = questHelperPlugin.getSelectedQuest();
		if (currentQuest == null)
		{
			return;
		}

		var visited = new HashSet<>();

		visit(currentQuest, visited);

		questHelperPlugin.panel.updateDebuggableRequirements(currentQuest);
	}
}
