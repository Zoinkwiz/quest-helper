/*
 * Copyright (c) 2022, Zoinkwiz <https://github.com/Zoinkwiz>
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
package com.questhelper.statemanagement;

import com.questhelper.collections.KeyringCollection;
import com.questhelper.domain.AccountType;
import com.questhelper.managers.QuestContainerManager;
import com.questhelper.runeliteobjects.extendedruneliteobjects.QuestCompletedWidget;
import lombok.Getter;
import lombok.NonNull;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.RuneScapeProfileType;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ServerNpcLoot;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Singleton
public class PlayerStateManager
{
	private final KeyringCollection[] keyringKeys = KeyringCollection.values();

	private static final Pattern KEYRING_MESSAGE = Pattern.compile("You (add|remove) the (.+?) (?:to|from) your key ring\\.");

	// Inventory as of the end of the last game tick, and a key ring message whose key name fits more than one key
	private Item[] lastInventory = new Item[0];
	private Item[] pendingKeyringInventory;
	private List<KeyringCollection> pendingKeyringCandidates;
	private boolean pendingKeyringAdd;

	@Inject
	Client client;

	@Inject
	ConfigManager configManager;

	@Inject
	QuestCompletedWidget playerQuestCompleteWidget;

	WorldPoint lastPlayerPos = null;

	private boolean loggedInStateKnown = false;
	private RuneScapeProfileType worldType;

	/**
	 * The type of the logged in account (e.g. ironman, hardcore ironman)
	 * Quest helpers should use this value when building their requirements instead of fetching the value themselves.
	 */
	@Getter
	private @NonNull AccountType accountType = AccountType.NORMAL;

	public void startUp()
	{
		AchievementDiaryStepManager.setup(configManager);
	}

	public void shutDown()
	{
	}

	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		if (chatMessage.getType() != ChatMessageType.GAMEMESSAGE) return;
		Matcher keyringMessage = KEYRING_MESSAGE.matcher(chatMessage.getMessage());
		if (keyringMessage.find())
		{
			boolean add = keyringMessage.group(1).equals("add");
			String keyName = keyringMessage.group(2);
			List<KeyringCollection> candidates = new ArrayList<>();
			for (var keyringKey : keyringKeys)
			{
				if (keyringKey.chatboxText().equalsIgnoreCase(keyName))
				{
					candidates.add(keyringKey);
				}
			}
			if (candidates.size() == 1)
			{
				setKeyOnKeyRing(candidates.get(0), add);
			}
			else if (candidates.size() > 1)
			{
				// Several keys share this name in chat: see which one leaves (or enters) the inventory on the next tick
				pendingKeyringCandidates = candidates;
				pendingKeyringAdd = add;
				pendingKeyringInventory = lastInventory;
			}
		}
		else if (chatMessage.getMessage().contains("Achievement Diary Stage Task - "))
		{
			AchievementDiaryStepManager.check(client);
		}
	}

	private void setKeyOnKeyRing(KeyringCollection keyringKey, boolean onKeyRing)
	{
		keyringKey.setHasKeyOnKeyRing(configManager, onKeyRing);
		if (onKeyRing)
		{
			QuestContainerManager.getKeyRingData().add(client.getTickCount(), keyringKey.getItemID(), 1);
		}
		else
		{
			QuestContainerManager.getKeyRingData().removeByItemID(client.getTickCount(), keyringKey.getItemID());
		}
	}

	private static int count(Item[] items, int itemId)
	{
		int n = 0;
		for (Item item : items)
		{
			if (item.getId() == itemId)
			{
				n += item.getQuantity();
			}
		}
		return n;
	}

	private void resolvePendingKeyringMessage(Item[] inventoryNow)
	{
		if (pendingKeyringCandidates == null)
		{
			return;
		}
		KeyringCollection match = null;
		for (var candidate : pendingKeyringCandidates)
		{
			int before = count(pendingKeyringInventory, candidate.getItemID());
			int now = count(inventoryNow, candidate.getItemID());
			if (pendingKeyringAdd ? now < before : now > before)
			{
				match = candidate;
				break;
			}
		}
		if (match != null)
		{
			setKeyOnKeyRing(match, pendingKeyringAdd);
		}
		pendingKeyringCandidates = null;
		pendingKeyringInventory = null;
	}

	@Subscribe
	public void onGameTick(GameTick gameTick)
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		Item[] inventoryNow = inventory == null ? new Item[0] : inventory.getItems();
		resolvePendingKeyringMessage(inventoryNow);
		lastInventory = inventoryNow;

		Player player = client.getLocalPlayer();
		if (player != null)
		{
			WorldPoint newPos = player.getWorldLocation();
			if (newPos != null && lastPlayerPos != null)
			{
				if (newPos.distanceTo(lastPlayerPos) != 0)
				{
					playerQuestCompleteWidget.close(client);
				}
			}
			lastPlayerPos = newPos;

			AchievementDiaryStepManager.check(client);
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (event.getVarbitId() == VarbitID.IRONMAN) {
			var newAccountType = AccountType.get(event.getValue());
			if (newAccountType == null) {
				// The account type value is invalid, leave previous account type as is
				return;
			}

			accountType = newAccountType;
		}
	}


	public String getPlayerName()
	{
		if (client.getLocalPlayer() == null)
		{
			return null;
		}
		return client.getLocalPlayer().getName();
	}

	public void loadInitialStateFromConfig()
	{
		if (loggedInStateKnown)
		{
			return;
		}

		var localPlayer = client.getLocalPlayer();
		if (localPlayer != null && localPlayer.getName() != null)
		{
			loggedInStateKnown = true;
			loadState();
		}
	}

	private void loadState()
	{
		// Only re-load from config if loading from a new profile
		if (!RuneScapeProfileType.getCurrent(client).equals(worldType))
		{
			// Load key ring state from config
			loadKeyRingFromConfig();
		}
	}

	private void loadKeyRingFromConfig()
	{
		var keys = new ArrayList<Item>();

		for (var keyringKey : keyringKeys)
		{
			if (keyringKey.hasKeyOnKeyRing(configManager))
			{
				keys.add(new Item(keyringKey.getItemID(), 1));
			}
		}

		QuestContainerManager.getKeyRingData().update(client.getTickCount(), keys.toArray(new Item[0]));
	}

	public void emptyState()
	{
		worldType = null;
	}

	public void setUnknownInitialState()
	{
		loggedInStateKnown = false;
	}

	@Subscribe
	public void onServerNpcLoot(ServerNpcLoot event)
	{
		AchievementDiaryStepManager.onServerNpcLoot(event);
	}
}
