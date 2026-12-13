/*
 * Copyright (c) 2021, Zoinkwiz <https://github.com/Zoinkwiz>
 * All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *     list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *     this list of conditions and the following disclaimer in the documentation
 *     and/or other materials provided with the distribution.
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
package com.questhelper.bank.banktab;

import com.questhelper.QuestHelperPlugin;
import com.questhelper.panel.PanelDetails;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.item.ItemRequirements;
import com.questhelper.requirements.item.KeyringRequirement;
import com.questhelper.requirements.util.LogicType;
import net.runelite.api.Client;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
public class QuestHelperBankTagService
{
	@Inject
	private QuestHelperPlugin plugin;

	@Inject
	private Client client;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	ArrayList<Integer> taggedItems;

	ArrayList<Integer> taggedItemsForBank;

	int lastTickUpdated = 0;

	private final String RECOMMENDED_TAB_NAME = "Recommended items";

	public ArrayList<Integer> itemsToTag()
	{
		if (client.getTickCount() <= lastTickUpdated)
		{
			return taggedItems;
		}

		lastTickUpdated = client.getTickCount();

		return getItemsFromTabs();
	}

	private ArrayList<Integer> getItemsFromTabs()
	{
		ArrayList<BankTabItems> sortedItems = getPluginBankTagItemsForSections(true);

		if (sortedItems == null)
		{
			return null;
		}

		taggedItemsForBank = new ArrayList<>();

		sortedItems.stream()
				.map(BankTabItems::getItems)
				.flatMap(Collection::stream)
				.map(BankTabItem::getItemIDs)
				.flatMap(Collection::stream)
				.filter(Objects::nonNull) // filter non-null just in case any Integer get in the list
				.filter(id -> !taggedItemsForBank.contains(id))
				.forEach(taggedItemsForBank::add);
		return taggedItemsForBank;
	}

	public ArrayList<BankTabItems> getPluginBankTagItemsForSections(boolean onlyGetMissingItems)
	{
		ArrayList<BankTabItems> newList = new ArrayList<>();

		List<PanelDetails> questSections = plugin.getSelectedQuest().getPanels();

		if (questSections == null || questSections.isEmpty())
		{
			return newList;
		}

		if (!plugin.getConfig().hideRecommendedItems())
		{
			List<ItemRequirement> recommendedItems = plugin.getSelectedQuest().getItemRecommended();
			if (recommendedItems != null)
			{
				recommendedItems = recommendedItems.stream()
					.filter(Objects::nonNull)
					.filter(i -> (!onlyGetMissingItems || !i.checkWithAllContainers()) && i.shouldDisplayText(plugin.getClient()))
					.collect(Collectors.toList());
			}

			if (recommendedItems != null && !recommendedItems.isEmpty())
			{
				BankTabItems pluginItems = new BankTabItems(RECOMMENDED_TAB_NAME);
				// Here we specify getItems to avoid a double 'Recommended' title
				recommendedItems.forEach(item -> getItemsFromRequirement(pluginItems.getItems(), item, item));
				newList.add(pluginItems);
			}
		}

		List<PanelDetails> shouldShowSections = questSections.stream()
			.filter(panelDetail -> panelDetail.getHideCondition() == null ||
				!panelDetail.getHideCondition().check(plugin.getClient()))
			.collect(Collectors.toList());

		for (PanelDetails questSection : shouldShowSections)
		{
			List<ItemRequirement> items = new ArrayList<>();
			if (questSection.getRequirements() != null)
			{
				items = questSection.getRequirements()
					.stream()
					.filter(ItemRequirement.class::isInstance)
					.map(ItemRequirement.class::cast)
					.filter(i -> (!onlyGetMissingItems
						|| !i.checkWithAllContainers())
						&& i.shouldDisplayText(plugin.getClient()))
					.collect(Collectors.toList());
			}
			List<ItemRequirement> recommendedItemsForSection = new ArrayList<>();
			if (questSection.getRecommended() != null && !plugin.getConfig().hideRecommendedItems())
			{
				recommendedItemsForSection = questSection.getRecommended()
					.stream()
					.filter(ItemRequirement.class::isInstance)
					.map(ItemRequirement.class::cast)
					.filter(i -> (!onlyGetMissingItems
						|| !i.checkWithAllContainers())
						&& i.shouldDisplayText(plugin.getClient()))
					.collect(Collectors.toList());
			}

			BankTabItems pluginItems = new BankTabItems(questSection.getHeader());
			items.forEach(item -> getItemsFromRequirement(pluginItems.getItems(), item, item));
			recommendedItemsForSection.forEach(item -> getItemsFromRequirement(pluginItems.getRecommendedItems(), item, item));
			// We don't add the recommended items as they're already used
			if (items.size() > 0)
			{
				newList.add(pluginItems);
			}
		}

		// If none of the sections have anything in it, create a generic require items section
		if (newList.size() == 0 || (newList.size() == 1 && newList.get(0).getName().equals(RECOMMENDED_TAB_NAME)))
		{
			BankTabItems allRequiredItems = new BankTabItems("Required items");
			List<ItemRequirement> allRequired = plugin.getSelectedQuest().getItemRequirements();
			List<ItemRequirement> items;
			if (allRequired != null && allRequired.size() > 0)
			{
				items = allRequired.stream()
					.filter(Objects::nonNull)
					.map(ItemRequirement.class::cast)
					.filter(i -> (!onlyGetMissingItems
				   || !i.check(plugin.getClient()))
				   && i.shouldDisplayText(plugin.getClient()))
					.collect(Collectors.toList());

				items.forEach(item -> getItemsFromRequirement(allRequiredItems.getItems(), item, item));
			}
			newList.add(allRequiredItems);
		}

		return newList;
	}

	private void getItemsFromRequirement(List<BankTabItem> pluginItems, ItemRequirement itemRequirement, ItemRequirement realItem)
	{
		if (itemRequirement instanceof ItemRequirements)
		{
			ItemRequirements itemRequirements = (ItemRequirements) itemRequirement;
			LogicType logicType = itemRequirements.getLogicType();
			ArrayList<ItemRequirement> requirements = itemRequirements.getItemRequirements();
			if (logicType == LogicType.AND)
			{
				requirements.forEach(req -> getItemsFromRequirement(pluginItems, req, req));
			}
			if (logicType == LogicType.OR)
			{
				List<ItemRequirement> itemsWhichPassReq = requirements.stream()
					.filter(r -> r.shouldDisplayText(plugin.getClient()))
					.collect(Collectors.toList());

				if (itemsWhichPassReq.isEmpty())
				{
					getItemsFromRequirement(pluginItems, requirements.get(0).named(itemRequirements.getName()), requirements.get(0));
				}
				else
				{
					ItemRequirement match = itemsWhichPassReq.stream()
						.filter(ItemRequirement::checkWithAllContainers)
						.findFirst()
						.orElse(itemsWhichPassReq.get(0).named(itemRequirements.getName()));

					getItemsFromRequirement(pluginItems, match, match);
				}
			}
		}
		else if (itemRequirement instanceof KeyringRequirement)
		{
			KeyringRequirement keyringRequirement = (KeyringRequirement) itemRequirement;
			var keyringCollection = keyringRequirement.getKeyringCollection();
			var fakeRequirement = keyringRequirement.copy();
			if (keyringCollection.hasKeyOnKeyRing(configManager))
			{
				fakeRequirement.addAlternates(ItemID.FAVOUR_KEY_RING);
				// NOTE: If the key is on your key ring _AND_ in your bank, we will still suggest using the key ring.
				pluginItems.add(new BankTabItem(fakeRequirement, ItemID.FAVOUR_KEY_RING));
			}
			else
			{
				pluginItems.add(makeBankTabItem(fakeRequirement));
			}
		}
		else
		{
			if (itemRequirement.getDisplayItemId() != null || !itemRequirement.getDisplayItemIds().contains(-1))
			{
				if (!addSeparatePieces(pluginItems, realItem))
				{
					pluginItems.add(makeBankTabItem(realItem));
				}
			}
		}
	}

	/**
	 * A requirement such as "3 pieces of black clothing" can be met by several different items.
	 * Show each different piece found in the bank, up to the amount needed, instead of only the first one.
	 * Only one piece per equipment slot is picked, since they all have to be worn at once.
	 *
	 * @return true if separate pieces were added
	 */
	private boolean addSeparatePieces(List<BankTabItem> pluginItems, ItemRequirement item)
	{
		if (item.getQuantity() <= 1 || item.isConsumedItem() || item.getAllIds().size() <= 1)
		{
			return false;
		}

		List<Integer> found = new ArrayList<>();
		List<Integer> usedSlots = new ArrayList<>();
		for (int id : item.getAllIds().stream().distinct().collect(Collectors.toList()))
		{
			if (found.size() >= item.getQuantity())
			{
				break;
			}
			if (!hasItemInBankOrPotionStorage(id))
			{
				continue;
			}
			Integer slot = equipmentSlot(id);
			if (slot != null)
			{
				if (usedSlots.contains(slot))
				{
					continue;
				}
				usedSlots.add(slot);
			}
			found.add(id);
		}
		if (found.size() <= 1)
		{
			return false;
		}

		ItemRequirement onePiece = item.quantity(1);
		for (int id : found)
		{
			pluginItems.add(new BankTabItem(onePiece, id));
		}
		return true;
	}

	private Integer equipmentSlot(int itemId)
	{
		ItemStats stats = itemManager.getItemStats(itemId);
		if (stats == null || !stats.isEquipable() || stats.getEquipment() == null)
		{
			return null;
		}
		return stats.getEquipment().getSlot();
	}

	private BankTabItem makeBankTabItem(ItemRequirement item)
	{
		List<Integer> itemIds = item.getDisplayItemIds();
		Integer displayId = itemIds.stream()
				.filter(this::hasItemInBankOrPotionStorage)
				.findFirst()
				.orElse(item.getAllIds().stream()
						.filter(this::hasItemInBankOrPotionStorage)
						.findFirst()
						.orElse(item.getAllIds().get(0))
				);
		if (displayId == -1 && item.getDisplayItemId() != -1)
		{
			displayId = item.getDisplayItemId();
		}

		return new BankTabItem(item, displayId);
	}

	public boolean hasItemInBankOrPotionStorage(int itemID)
	{
		ItemRequirement tmpReq = new ItemRequirement("tmp", itemID);
		return tmpReq.checkWithAllContainers();
	}
}
