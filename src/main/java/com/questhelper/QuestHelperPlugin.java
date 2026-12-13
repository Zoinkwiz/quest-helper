/*
 * Copyright (c) 2020, Zoinkwiz <https://github.com/Zoinkwiz>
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
package com.questhelper;

import com.google.inject.Binder;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.Provides;
import com.questhelper.bank.banktab.BankTabItems;
import com.questhelper.bank.banktab.PotionStorage;
import com.questhelper.bank.banktab.QuestBankTabInterface;
import com.questhelper.managers.*;
import com.questhelper.panel.QuestHelperPanel;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.runeliteobjects.Cheerer;
import com.questhelper.runeliteobjects.GlobalFakeObjects;
import com.questhelper.runeliteobjects.extendedruneliteobjects.RuneliteObjectManager;
import com.questhelper.statemanagement.PlayerStateManager;
import com.questhelper.tools.Icon;
import com.questhelper.util.worldmap.WorldMapAreaManager;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.RuneLite;
import net.runelite.client.callback.ClientThread;
import net.runelite.api.ChatMessageType;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ClientShutdown;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.bank.BankSearch;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.util.Text;

import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Named;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@PluginDescriptor(
	name = "Quest Helper",
	description = "Helps you with questing",
	tags = { "quest", "helper", "overlay" }
)
@Slf4j
public class QuestHelperPlugin extends Plugin
{
	private static final Pattern NEW_QUEST_REGEX = Pattern.compile("You've started a new quest(?: speedrun)?: (?<questName>.*)");

	@Getter
	@Inject
	@Named("developerMode")
	private boolean developerMode;

	@Getter
	@Inject
	private Client client;

	@Inject
	private ClientToolbar clientToolbar;

	@Getter
	@Inject
	private ClientThread clientThread;

	@Getter
	@Inject
	private EventBus eventBus;

	@Getter
	@Inject
	private BankSearch bankSearch;

	@Getter
	@Inject
	private ItemManager itemManager;

	@Getter
	@Inject
	ChatMessageManager chatMessageManager;

	@Getter
	@Inject
	private QuestHelperConfig config;

	@Getter
	@Inject
	RuneliteObjectManager runeliteObjectManager;

	@Getter
	@Inject
	private QuestOverlayManager questOverlayManager;

	@Inject
	private QuestBankManager questBankManager;

	@Inject
	@Getter
	private QuestManager questManager;

	@Inject
	private WorldMapAreaManager worldMapAreaManager;

	@Inject
	private QuestMenuHandler questMenuHandler;

	@Inject
	private NewVersionManager newVersionManager;

	@Getter
	@Inject
	private ColorPickerManager colorPickerManager;

	@Getter
	@Inject
	ConfigManager configManager;

	@Getter
	@Inject
	PlayerStateManager playerStateManager;

	@Inject
	PotionStorage potionStorage;

	@Inject
	public SkillIconManager skillIconManager;

	@Inject
	public SpriteManager spriteManager;

  @Inject
	private QuestBankTabInterface questBankTabInterface;


	private QuestHelperPanel panel;

	private NavigationButton navButton;

	private boolean wasLoggedOut = false;

	private boolean profileChanged = false;

	private QuestHelper lastSelectedQuestHelper = null;

	private final Collection<String> configEvents = Arrays.asList("orderListBy", "filterListBy", "questDifficulty", "showCompletedQuests");
	private final Collection<String> configItemEvents = Arrays.asList("highlightNeededQuestItems", "highlightNeededMiniquestItems", "highlightNeededAchievementDiaryItems");

	@Getter
	private boolean inCutscene = false;

	@Provides
	QuestHelperConfig getConfig(ConfigManager configManager)
	{
		return configManager.getConfig(QuestHelperConfig.class);
	}

	@Override
	protected void startUp() throws IOException
	{
		questBankManager.startUp(injector, eventBus);
		QuestContainerManager.getBankData().setSpecialMethodToObtainItems(() -> questBankManager.getBankItems().toArray(new Item[0]));
		QuestContainerManager.getGroupStorageData().setSpecialMethodToObtainItems(() -> questBankManager.getGroupBankItems().toArray(new Item[0]));
		eventBus.register(worldMapAreaManager);

		injector.injectMembers(playerStateManager);
		eventBus.register(playerStateManager);
		playerStateManager.startUp();

		eventBus.register(runeliteObjectManager);
		runeliteObjectManager.startUp();

		scanAndInstantiate();

		questOverlayManager.startUp();

		if (developerMode)
		{
			if (config.devShowOverlayOnLaunch())
			{
				questOverlayManager.addDebugOverlay();
			}
		}

		final BufferedImage icon = Icon.QUEST_ICON.getImage();

		panel = new QuestHelperPanel(this, questManager, configManager);
		questManager.startUp(panel);
		navButton = NavigationButton.builder()
			.tooltip("Quest Helper")
			.icon(icon)
			.priority(7)
			.panel(panel)
			.build();

		clientToolbar.addNavigation(navButton);

		clientThread.invokeAtTickEnd(() -> {
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				questManager.setupRequirements();
				questManager.setupOnLogin();
				GlobalFakeObjects.createNpcs(client, runeliteObjectManager, configManager, config);
			}
		});
	}

	@Override
	protected void shutDown()
	{
		runeliteObjectManager.shutDown();

		eventBus.unregister(playerStateManager);
		eventBus.unregister(runeliteObjectManager);
		eventBus.unregister(worldMapAreaManager);
		if (developerMode)
		{
			// We don't check if it was added, since removing an unadded overlay is a no-op
			questOverlayManager.removeDebugOverlay();
		}
		questOverlayManager.shutDown();
		playerStateManager.shutDown();

		clientToolbar.removeNavigation(navButton);
		questManager.shutDown();
		questBankManager.shutDown(eventBus);

		GlobalFakeObjects.setInitialized(false);
	}

	// Run our base game tick checks later than other Quest Helper checks
	// This allows steps/requirements/conditions to run their checks first before we try to update the side panel
	@Subscribe(priority=-1.0f)
	public void onGameTick(GameTick event)
	{
		questBankManager.loadInitialStateFromConfig(client);
		playerStateManager.loadInitialStateFromConfig();
		questManager.updateQuestState();
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		Item[] items = event.getItemContainer().getItems();
		if (event.getContainerId() == InventoryID.BANK)
		{
			ItemAndLastUpdated bankData = QuestContainerManager.getBankData();
			bankData.update(client.getTickCount(), items);
			questBankManager.updateLocalBank(event.getItemContainer());
		}

		if (event.getContainerId() == InventoryID.INV)
		{
			QuestContainerManager.updateInventory(client);

			// Check if it matches last known group inventory state to know if we should update group storage
			boolean bankChanged = questBankManager.updateGroupBankOnInventoryChange(items);
			if (bankChanged)
			{
				ItemAndLastUpdated groupBankData = QuestContainerManager.getGroupStorageData();
				groupBankData.update(client.getTickCount(), items);
			}
		}

		if (event.getContainerId() == InventoryID.WORN)
		{
			ItemAndLastUpdated equippedData = QuestContainerManager.getEquippedData();
			equippedData.update(client.getTickCount(), items);
		}
		if (event.getContainerId() == InventoryID.INV_GROUP_TEMP)
		{
			ItemAndLastUpdated groupBankData = QuestContainerManager.getGroupStorageData();
			groupBankData.update(client.getTickCount(), items);
			questBankManager.updateLocalGroupBank(client, event.getItemContainer());
		}
		if (event.getContainerId() == InventoryID.INV_PLAYER_TEMP)
		{
			questBankManager.updateLocalGroupInventory(items);
		}
	}

	@Subscribe
	public void onGameStateChanged(final GameStateChanged event)
	{
		final GameState state = event.getGameState();

		if (state == GameState.LOGIN_SCREEN)
		{
			questBankManager.saveBankToConfig();
			if (questManager.getSelectedQuest() != null)
			{
				lastSelectedQuestHelper = questManager.getSelectedQuest();
			}
			SwingUtilities.invokeLater(() -> panel.refresh(Collections.emptyList(), true, new HashMap<>()));
			questBankManager.emptyState();
			playerStateManager.emptyState();
			questManager.shutDownQuest(true);
			wasLoggedOut = true;
		}

		if (state == GameState.LOGGED_IN && wasLoggedOut)
		{
			questManager.shutDownQuest(true);
			GlobalFakeObjects.createNpcs(client, runeliteObjectManager, configManager, config);
			newVersionManager.updateChatWithNotificationIfNewVersion();
			questBankManager.setUnknownInitialState();
			playerStateManager.setUnknownInitialState();
			potionStorage.updateCachedPotions = true;
			boolean isLeague = client.getWorldType().contains(WorldType.SEASONAL);
			SwingUtilities.invokeLater(() -> panel.updateRegionFilterVisibility(isLeague));
			clientThread.invokeAtTickEnd(() -> {
				questManager.setupRequirements();
				questManager.setupOnLogin();
				if (config.reopenQuestOnLogin() && !profileChanged && lastSelectedQuestHelper != null)
				{
					questManager.startUpQuest(lastSelectedQuestHelper, false);
				}
				lastSelectedQuestHelper = null;
				profileChanged = false;
			});
			wasLoggedOut = false;
		}
	}

	@Subscribe
	private void onRuneScapeProfileChanged(RuneScapeProfileChanged ev)
	{
		profileChanged = true;
		wasLoggedOut = true;
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (event.getVarbitId() == VarbitID.CUTSCENE_STATUS)
		{
			this.inCutscene = event.getValue() == 1;
		}

		if (!(client.getGameState() == GameState.LOGGED_IN))
		{
			return;
		}

		if (client.getWorldType().contains(WorldType.QUEST_SPEEDRUNNING)
			&& event.getVarpId() == VarPlayerID.RAIDS_PARTY_GROUPHOLDER
			&& event.getValue() == 0
			&& client.getGameState() == GameState.LOGGED_IN)
		{
			questBankManager.updateBankForQuestSpeedrunningWorld();
		}

		if (event.getVarbitId() == VarbitID.HC_MAIN)
		{
			panel.updateHardcoreWorldState(event.getValue() != 0);
		}

		QuestContainerManager.updateRunePouch(client, event.getVarbitId());
		questManager.handleVarbitChanged();
	}


	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		questManager.handleConfigChanged();

		if (event.getGroup().equals(QuestHelperConfig.QUEST_BACKGROUND_GROUP))
		{
			clientThread.invokeLater(questManager::updateQuestList);
			SwingUtilities.invokeLater(panel::refreshSkillFiltering);
		}

		if (!event.getGroup().equals(QuestHelperConfig.QUEST_HELPER_GROUP))
		{
			return;
		}

		if ("regionFilterVisibility".equals(event.getKey()))
		{
			boolean isLeague = client.getWorldType().contains(WorldType.SEASONAL);
			SwingUtilities.invokeLater(() -> panel.updateRegionFilterVisibility(isLeague));
		}

		if (configEvents.contains(event.getKey()) || event.getKey().contains("skillfilter"))
		{
			clientThread.invokeLater(questManager::updateQuestList);
		}

		if (configItemEvents.contains(event.getKey()))
		{
			questManager.updateAllItemsHelper();
		}

		if ("highlightItemsBackground".equals(event.getKey()))
		{
			questManager.updateAllItemsBackgroundHelper(event.getNewValue());
		}

		if ("useShortestPath".equals(event.getKey()))
		{
			if ("true".equals(event.getNewValue()))
			{
				questManager.activateShortestPath();
			}
			else
			{
				questManager.disableShortestPath();
			}
		}

		if (event.getKey().contains(QuestHelperConfig.QUEST_HELPER_SIDEBAR_ORDER_KEY_START))
		{
			if (questManager.getSelectedQuest() != null)
			{
				questManager.getSelectedQuest().setSidebarOrder(loadSidebarOrder(questManager.getSelectedQuest()));
			}
		}

		if (developerMode && "devShowOverlayOnLaunch".equals(event.getKey()))
		{
			if (config.devShowOverlayOnLaunch())
			{
				questOverlayManager.addDebugOverlay();
			}
			else
			{
				questOverlayManager.removeDebugOverlay();
			}
		}
	}

	@Subscribe
	public void onCommandExecuted(CommandExecuted commandExecuted)
	{
		if (developerMode && commandExecuted.getCommand().equals("questhelperdebug"))
		{
			if (commandExecuted.getArguments().length == 0 ||
				(Arrays.stream(commandExecuted.getArguments()).toArray()[0]).equals("disable"))
			{
				questOverlayManager.removeDebugOverlay();
			}
			else if ((Arrays.stream(commandExecuted.getArguments()).toArray()[0]).equals("enable"))
			{
				questOverlayManager.addDebugOverlay();
			}
		}
		else if (developerMode && commandExecuted.getCommand().equals("qh-inv"))
		{
			ItemContainer inventory = client.getItemContainer(InventoryID.INV);
			StringBuilder inv = new StringBuilder();
			if (inventory != null)
			{
				for (Item item : inventory.getItems())
				{
					inv.append(item.getId()).append("\n");
				}
			}
			log.debug(String.valueOf(inv));
		}
		else if (developerMode && commandExecuted.getCommand().equals("qh"))
		{
			var args = commandExecuted.getArguments();
			if (args.length == 0)
			{
				return;
			}
			var subCommand = args[0];
			if (subCommand.equals("container"))
			{
				if (args.length < 2)
				{
					return;
				}
				var container = args[1];
				switch (container)
				{
					case "keyring":
						var keyringItems = QuestContainerManager.getKeyRingData().getItems();
						for (var item : keyringItems)
						{
							log.debug("Key ring item: {}", item);
						}
						break;
				}
			}
			else if (subCommand.equals("cheer"))
			{
				addCheerer();
			}
		}
	}

	@Subscribe(priority = 100)
	private void onClientShutdown(ClientShutdown e)
	{
		questBankManager.saveBankToConfig();
	}

	public void refreshBank()
	{
		clientThread.invokeLater(() -> questBankManager.refreshBankTab());
	}

	public List<BankTabItems> getPluginBankTagItemsForSections()
	{
		return questBankManager.getBankTagService().getPluginBankTagItemsForSections(false);
	}

	public boolean isBankTabOpen()
	{
		return questBankTabInterface.isQuestTabActive();
	}

	public @Nullable QuestHelper getSelectedQuest()
	{
		return questManager.getSelectedQuest();
	}

	public Map<String, QuestHelper> getBackgroundHelpers()
	{
		return questManager.backgroundHelpers;
	}

	public Map<QuestHelperQuest, List<ItemRequirement>> getItemRequirements()
	{
		return questManager.itemRequirements;
	}

	public Map<QuestHelperQuest, List<ItemRequirement>> getItemRecommended()
	{
		return questManager.itemRecommended;
	}

	public List<Integer> itemsToTag()
	{
		return questBankManager.getBankTagService().itemsToTag();
	}

	private void addCheerer()
	{
		Cheerer.activateCheerer(client, chatMessageManager);
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		int widgetIndex = event.getActionParam0();
		int widgetID = event.getActionParam1();

		Menu menu = client.getMenu();
		MenuEntry[] menuEntries = menu.getMenuEntries();
		String option = event.getOption();

		String target = Text.removeTags(event.getTarget());

		questMenuHandler.setupQuestMenuOptions(menuEntries, widgetIndex, widgetID, target, option);
	}

	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		if (config.showFan() && chatMessage.getType() == ChatMessageType.GAMEMESSAGE)
		{
			if (chatMessage.getMessage().contains("Congratulations! Quest complete!") ||
				chatMessage.getMessage().contains("you've completed a quest"))
			{
				addCheerer();
			}
		}
		if (config.autoStartQuests() && chatMessage.getType() == ChatMessageType.GAMEMESSAGE && questManager.getSelectedQuest() == null)
		{
			var cleanedMessage = Text.removeTags(client.macroExpand(chatMessage.getMessage()));
			var matcher = NEW_QUEST_REGEX.matcher(cleanedMessage);
			if (matcher.matches()) {
				var questName = matcher.group("questName");
				questMenuHandler.startUpQuest(questName);
			}
		}
	}

	/**
	 * Allows other plugins to start ANY helper via a {@link PluginMessage},
	 * mirroring the plugin message convention Quest Helper already uses to
	 * integrate with other plugins (e.g. Shortest Path).
	 * <p>
	 * The lookup goes through the same generic path as the sidebar and quest
	 * list, so every registered helper type works: quests, miniquests,
	 * achievement diaries, skill helpers, generic helpers, and player-made
	 * quests. Post a message with namespace "questhelper", name "start", and
	 * a "quest" entry in the data map containing the helper's display name:
	 * </p>
	 * The data map must also carry a "source" entry with the requesting
	 * plugin's display name; the start is announced in the player's chat so
	 * it is always visible which plugin triggered it.
	 * <pre>{@code
	 * eventBus.post(new PluginMessage("questhelper", "start",
	 * 	Map.of("quest", "Dragon Slayer I", "source", "<My Plugin>")));
	 * eventBus.post(new PluginMessage("questhelper", "start",
	 * 	Map.of("quest", "Ardougne Elite Diary", "source", "<My Plugin>")));
	 * eventBus.post(new PluginMessage("questhelper", "start",
	 * 	Map.of("quest", "Herb run", "source", "<My Plugin>")));
	 * eventBus.post(new PluginMessage("questhelper", "start",
	 * 	Map.of("quest", "Agility", "source", "<My Plugin>")));
	 * }</pre>
	 *
	 * @param event The plugin message posted by another plugin.
	 */
	@Subscribe
	public void onPluginMessage(PluginMessage event)
	{
		if (!"questhelper".equals(event.getNamespace()) || !"start".equals(event.getName()))
		{
			return;
		}

		Object quest = event.getData().get("quest");
		Object source = event.getData().get("source");
		if (!(quest instanceof String) || !(source instanceof String))
		{
			log.debug("Ignoring quest helper start plugin message with invalid quest or source payload: {} (source {})", quest, source);
			return;
		}

		clientThread.invokeLater(() ->
		{
			chatMessageManager.queue(QueuedMessage.builder()
				.type(ChatMessageType.GAMEMESSAGE)
				.runeLiteFormattedMessage("Quest Helper for " + quest + " started, requested by " + source + ".")
				.build());
			questMenuHandler.startUpQuest((String) quest);
		});
	}

	public void displayPanel()
	{
		SwingUtilities.invokeLater(() -> {
			clientToolbar.openPanel(navButton);
		});
	}

	private void scanAndInstantiate()
	{
		for (QuestHelperQuest qhq : QuestHelperQuest.values())
		{
			instantiate(qhq);
		}
	}

	private void instantiate(QuestHelperQuest quest)
	{
		QuestHelper questHelper = quest.getQuestHelper();

		Module questModule = (Binder binder) ->
		{
			binder.bind(QuestHelper.class).toInstance(questHelper);
			binder.install(questHelper);
		};
		Injector questInjector = RuneLite.getInjector().createChildInjector(questModule);
		injector.injectMembers(questHelper);
		questHelper.setInjector(questInjector);
		questHelper.setQuest(quest);
		questHelper.setConfig(config);
		questHelper.setQuestHelperPlugin(this);

		log.debug("Loaded quest helper {}", quest.name());
	}

    public void saveSidebarOrder(QuestHelper currentQuest, List<Integer> newOrderIds)
    {
		if (currentQuest == null || currentQuest.getQuest() == null) return;
		configManager.setRSProfileConfiguration(QuestHelperConfig.QUEST_HELPER_GROUP, QuestHelperConfig.QUEST_HELPER_SIDEBAR_ORDER_KEY_START + currentQuest.getQuest().name(), newOrderIds);
    }

	public List<Integer> loadSidebarOrder(QuestHelper currentQuest)
	{
		if (currentQuest == null || currentQuest.getQuest() == null) return null;
		String order = configManager.getRSProfileConfiguration(QuestHelperConfig.QUEST_HELPER_GROUP,
				QuestHelperConfig.QUEST_HELPER_SIDEBAR_ORDER_KEY_START + currentQuest.getQuest().name());
		if (order == null) return null;
		order = order.trim();
		order = order.substring(1, order.length() - 1);
		return Arrays.stream(order.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.map(Integer::parseInt)
				.collect(Collectors.toList());
	}

	public void resetSidebarOrderForSection(QuestHelper currentQuest, List<Integer> sectionIds)
	{
		if (currentQuest == null || currentQuest.getQuest() == null || sectionIds == null || sectionIds.isEmpty())
		{
			return;
		}

		List<Integer> currentOrder = loadSidebarOrder(currentQuest);
		if (currentOrder == null || currentOrder.isEmpty())
		{
			return;
		}

		// Remove all IDs belonging to this section from the order
		List<Integer> updatedOrder = currentOrder.stream()
			.filter(id -> !sectionIds.contains(id))
			.collect(Collectors.toList());

		// If the order is now empty, remove the config entry (set to null) to use default order
		// Otherwise save the updated order
		if (updatedOrder.isEmpty())
		{
			configManager.unsetRSProfileConfiguration(QuestHelperConfig.QUEST_HELPER_GROUP,
				QuestHelperConfig.QUEST_HELPER_SIDEBAR_ORDER_KEY_START + currentQuest.getQuest().name());
		}
		else
		{
			saveSidebarOrder(currentQuest, updatedOrder);
		}
		questManager.startUpQuest(currentQuest, true);
	}
}
