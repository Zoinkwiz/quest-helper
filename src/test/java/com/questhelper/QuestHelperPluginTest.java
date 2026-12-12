package com.questhelper;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class QuestHelperPluginTest
{
	public static void main(String[] args) throws Exception
	{
		QuestHelperPlugin.debugRenameRequirements = DebugRenameRequirements::execute;

		ExternalPluginManager.loadBuiltin(QuestHelperPlugin.class);
		RuneLite.main(args);
	}
}
