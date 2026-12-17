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
package com.questhelper.helpers.quests.theeyesofglouphrie;

import com.google.inject.Inject;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.steps.DetailedOwnerStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.NpcStep;
import com.questhelper.steps.ObjectStep;
import com.questhelper.steps.QuestStep;
import com.questhelper.steps.WidgetStep;
import com.questhelper.steps.widget.WidgetDetails;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.gameval.*;
import net.runelite.api.widgets.Widget;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;

import java.util.*;

public class PuzzleStep extends DetailedOwnerStep
{
	@Inject
	protected EventBus eventBus;

	@Inject
	protected Client client;

	WidgetStep clickAnswer1, insertDisc, clickDiscHole, clickDiscHole2, clickDiscHole3, clickDiscHole4, clickAnswer2;

	ObjectStep solvePuzzle, getPieces;

	// Oaknock's exchanger: which discs to put in, and the clicks to do it
	private static final String GET_PIECES_TEXT = "Swap in your pieces for the indicated pieces. You can also drop the discs then talk to Brimstail for more tokens.";
	WidgetStep exchangePickDisc, exchangeInsertDisc, exchangeConfirm, exchangeTake, exchangeCancel;
	NpcStep getMoreDiscs;
	DetailedQuestStep exchangeWait;
	private List<Integer> offerAtClick = new ArrayList<>(); // the offer showing when exchange was clicked
	private int ticksSinceExchange;
	private String exchangeAdviceKey = "";
	private DiscSolver.Advice exchangeAdvice;
	private List<Integer> exchangePlan;
	private DiscSolver.Advice exchangePlanAdvice;
	private final List<Integer> exchangeInserted = new ArrayList<>(); // discs only leave the inventory at the exchange
	private boolean exchanged;

	Item[] currentInv;

	public PuzzleStep(QuestHelper questHelper)
	{
		super(questHelper, "Insert and swap discs to make the sum indicated on the machine.");
	}

	@Override
	public void startUp()
	{
		super.startUp();
		updateSteps();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		updateSteps();
	}

	@Override
	public void updateSteps()
	{
		if (!exchangerOpen())
		{
			exchangePlan = null;
			exchangeInserted.clear();
			exchanged = false;
		}
		guideMachine();
	}

