/*
 * Copyright (c) 2026, herrabanani69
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
package com.questhelper.helpers.quests.eadgarsruse;

import com.questhelper.QuestHelperPlugin;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.requirements.Requirement;
import com.questhelper.steps.ObjectStep;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.List;
import lombok.NonNull;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.components.PanelComponent;

/**
 * Times the run to the goutweed crate. The eight walking storeroom guards follow fixed loops, and one click on
 * the crate from the tile just inside the door always runs the same path. A guard catches you when you end a
 * tick on its tile or swap tiles with it, or when you are one or two tiles straight ahead of it while it walks
 * in a straight line (a guard turning a corner doesn't look ahead). This counts down to the next tick on which
 * the whole run, plus searching the crate, stays clear of every guard.
 */
public class GoutweedCrateStep extends ObjectStep
{
	/** The tile just inside the storeroom door, where the guards can't see you. */
	private static final WorldPoint START = new WorldPoint(2861, 10092, 0);
	private static final int FIRST_GUARD_ID = 4148;
	private static final int GUARDS = 8;
	/** Ticks spent at the crate after arriving. */
	private static final int STAND_TICKS = 4;

	/** Each walking guard's patrol, one tile per tick (NPC ids 4148 to 4155). */
	private static final int[][][] LOOPS = {
		{{2854, 10089}, {2853, 10089}, {2852, 10089}, {2851, 10089}, {2850, 10089}, {2850, 10090}, {2850, 10091}, {2850, 10092}, {2851, 10092}, {2852, 10092}, {2853, 10092}, {2854, 10092}, {2855, 10092}, {2856, 10092}, {2857, 10092}, {2858, 10092}, {2859, 10092}, {2859, 10091}, {2859, 10090}, {2859, 10089}, {2858, 10089}, {2857, 10089}, {2856, 10089}, {2855, 10089}},
		{{2855, 10089}, {2854, 10089}, {2853, 10089}, {2852, 10089}, {2851, 10089}, {2850, 10089}, {2850, 10088}, {2850, 10087}, {2850, 10086}, {2851, 10086}, {2852, 10086}, {2853, 10086}, {2854, 10086}, {2855, 10086}, {2855, 10087}, {2855, 10088}},
		{{2856, 10089}, {2855, 10089}, {2855, 10088}, {2855, 10087}, {2855, 10086}, {2856, 10086}, {2857, 10086}, {2858, 10086}, {2859, 10086}, {2859, 10087}, {2859, 10088}, {2859, 10089}, {2858, 10089}, {2857, 10089}},
		{{2852, 10079}, {2852, 10078}, {2851, 10078}, {2850, 10078}, {2850, 10079}, {2850, 10080}, {2850, 10081}, {2850, 10082}, {2850, 10083}, {2850, 10084}, {2850, 10085}, {2850, 10086}, {2851, 10086}, {2852, 10086}, {2853, 10086}, {2854, 10086}, {2854, 10085}, {2854, 10084}, {2854, 10083}, {2854, 10082}, {2853, 10082}, {2852, 10082}, {2852, 10081}, {2852, 10080}},
		{{2862, 10080}, {2863, 10080}, {2862, 10079}, {2861, 10078}, {2860, 10077}, {2861, 10077}, {2862, 10078}, {2863, 10079}, {2864, 10080}, {2864, 10081}, {2864, 10082}, {2864, 10083}, {2864, 10084}, {2864, 10085}, {2863, 10085}, {2862, 10085}, {2861, 10085}, {2861, 10084}, {2861, 10083}, {2861, 10082}, {2861, 10081}, {2861, 10080}},
		{{2850, 10075}, {2851, 10075}, {2852, 10075}, {2853, 10075}, {2853, 10076}, {2853, 10077}, {2854, 10077}, {2855, 10077}, {2855, 10078}, {2855, 10079}, {2855, 10080}, {2855, 10081}, {2855, 10082}, {2854, 10082}, {2853, 10082}, {2852, 10082}, {2852, 10081}, {2852, 10080}, {2852, 10079}, {2852, 10078}, {2851, 10078}, {2850, 10078}, {2850, 10077}, {2850, 10076}},
		{{2855, 10077}, {2855, 10076}, {2856, 10076}, {2857, 10076}, {2858, 10076}, {2858, 10077}, {2858, 10078}, {2858, 10079}, {2858, 10080}, {2858, 10081}, {2858, 10082}, {2857, 10082}, {2856, 10082}, {2855, 10082}, {2855, 10081}, {2855, 10080}, {2855, 10079}, {2855, 10078}},
		{{2863, 10079}, {2862, 10078}, {2861, 10077}, {2860, 10077}, {2861, 10078}, {2862, 10079}, {2863, 10080}, {2862, 10080}, {2861, 10080}, {2861, 10081}, {2861, 10082}, {2861, 10083}, {2861, 10084}, {2861, 10085}, {2862, 10085}, {2863, 10085}, {2864, 10085}, {2864, 10084}, {2864, 10083}, {2864, 10082}, {2864, 10081}, {2864, 10080}}
	};

