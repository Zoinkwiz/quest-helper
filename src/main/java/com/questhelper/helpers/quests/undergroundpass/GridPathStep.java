/*
 * Copyright (c) 2026, thunderprox <https://github.com/thunderprox>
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
package com.questhelper.helpers.quests.undergroundpass;

import com.google.inject.Inject;
import com.questhelper.QuestHelperConfig;
import com.questhelper.QuestHelperPlugin;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.requirements.Requirement;
import com.questhelper.steps.ObjectStep;
import com.questhelper.steps.tools.DefinedPoint;
import com.questhelper.steps.tools.QuestPerspective;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.Arrays;
import java.util.List;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.util.Text;

/**
 * Remembers which cells of the Underground Pass grid were safe to walk on and which ones dropped the player into the
 * pit. The safe path is different for every player and isn't sent to the client, so it can only be learned by walking it.
 * The cells are saved per account, so they can be shown again when crossing the grid in Regicide.
 */
public class GridPathStep extends ObjectStep
{
	private static final String CONFIG_KEY = "undergroundPassGridCells";
	private static final String TRAP_MESSAGE = "It's a trap!";

	// The grid is 10x10 tiles, made of 5x5 cells of 2x2 tiles. A trap drops the player through any tile of its cell.
	private static final WorldPoint GRID_SOUTH_WEST = new WorldPoint(2467, 9673, 0);
	private static final int CELL_SIZE = 2;
	private static final int CELLS_PER_SIDE = 5;

	// One character per cell, row by row starting at the south-west corner
	private static final char UNTESTED = '?';
	private static final char SAFE = 'S';
	private static final char TRAP = 'T';

	@Inject
	private ConfigManager configManager;

	private final char[] cells = new char[CELLS_PER_SIDE * CELLS_PER_SIDE];

	// The cell the player is in and for how many ticks they've been in it. A trap goes off within a tick and stops the
	// player in its cell, so the cell is safe once they've left it or stayed in it for two ticks.
	private int currentCell = -1;
	private int ticksInCell;

	public GridPathStep(QuestHelper questHelper, String text, Requirement... requirements)
	{
		// The lever on the other side of the grid is highlighted as the goal
		super(questHelper, ObjectID.PORTCULLIS_LEVER_UP, text, requirements);
	}

	@Override
	public void startUp()
	{
		super.startUp();
		String saved = configManager.getRSProfileConfiguration(QuestHelperConfig.QUEST_BACKGROUND_GROUP, CONFIG_KEY);
		if (saved != null && saved.length() == cells.length)
		{
			saved.getChars(0, cells.length, cells, 0);
		}
		else
		{
			Arrays.fill(cells, UNTESTED);
		}
		currentCell = -1;
	}

	@Override
	public void shutDown()
	{
		// Stepping off the west side of the grid switches to the next step before the next game tick
		markCell(currentCell, SAFE);
		super.shutDown();
	}

	@Override
	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		super.onChatMessage(chatMessage);
		if (chatMessage.getType() == ChatMessageType.GAMEMESSAGE && TRAP_MESSAGE.equals(Text.removeTags(chatMessage.getMessage())))
		{
			markCell(currentCell, TRAP);
		}
	}

	@Override
	@Subscribe
	public void onGameTick(GameTick event)
	{
		super.onGameTick(event);

		int cell = getCellAt(getPlayerLocation());
		if (cell != -1 && cell == currentCell)
		{
			ticksInCell++;
			if (ticksInCell >= 2)
			{
				markCell(cell, SAFE);
			}
			return;
		}

		markCell(currentCell, SAFE);
		currentCell = cell;
		ticksInCell = 0;
	}

	private void markCell(int cell, char state)
	{
		// Traps are only marked when they go off, so a trap is never overwritten. This also covers the trap moving the
		// player onto another tile of its cell, and the fall moving them off the grid.
		if (cell == -1 || cells[cell] == state || cells[cell] == TRAP)
		{
			return;
		}
		cells[cell] = state;
		configManager.setRSProfileConfiguration(QuestHelperConfig.QUEST_BACKGROUND_GROUP, CONFIG_KEY, new String(cells));
	}

	private int getCellAt(WorldPoint location)
	{
		if (location == null || location.getPlane() != GRID_SOUTH_WEST.getPlane())
		{
			return -1;
		}
		int column = Math.floorDiv(location.getX() - GRID_SOUTH_WEST.getX(), CELL_SIZE);
		int row = Math.floorDiv(location.getY() - GRID_SOUTH_WEST.getY(), CELL_SIZE);
		if (column < 0 || column >= CELLS_PER_SIDE || row < 0 || row >= CELLS_PER_SIDE)
		{
			return -1;
		}
		return row * CELLS_PER_SIDE + column;
	}

	private WorldPoint getPlayerLocation()
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}
		// The server-side tile, since the drawn player lags a tile behind while walking and the trap is on the tile they walked onto
		return QuestPerspective.getWorldPointConsideringWorldView(client, player.getWorldView(), player.getWorldLocation());
	}

	@Override
	public void makeWorldOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		super.makeWorldOverlayHint(graphics, plugin);
		for (int cell = 0; cell < cells.length; cell++)
		{
			renderCell(graphics, cell);
		}

		// The row of floor past the west side of the grid, which is where the player needs to get to
		for (int y = 0; y < CELLS_PER_SIDE * CELL_SIZE; y++)
		{
			for (LocalPoint localPoint : DefinedPoint.of(GRID_SOUTH_WEST.dx(-1).dy(y)).resolveLocalPoints(client))
			{
				Polygon poly = Perspective.getCanvasTilePoly(client, localPoint);
				if (poly != null)
				{
					OverlayUtil.renderPolygon(graphics, poly, questHelper.getConfig().passColour());
				}
			}
		}
	}

	private void renderCell(Graphics2D graphics, int cell)
	{
		WorldPoint southWest = GRID_SOUTH_WEST.dx(cell % CELLS_PER_SIDE * CELL_SIZE).dy(cell / CELLS_PER_SIDE * CELL_SIZE);
		List<LocalPoint> southWestTile = DefinedPoint.of(southWest).resolveLocalPoints(client);
		List<LocalPoint> northEastTile = DefinedPoint.of(southWest.dx(CELL_SIZE - 1).dy(CELL_SIZE - 1)).resolveLocalPoints(client);
		if (southWestTile.isEmpty() || northEastTile.isEmpty())
		{
			return;
		}

		// The middle of the cell is halfway between two opposite tiles, however the instance is rotated
		LocalPoint first = southWestTile.get(0);
		LocalPoint second = northEastTile.get(0);
		LocalPoint middle = new LocalPoint((first.getX() + second.getX()) / 2, (first.getY() + second.getY()) / 2, first.getWorldView());
		Polygon poly = Perspective.getCanvasTileAreaPoly(client, middle, CELL_SIZE);
		if (poly != null)
		{
			OverlayUtil.renderPolygon(graphics, poly, getCellColour(cells[cell]));
		}
	}

	private Color getCellColour(char state)
	{
		switch (state)
		{
			case SAFE:
				return questHelper.getConfig().passColour();
			case TRAP:
				return questHelper.getConfig().failColour();
			default:
				return questHelper.getConfig().targetOverlayColor();
		}
	}
}