	/**
	 * Works out which of your discs go in which slot (searching every combination, so it finds a way whenever
	 * your discs allow one), then guides each click. When your discs can't do it yet, the exchanger steps take over.
	 */
	private void guideMachine()
	{
		if (currentInv == null)
		{
			ItemContainer side = client.getItemContainer(InventoryID.EYEGLO_INV_SIDE);
			if (side != null)
			{
				currentInv = side.getItems();
			}
		}
		boolean unlocked = client.getVarbitValue(VarbitID.EYEGLO_MACHINE_BROKEN) == 2;
		if (!unlocked && client.getVarbitValue(VarbitID.EYEGLO_UNLOCK_VAL) == client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_1))
		{
			startUpStep(clickAnswer1);
			return;
		}
		if (unlocked && client.getVarbitValue(VarbitID.EYEGLO_OPERATE1_VAL) == client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_2)
			&& client.getVarbitValue(VarbitID.EYEGLO_OPERATE2_VAL) == client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_3)
			&& client.getVarbitValue(VarbitID.EYEGLO_OPERATE3_VAL) == client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_4))
		{
			startUpStep(clickAnswer2);
			return;
		}
		List<Integer> discs = inventoryDiscs();
		List<DiscSolver.Part> parts = machineParts();
		List<List<Integer>> plan = parts.isEmpty() || discs.isEmpty() ? null : DiscSolver.assign(discs, parts);
		if (plan == null)
		{
			guideExchange();
			return;
		}
		Widget machine = client.getWidget(unlocked ? InterfaceID.EyegloGnomeMachineUnlocked.MACHINE_UNLOACKED_BACKGROUND
			: InterfaceID.EyegloGnomeMachineLocked.GNOME_MACHINE_BACKGROUND_LOCKED);
		if (machine == null || machine.isHidden())
		{
			List<String> lines = new ArrayList<>();
			List<ItemRequirement> reqs = new ArrayList<>();
			for (int i = 0; i < parts.size(); i++)
			{
				lines.add(parts.get(i).label + ": " + DiscSolver.names(plan.get(i)));
				for (int id : plan.get(i))
				{
					reqs.add(new ItemRequirement(DiscSolver.name(id), id));
				}
			}
			solvePuzzle.setText((exchangerOpen() ? "You have the discs you need: close the exchanger and use the machine. " : "Use the machine and put in ")
				+ String.join("; ", lines) + ".");
			solvePuzzle.emptyRequirements();
			solvePuzzle.addItemRequirements(reqs);
			startUpStep(solvePuzzle);
			return;
		}
		int held = client.getVarpValue(VarPlayerID.EYEGLO_COIN_SELECTED);
		for (int i = 0; i < parts.size(); i++)
		{
			if (plan.get(i).contains(held))
			{
				WidgetStep slot = slotStep(parts.get(i).label);
				slot.setText("Click the " + slotName(parts.get(i).label) + " to put the " + DiscSolver.name(held) + " in.");
				startUpStep(slot);
				return;
			}
		}
		int next = plan.get(0).get(0);
		insertDisc.setText("Click the " + DiscSolver.name(next) + " (for the " + slotName(parts.get(0).label) + ").");
		insertDisc.emptyRequirements();
		insertDisc.setWidgetDetails(currentInv != null ? getClickableItems(new ArrayList<>(), List.of(next)) : new ArrayList<>());
		startUpStep(insertDisc);
	}

	private WidgetStep slotStep(String part)
	{
		switch (part)
		{
			case "Top":
				return clickDiscHole2;
			case "Middle":
				return clickDiscHole3;
			case "Bottom":
				return clickDiscHole4;
			default:
				return clickDiscHole;
		}
	}

	private static String slotName(String part)
	{
		return part.equals("Front panel") ? "slot" : part.toLowerCase() + " slot";
	}

	private List<Integer> inventoryDiscs()
	{
		List<Integer> discs = new ArrayList<>();
		ItemContainer inv = client.getItemContainer(InventoryID.INV);
		if (inv != null)
		{
			for (Item it : inv.getItems())
			{
				if (DiscSolver.isDisc(it.getId()))
				{
					for (int q = 0; q < Math.max(1, it.getQuantity()); q++)
					{
						discs.add(it.getId());
					}
				}
			}
		}
		return discs;
	}

	@Override
	public void setupSteps()
	{
		solvePuzzle = new ObjectStep(getQuestHelper(), ObjectID.EYEGLO_GNOME_MACHINE_02_MULTILOC, new WorldPoint(2390, 9826, 0), "Put in the correct pieces.");
		getPieces = new ObjectStep(getQuestHelper(), ObjectID.EYEGLO_CHANGE_MACHINE_MULTILOC, new WorldPoint(2391, 9826, 0), "Swap in" +
				" your pieces for the indicated pieces. You can also drop the discs then talk to Brimstail for more tokens.");
		exchangePickDisc = new WidgetStep(getQuestHelper(), "Click the disc to put into the exchanger.", InterfaceID.EyegloSide.INV_LAYER);
		exchangePickDisc.setShouldOverlayWidget(true);
		exchangeInsertDisc = new WidgetStep(getQuestHelper(), "Click the slot to put the disc in.", InterfaceID.EyegloChangeMachine.EXCHANGE_COINSLOT);
		exchangeInsertDisc.setShouldOverlayWidget(true);
		exchangeConfirm = new WidgetStep(getQuestHelper(), "Click the double arrows to exchange.", InterfaceID.EyegloChangeMachine.EXCHANGE_BUTTON);
		exchangeConfirm.setShouldOverlayWidget(true);
		exchangeTake = new WidgetStep(getQuestHelper(), "Click the green tick to accept the new discs.", InterfaceID.EyegloChangeMachine.TAKE_BUTTON);
		exchangeTake.setShouldOverlayWidget(true);
		exchangeCancel = new WidgetStep(getQuestHelper(), "A wrong disc is in the exchanger. Click the red X to get your discs back.", InterfaceID.EyegloChangeMachine.EXCHANGE_CANCEL);
		exchangeCancel.setShouldOverlayWidget(true);
		exchangeWait = new DetailedQuestStep(getQuestHelper(), "Waiting for the exchanger's offer...");
		getMoreDiscs = new NpcStep(getQuestHelper(), new int[]{NpcID.GNOME_BRIMSTAIL_CUTSCENE, NpcID.GNOME_BRIMSTAIL_2OP}, new WorldPoint(2410, 9818, 0),
			"Talk to Brimstail for more discs.");
		getMoreDiscs.addDialogStep("I can't work out what to do with these discs!");
		getMoreDiscs.addDialogStep("I think Oaknock's machine is now unlocked, what do I do now?");
		clickAnswer1 = new WidgetStep(getQuestHelper(), "Click the submit button.", InterfaceID.EyegloGnomeMachineLocked.ARROW_MIDDLE);
		clickAnswer1.setShouldOverlayWidget(true);
		clickAnswer2 = new WidgetStep(getQuestHelper(), "Click the submit button.", InterfaceID.EyegloGnomeMachineUnlocked.CORRECT);
		clickAnswer2.setShouldOverlayWidget(true);
		insertDisc = new WidgetStep(getQuestHelper(), "Insert the correct discs.", InterfaceID.EyegloGnomeMachineLocked.UNLOCK_COMP_INSERT);
		insertDisc.setShouldOverlayWidget(true);
		clickDiscHole = new WidgetStep(getQuestHelper(), "Insert the disc.", InterfaceID.EyegloGnomeMachineLocked.UNLOCK_COMP_INSERT);
		clickDiscHole.setShouldOverlayWidget(true);
		clickDiscHole2 = new WidgetStep(getQuestHelper(), "Insert the disc.", InterfaceID.EyegloGnomeMachineUnlocked.SET_1_COINSLOT);
		clickDiscHole2.setShouldOverlayWidget(true);
		clickDiscHole3 = new WidgetStep(getQuestHelper(), "Insert the disc.", InterfaceID.EyegloGnomeMachineUnlocked.SET_2_COINSLOT);
		clickDiscHole3.setShouldOverlayWidget(true);
		clickDiscHole4 = new WidgetStep(getQuestHelper(), "Insert the disc.", InterfaceID.EyegloGnomeMachineUnlocked.SET_3_COINSLOT);
		clickDiscHole4.setShouldOverlayWidget(true);
	}

	public List<WidgetDetails> getClickableItems(List<WidgetDetails> ids, List<Integer> items)
	{
		for (int j = 0; j < currentInv.length; j++)
		{
			if (items.contains(currentInv[j].getId()))
			{
				ids.add(new WidgetDetails(InterfaceID.EYEGLO_SIDE, 0, j));
			}
		}
		return ids;
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.EYEGLO_INV_SIDE)
		{
			ItemContainer container = event.getItemContainer();
			currentInv = container.getItems();
		}
	}

	private boolean exchangerOpen()
	{
		Widget w = client.getWidget(InterfaceID.EyegloChangeMachine.UNIVERSE);
		return w != null && !w.isHidden();
	}

	/** The parts of the machine still to fill: how many discs each takes and what they must add up to. */
	private List<DiscSolver.Part> machineParts()
	{
		List<DiscSolver.Part> parts = new ArrayList<>();
		if (client.getVarbitValue(VarbitID.EYEGLO_MACHINE_BROKEN) != 2)
		{
			int target = client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_1);
			if (client.getVarbitValue(VarbitID.EYEGLO_UNLOCK_VAL) != target)
			{
				parts.add(new DiscSolver.Part("Front panel", 1, target));
			}
			return parts;
		}
		int[] targets = {client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_2), client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_3),
			client.getVarbitValue(VarbitID.EYEGLO_COIN_VALUE_4)};
		int[][] slots = {
			{client.getVarpValue(VarPlayerID.EYEGLO_OPERATE1_A)},
			{client.getVarpValue(VarPlayerID.EYEGLO_OPERATE2_A), client.getVarpValue(VarPlayerID.EYEGLO_OPERATE2_B)},
			{client.getVarpValue(VarPlayerID.EYEGLO_OPERATE3_A), client.getVarpValue(VarPlayerID.EYEGLO_OPERATE3_B),
				client.getVarpValue(VarPlayerID.EYEGLO_OPERATE3_C)}};
		String[] names = {"Top", "Middle", "Bottom"};
		for (int p = 0; p < 3; p++)
		{
			int count = slots[p].length;
			int sum = targets[p];
			for (int id : slots[p])
			{
				if (DiscSolver.isDisc(id))
				{
					count--;
					sum -= DiscSolver.value(id);
				}
			}
			if (count > 0 && sum > 0)
			{
				parts.add(new DiscSolver.Part(names[p], count, sum));
			}
		}
		return parts;
	}

	/** Gets the missing discs from the exchanger: which discs to put in, then each click. */
	private void guideExchange()
	{
		List<Integer> discs = new ArrayList<>();
		ItemContainer inv = client.getItemContainer(InventoryID.INV);
		if (inv != null)
		{
			for (Item it : inv.getItems())
			{
				if (DiscSolver.isDisc(it.getId()))
				{
					for (int q = 0; q < Math.max(1, it.getQuantity()); q++)
					{
						discs.add(it.getId());
					}
				}
			}
		}
		List<DiscSolver.Part> parts = machineParts();
		StringBuilder key = new StringBuilder(discs.toString());
		for (DiscSolver.Part p : parts)
		{
			key.append('|').append(p.count).append('=').append(p.sum);
		}
		if (!key.toString().equals(exchangeAdviceKey))
		{
			exchangeAdviceKey = key.toString();
			exchangeAdvice = discs.isEmpty() || parts.isEmpty() ? null : DiscSolver.bestExchange(discs, parts);
		}
		DiscSolver.Advice advice = exchangeAdvice;
		if (parts.isEmpty() || (!discs.isEmpty() && DiscSolver.assign(discs, parts) != null))
		{
			getPieces.setText(GET_PIECES_TEXT);
			startUpStep(getPieces);
			return;
		}
		int needed = 0;
		for (DiscSolver.Part p : parts)
		{
			needed += p.sum;
		}
		int have = DiscSolver.total(discs);
		if (have < needed)
		{
			getMoreDiscs.setText("Your discs are worth " + have + " in total, but the machine needs " + needed
				+ ". Talk to Brimstail for more discs.");
			startUpStep(getMoreDiscs);
			return;
		}
		if (advice == null)
		{
			getMoreDiscs.setText("Your discs can't make the sums, even with the exchanger. Talk to Brimstail for more discs"
				+ " (if he won't give you any, drop the discs and talk to him again).");
			startUpStep(getMoreDiscs);
			return;
		}
		if (!exchangerOpen())
		{
			getPieces.setText("Use Oaknock's exchanger and put in the " + DiscSolver.names(advice.insert) + ". Keep exchanging until it offers "
				+ wantedText(advice) + ", then accept." + (advice.finishes ? "" : " That gets you closer; you'll need to exchange again after."));
			startUpStep(getPieces);
			return;
		}
		if (exchanged)
		{
			List<Integer> offer = exchangeOffer();
			// the offer takes a tick or two to show (and the old one stays until the new one arrives): don't judge it yet
			if ((offer.isEmpty() || offer.equals(offerAtClick)) && ticksSinceExchange++ < 3)
			{
				startUpStep(exchangeWait);
				return;
			}
			DiscSolver.Advice planned = exchangePlanAdvice != null ? exchangePlanAdvice : advice;
			if (offer.isEmpty() || planned.wanted.contains(DiscSolver.sorted(offer)))
			{
				exchangeTake.setText(offer.isEmpty() ? "Click the green tick to accept the new discs."
					: "That's the one: click the green tick to accept the " + DiscSolver.names(offer) + ".");
				startUpStep(exchangeTake);
			}
			else
			{
				exchangeConfirm.setText("Not what's needed. Click the double arrows to exchange again ("
					+ String.format("%.0f%%", planned.chance * 100) + " chance each time of " + wantedText(planned) + ").");
				startUpStep(exchangeConfirm);
			}
			return;
		}
		if (exchangePlan == null || exchangeInserted.isEmpty())
		{
			exchangePlan = new ArrayList<>(advice.insert);
			exchangePlanAdvice = advice;
		}
		List<Integer> remaining = new ArrayList<>(exchangePlan);
		for (int d : exchangeInserted)
		{
			if (!remaining.remove(Integer.valueOf(d)))
			{
				startUpStep(exchangeCancel);
				return;
			}
		}
		if (remaining.isEmpty())
		{
			exchangeConfirm.setText("Click the double arrows to exchange.");
			startUpStep(exchangeConfirm);
			return;
		}
		int held = client.getVarpValue(VarPlayerID.EYEGLO_COIN_SELECTED);
		if (remaining.contains(held))
		{
			exchangeInsertDisc.setText("Click the slot to put the " + DiscSolver.name(held) + " in.");
			startUpStep(exchangeInsertDisc);
			return;
		}
		int next = remaining.get(0);
		exchangePickDisc.setText("Click the " + DiscSolver.name(next) + ".");
		if (currentInv != null)
		{
			exchangePickDisc.setWidgetDetails(getClickableItems(new ArrayList<>(), List.of(next)));
		}
		startUpStep(exchangePickDisc);
	}

	private static String wantedText(DiscSolver.Advice advice)
	{
		if (advice.wanted.size() > 3)
		{
			return "one of " + advice.wanted.size() + " useful sets (this tells you when it does)";
		}
		List<String> sets = new ArrayList<>();
		for (List<Integer> w : advice.wanted)
		{
			sets.add(DiscSolver.names(w));
		}
		return String.join(" or ", sets);
	}

	/** The discs the exchanger is offering, read from its output window. */
	private List<Integer> exchangeOffer()
	{
		List<Integer> offer = new ArrayList<>();
		for (int id : new int[]{InterfaceID.EyegloChangeMachine.OUT_0, InterfaceID.EyegloChangeMachine.OUT_1,
			InterfaceID.EyegloChangeMachine.OUT_2, InterfaceID.EyegloChangeMachine.OUT_3})
		{
			Widget w = client.getWidget(id);
			if (w == null || w.isHidden())
			{
				continue;
			}
			if (DiscSolver.isDisc(w.getItemId()))
			{
				offer.add(w.getItemId());
				continue;
			}
			Widget[] kids = w.getDynamicChildren();
			if (kids != null)
			{
				for (Widget k : kids)
				{
					if (k != null && !k.isHidden() && DiscSolver.isDisc(k.getItemId()))
					{
						offer.add(k.getItemId());
					}
				}
			}
		}
		return offer;
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() == ChatMessageType.GAMEMESSAGE && event.getMessage().contains("does not appear to accept these discs"))
		{
			// the discs came straight back out
			exchanged = false;
			exchangeInserted.clear();
			exchangePlan = null;
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (!exchangerOpen())
		{
			return;
		}
		int widget = event.getParam1();
		if (widget == InterfaceID.EyegloChangeMachine.EXCHANGE_COINSLOT)
		{
			int held = client.getVarpValue(VarPlayerID.EYEGLO_COIN_SELECTED);
			if (DiscSolver.isDisc(held))
			{
				exchangeInserted.add(held);
			}
		}
		else if (widget == InterfaceID.EyegloChangeMachine.EXCHANGE_BUTTON)
		{
			exchanged = !exchangeInserted.isEmpty();
			offerAtClick = exchangeOffer();
			ticksSinceExchange = 0;
		}
		else if (widget == InterfaceID.EyegloChangeMachine.TAKE_BUTTON || widget == InterfaceID.EyegloChangeMachine.EXCHANGE_CANCEL)
		{
			exchanged = false;
			exchangeInserted.clear();
			exchangePlan = null;
		}
	}

	@Override
	public Collection<QuestStep> getSteps()
	{
		return Arrays.asList(solvePuzzle, getPieces, clickAnswer1, clickAnswer2, insertDisc, clickDiscHole, clickDiscHole2, clickDiscHole3, clickDiscHole4,
			exchangePickDisc, exchangeInsertDisc, exchangeConfirm, exchangeTake, exchangeCancel, getMoreDiscs, exchangeWait);
	}
}
