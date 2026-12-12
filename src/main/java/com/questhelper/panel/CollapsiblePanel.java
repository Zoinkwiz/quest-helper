/*
 * Copyright (c) 2020, Zoinkwiz
 * Copyright (c) 2026, pajlada <rasmus.karlsson@pajlada.com>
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
package com.questhelper.panel;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import net.runelite.client.ui.PluginPanel;

public class CollapsiblePanel extends JPanel
{
	private static final ImageIcon COLLAPSED_ICON;
	private static final ImageIcon EXPANDED_ICON;

	static
	{
		COLLAPSED_ICON = com.questhelper.tools.Icon.COLLAPSED.getIcon();
		EXPANDED_ICON = com.questhelper.tools.Icon.EXPANDED.getIcon();
	}

	/// Creates a JPanel with the `content` component hidden until expanded
	public CollapsiblePanel(JComponent content, boolean open, String text, String tooltip)
	{
		var expandButton = new JButton();
		expandButton.setForeground(Color.GRAY);
		expandButton.setIcon(open ? COLLAPSED_ICON : EXPANDED_ICON);
		expandButton.setHorizontalTextPosition(SwingConstants.LEFT);
		expandButton.setIconTextGap(10);
		expandButton.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent mouseEvent)
			{
				content.setVisible(!content.isVisible());
				if (content.isVisible())
				{
					expandButton.setIcon(EXPANDED_ICON);
				}
				else
				{
					expandButton.setIcon(COLLAPSED_ICON);
				}
			}
		});

		var filterName = JGenerator.makeJLabel(text);
		filterName.setForeground(Color.WHITE);

		var expandBar = new JPanel();
		expandBar.setLayout(new BorderLayout());
		expandBar.setToolTipText(tooltip);
		expandBar.add(filterName, BorderLayout.CENTER);
		expandBar.add(expandButton, BorderLayout.EAST);

		setLayout(new BorderLayout());
		setMinimumSize(new Dimension(PluginPanel.PANEL_WIDTH, 0));
		add(expandBar, BorderLayout.CENTER);
		add(content, BorderLayout.SOUTH);

		content.setVisible(open);
	}
}
