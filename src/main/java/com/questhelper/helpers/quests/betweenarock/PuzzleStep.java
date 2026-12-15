package com.questhelper.helpers.quests.betweenarock;

import com.questhelper.QuestHelperPlugin;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.steps.DetailedQuestStep;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.FontManager;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class PuzzleStep extends DetailedQuestStep
{
	private final int DOWN_BUTTON = InterfaceID.DwarfRockSchematicsControl.DR_MOVE_DOWN;
	private final int LEFT_BUTTON = InterfaceID.DwarfRockSchematicsControl.DR_MOVE_LEFT;
	private final int RIGHT_BUTTON = InterfaceID.DwarfRockSchematicsControl.DR_MOVE_RIGHT;
	private final int UP_BUTTON = InterfaceID.DwarfRockSchematicsControl.DR_MOVE_UP;
	private final int ROTATE_BUTTON = InterfaceID.DwarfRockSchematicsControl.DR_ROTATE_BUTTON;
	private final Set<Integer> COUNTED_BUTTONS = Set.of(DOWN_BUTTON, LEFT_BUTTON, RIGHT_BUTTON, UP_BUTTON, ROTATE_BUTTON);

	// Each move click shifts the piece by 5 px, and a piece counts as placed within 4 px
	private static final int PIXELS_PER_CLICK = 5;
	private static final int TOLERANCE = 4;

	private final int HORIZONTAL = 0;
	private final int VERTICAL = 1;
	private final int ROTATE = 3;
	private final int SELECTED = 4;
	private final int SELECT_BUTTON = 5;
	private final int PIECE_ID = 6;

	private HashMap<Integer, Integer> highlightButtons = new HashMap<>();

	private final HashMap<Integer, Integer>[] pieces = new HashMap[3];

	private final HashMap<Integer, Integer>[] solvedPieces = new HashMap[3];

	public PuzzleStep(QuestHelper questHelper, ItemRequirement item)
	{
		super(questHelper, "Click the highlighted boxes to move the pieces to the correct spots.", item);

		pieces[0] = new HashMap<>();
		pieces[0].put(PIECE_ID, 11);
		pieces[0].put(SELECTED, 261);
		pieces[0].put(SELECT_BUTTON, InterfaceID.DwarfRockSchematicsControl.DR_SELECT1);

		solvedPieces[0] = new HashMap<>();
		solvedPieces[0].put(HORIZONTAL, 240);
		solvedPieces[0].put(VERTICAL, 170);
		solvedPieces[0].put(ROTATE, 1856);

		pieces[1] = new HashMap<>();
		pieces[1].put(PIECE_ID, 6);
		pieces[1].put(SELECTED, 262);
		pieces[1].put(SELECT_BUTTON, InterfaceID.DwarfRockSchematicsControl.DR_SELECT2);

		solvedPieces[1] = new HashMap<>();
		solvedPieces[1].put(HORIZONTAL, 235);
		solvedPieces[1].put(VERTICAL, 170);
		solvedPieces[1].put(ROTATE, 1860);

		pieces[2] = new HashMap<>();
		pieces[2].put(PIECE_ID, 8);
		pieces[2].put(SELECTED, 263);
		pieces[2].put(SELECT_BUTTON, InterfaceID.DwarfRockSchematicsControl.DR_SELECT3);

		solvedPieces[2] = new HashMap<>();
		solvedPieces[2].put(HORIZONTAL, 235);
		solvedPieces[2].put(VERTICAL, 175);
		solvedPieces[2].put(ROTATE, 1864);
	}

	@Override
	public void startUp()
	{
		updateSolvedPositionState();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		updateSolvedPositionState();
	}

	private void updateSolvedPositionState()
	{
		HashMap<Integer, Integer>[] piecesCurrentState = new HashMap[3];
		HashMap<Integer, Integer> highlightButtonsTmp = new HashMap<>();

		for (int i = 0; i < pieces.length; i++)
		{
			Widget widget = client.getWidget(InterfaceID.DWARF_ROCK_SCHEMATICS, pieces[i].get(PIECE_ID));
			if (widget == null)
			{
				return;
			}
			piecesCurrentState[i] = new HashMap<>();
			piecesCurrentState[i].put(HORIZONTAL, widget.getOriginalX());
			piecesCurrentState[i].put(VERTICAL, widget.getOriginalY());
			piecesCurrentState[i].put(ROTATE, widget.getAnimationId());
		}

		// Work on the first piece that isn't placed yet; the last piece is always the fallback
		int currentPiece = 0;
		while (currentPiece < pieces.length - 1 && isPlaced(piecesCurrentState[currentPiece], solvedPieces[currentPiece]))
		{
			currentPiece++;
		}

		boolean onlyCurrentSelected = true;
		if (client.getVarpValue(pieces[currentPiece].get(SELECTED)) == 0)
		{
			highlightButtonsTmp.put(pieces[currentPiece].get(SELECT_BUTTON), 1);
			onlyCurrentSelected = false;
		}

		if (client.getVarpValue(pieces[(currentPiece + 1) % 3].get(SELECTED)) == 1)
		{
			highlightButtonsTmp.put(pieces[(currentPiece + 1) % 3].get(SELECT_BUTTON), 1);
			onlyCurrentSelected = false;
		}

		if (client.getVarpValue(pieces[Math.floorMod(currentPiece - 1, 3)].get(SELECTED)) == 1)
		{
			highlightButtonsTmp.put(pieces[Math.floorMod(currentPiece - 1, 3)].get(SELECT_BUTTON), 1);
			onlyCurrentSelected = false;
		}


		if (onlyCurrentSelected)
		{
			HashMap<Integer, Integer> current = piecesCurrentState[currentPiece];
			HashMap<Integer, Integer> solved = solvedPieces[currentPiece];
			int horizontal = solved.get(HORIZONTAL) - current.get(HORIZONTAL);
			int vertical = solved.get(VERTICAL) - current.get(VERTICAL);
			if (!current.get(ROTATE).equals(solved.get(ROTATE)))
			{
				// Each rotate click steps the animation by one within a block of 4, e.g. 1856 -> 1857 -> 1858 -> 1859 -> 1856
				highlightButtonsTmp.put(ROTATE_BUTTON, Math.floorMod(solved.get(ROTATE) - current.get(ROTATE), 4));
			}
			else if (Math.abs(horizontal) > TOLERANCE)
			{
				highlightButtonsTmp.put(horizontal > 0 ? RIGHT_BUTTON : LEFT_BUTTON, clicksToGoal(horizontal));
			}
			else if (Math.abs(vertical) > TOLERANCE)
			{
				highlightButtonsTmp.put(vertical > 0 ? DOWN_BUTTON : UP_BUTTON, clicksToGoal(vertical));
			}
		}

		highlightButtons = highlightButtonsTmp;
	}

	private boolean isPlaced(Map<Integer, Integer> current, Map<Integer, Integer> solved)
	{
		return Math.abs(current.get(HORIZONTAL) - solved.get(HORIZONTAL)) <= TOLERANCE
			&& Math.abs(current.get(VERTICAL) - solved.get(VERTICAL)) <= TOLERANCE
			&& current.get(ROTATE).equals(solved.get(ROTATE));
	}

	private int clicksToGoal(int distance)
	{
		return (int) Math.ceil((Math.abs(distance) - TOLERANCE) / (double) PIXELS_PER_CLICK);
	}

	@Override
	public void makeWidgetOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		super.makeWidgetOverlayHint(graphics, plugin);
		for (Map.Entry<Integer, Integer> entry : highlightButtons.entrySet())
		{
			if (entry.getValue() == 0)
			{
				continue;
			}

			Widget widget = client.getWidget(entry.getKey());
			if (widget != null)
			{
				if (widget.getId() == InterfaceID.DwarfRockSchematicsControl.DR_SELECT3)
				{
					widget.setOriginalWidth(15);
					widget.setOriginalHeight(15);
					widget.revalidate();
				}
				graphics.setColor(new Color(getQuestHelper().getConfig().targetOverlayColor().getRed(),
					getQuestHelper().getConfig().targetOverlayColor().getGreen(),
					getQuestHelper().getConfig().targetOverlayColor().getBlue(), 65));
				graphics.fill(widget.getBounds());
				graphics.setColor(questHelper.getConfig().targetOverlayColor());
				graphics.draw(widget.getBounds());

				if (COUNTED_BUTTONS.contains(entry.getKey()))
				{
					String clicks = Integer.toString(entry.getValue());
					Rectangle bounds = widget.getBounds();
					graphics.setFont(FontManager.getRunescapeBoldFont());
					FontMetrics metrics = graphics.getFontMetrics();
					graphics.drawString(clicks, bounds.x + (bounds.width - metrics.stringWidth(clicks)) / 2,
						bounds.y + (bounds.height + metrics.getAscent() - metrics.getDescent()) / 2);
				}
			}
		}
	}
}