	/** Where you are at the end of each tick after one click on the crate from START, running. */
	private static final int[][] PATH = {
		{2859, 10092}, {2859, 10090}, {2859, 10088}, {2859, 10086}, {2861, 10086}, {2861, 10084},
		{2861, 10082}, {2861, 10080}, {2861, 10078}, {2860, 10076}, {2858, 10074}
	};

	private final int[] offset = new int[GUARDS];
	private final boolean[] known = new boolean[GUARDS];
	private final WorldPoint[] previous = new WorldPoint[GUARDS];
	private int ticksUntilClick = -1;
	/** Ticks until you reach START (0 when on it), or -1 when too far away to count down. */
	private int ticksToStart = -1;
	private int lastTick = -1;

	public GoutweedCrateStep(QuestHelper questHelper, int objectID, WorldPoint worldPoint, String text, Requirement... requirements)
	{
		super(questHelper, objectID, worldPoint, text, requirements);
	}

	@Override
	public void startUp()
	{
		super.startUp();
		for (int i = 0; i < GUARDS; i++)
		{
			known[i] = false;
			previous[i] = null;
		}
		ticksUntilClick = -1;
		lastTick = -1;
	}

	@Subscribe
	@Override
	public void onGameTick(GameTick event)
	{
		super.onGameTick(event);
		int tick = client.getTickCount();
		if (tick == lastTick)
		{
			return;
		}
		lastTick = tick;
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			if (npc == null)
			{
				continue;
			}
			int guard = npc.getId() - FIRST_GUARD_ID;
			if (guard >= 0 && guard < GUARDS)
			{
				track(guard, npc.getWorldLocation(), tick);
			}
		}
		Player player = client.getLocalPlayer();
		ticksToStart = player == null ? -1 : ticksToReachStart(player.getWorldLocation());
		ticksUntilClick = ticksToStart < 0 ? -1 : findClick(tick, ticksToStart);
	}

	private int knownCount()
	{
		int n = 0;
		for (boolean k : known)
		{
			if (k)
			{
				n++;
			}
		}
		return n;
	}

	/** Keeps track of where each guard is in its loop. A guard that stops for a tick shifts its loop by one. */
	private void track(int guard, WorldPoint now, int tick)
	{
		int[][] loop = LOOPS[guard];
		int length = loop.length;
		if (known[guard])
		{
			if (same(loop[mod(tick - offset[guard], length)], now))
			{
				previous[guard] = now;
				return;
			}
			if (now.equals(previous[guard]) && same(loop[mod(tick - 1 - offset[guard], length)], now))
			{
				offset[guard]++;
				previous[guard] = now;
				return;
			}
		}
		int found = -1;
		int count = 0;
		for (int i = 0; i < length; i++)
		{
			if (same(loop[i], now) && (previous[guard] == null || same(loop[mod(i - 1, length)], previous[guard])))
			{
				found = i;
				count++;
			}
		}
		if (count != 1)
		{
			found = -1;
			count = 0;
			for (int i = 0; i < length; i++)
			{
				if (same(loop[i], now))
				{
					found = i;
					count++;
				}
			}
		}
		if (count == 1)
		{
			offset[guard] = tick - found;
			known[guard] = true;
		}
		else if (count == 0)
		{
			known[guard] = false;
		}
		previous[guard] = now;
	}

	/**
	 * Ticks from now until you reach START when heading to it (0 when on it), or -1 if too far away. The tiles you
	 * cross walking back in after being thrown out are measured; elsewhere it assumes you run two tiles a tick.
	 */
	private static int ticksToReachStart(WorldPoint here)
	{
		if (here.getPlane() != 0 || here.distanceTo2D(START) > 6)
		{
			return -1;
		}
		if (here.equals(START))
		{
			return 0;
		}
		int x = here.getX();
		int y = here.getY();
		if (x == 2865 && (y == 10088 || y == 10089))
		{
			return 3;
		}
		if (x == 2864 && (y == 10090 || y == 10091))
		{
			return 2;
		}
		if (y == 10092 && (x == 2862 || x == 2863))
		{
			return 1;
		}
		return (here.distanceTo2D(START) + 1) / 2;
	}

	/**
	 * Ticks from now until you should click the crate, never before you are on START, or -1 if a guard isn't known
	 * yet or nothing is safe soon.
	 */
	private int findClick(int tick, int arrive)
	{
		if (knownCount() < GUARDS)
		{
			return -1;
		}
		for (int wait = arrive; wait <= arrive + 400; wait++)
		{
			if (runIsClear(tick + 1 + wait))
			{
				return wait;
			}
		}
		return -1;
	}

	/** Whether a run whose first step is on the given tick gets to the crate without being caught. */
	private boolean runIsClear(int firstStep)
	{
		int[] before = {START.getX(), START.getY()};
		for (int i = 0; i < PATH.length + STAND_TICKS; i++)
		{
			int[] at = PATH[Math.min(i, PATH.length - 1)];
			for (int guard = 0; guard < GUARDS; guard++)
			{
				if (catches(guard, firstStep + i, at, before))
				{
					return false;
				}
			}
			before = at;
		}
		return true;
	}

	/** Whether a guard catches you on a tick that you end on 'me' after starting it on 'meBefore'. */
	private boolean catches(int guard, int tick, int[] me, int[] meBefore)
	{
		int[][] loop = LOOPS[guard];
		int[] now = loop[mod(tick - offset[guard], loop.length)];
		int[] was = loop[mod(tick - 1 - offset[guard], loop.length)];
		int[] next = loop[mod(tick + 1 - offset[guard], loop.length)];
		if (equal(me, now) || (equal(me, was) && equal(meBefore, now)))
		{
			return true;
		}
		int dx = now[0] - was[0];
		int dy = now[1] - was[1];
		if ((dx == 0 && dy == 0) || next[0] - now[0] != dx || next[1] - now[1] != dy)
		{
			return false;
		}
		for (int distance = 1; distance <= 2; distance++)
		{
			if (me[0] == now[0] + dx * distance && me[1] == now[1] + dy * distance)
			{
				return true;
			}
		}
		return false;
	}

	private String countdownText(boolean onStart)
	{
		if (knownCount() < GUARDS)
		{
			return "Watching the guards (" + knownCount() + "/" + GUARDS + ")";
		}
		if (ticksToStart < 0)
		{
			return "Stand on the marked tile inside the door";
		}
		if (ticksUntilClick < 0)
		{
			return "No safe moment soon";
		}
		if (onStart && ticksUntilClick == 0)
		{
			return "CLICK THE CRATE";
		}
		return (onStart ? "" : "Go to the marked tile. ") + "Click the crate in " + ticksUntilClick;
	}

	private boolean onStart()
	{
		Player player = client.getLocalPlayer();
		return player != null && START.equals(player.getWorldLocation());
	}

	@Override
	public void makeOverlayHint(PanelComponent panelComponent, QuestHelperPlugin plugin, @NonNull List<String> additionalText, @NonNull List<Requirement> additionalRequirements)
	{
		List<String> lines = new ArrayList<>(additionalText);
		lines.add(countdownText(onStart()));
		super.makeOverlayHint(panelComponent, plugin, lines, additionalRequirements);
	}

	@Override
	public void makeWorldOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		super.makeWorldOverlayHint(graphics, plugin);
		Player player = client.getLocalPlayer();
		if (player == null || player.getWorldLocation().distanceTo2D(START) > 25)
		{
			return;
		}
		boolean onStart = onStart();
		renderTile(graphics, START.getX(), START.getY(), !onStart ? Color.YELLOW : ticksUntilClick == 0 ? Color.GREEN : Color.ORANGE);
		if (ticksToStart >= 0)
		{
			String text = onStart ? countdownText(true) : ticksUntilClick < 0 ? countdownText(false) : String.valueOf(ticksUntilClick);
			Point at = player.getCanvasTextLocation(graphics, text, 220);
			if (at != null)
			{
				OverlayUtil.renderTextLocation(graphics, at, text, onStart && ticksUntilClick == 0 ? Color.GREEN : Color.WHITE);
			}
		}
	}

	private void renderTile(Graphics2D graphics, int x, int y, Color color)
	{
		LocalPoint localPoint = LocalPoint.fromWorld(client.getTopLevelWorldView(), new WorldPoint(x, y, 0));
		if (localPoint == null)
		{
			return;
		}
		Polygon polygon = Perspective.getCanvasTilePoly(client, localPoint);
		if (polygon != null)
		{
			OverlayUtil.renderPolygon(graphics, polygon, color);
		}
	}

	private static boolean equal(int[] a, int[] b)
	{
		return a[0] == b[0] && a[1] == b[1];
	}

	private static boolean same(int[] tile, WorldPoint point)
	{
		return tile[0] == point.getX() && tile[1] == point.getY();
	}

	private static int mod(int a, int m)
	{
		return ((a % m) + m) % m;
	}
}
