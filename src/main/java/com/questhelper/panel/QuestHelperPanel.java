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
package com.questhelper.panel;

import com.questhelper.QuestHelperConfig;
import com.questhelper.QuestHelperPlugin;
import com.questhelper.managers.QuestManager;
import com.questhelper.panel.regionfiltering.RegionFilterPanel;
import com.questhelper.panel.skillfiltering.SkillFilterPanel;
import com.questhelper.questhelpers.BasicQuestHelper;
import com.questhelper.questhelpers.QuestDetails;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.Requirement;
import com.questhelper.steps.QuestStep;
import com.questhelper.tools.Icon;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.WorldType;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.IconTextField;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.LinkBrowser;
import net.runelite.client.util.SwingUtil;
import net.runelite.client.util.Text;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class QuestHelperPanel extends PluginPanel
{
	private final ConfigManager configManager;

	private final QuestOverviewPanel questOverviewPanel;
	private final FixedWidthPanel questOverviewWrapper = new FixedWidthPanel();
	private final AssistLevelPanel assistLevelPanel = new AssistLevelPanel();
	private final JTextArea questListMessage;
	private final JPanel searchQuestsPanel;

	private final JPanel allDropdownSections = new JPanel();
	private final JPanel filterStackPanel = new JPanel();
	private final JComboBox<Enum> filterDropdown, difficultyDropdown, orderDropdown;
	private final JComboBox<String> stateDropdown = new JComboBox<>();
	private JPanel statePanel;
	private JPanel debuggableRequirementsPanel;
	private JPanel debuggableRequirementsListPanel;
	private JScrollPane debuggableRequirementsScrollPane;
	private JButton debuggableRequirementsToggle;
	private boolean debuggableRequirementsExpanded = true;

	private final JButton skillExpandButton = new JButton();
	private JPanel regionsFilterSection;
	private RegionFilterPanel regionFilterPanel;
	private final IconTextField searchBar = new IconTextField();
	private final FixedWidthPanel questListPanel = new FixedWidthPanel();
	private final FixedWidthPanel questListWrapper = new FixedWidthPanel();
	private final JScrollPane scrollableContainer;
	private final CardLayout viewportLayout = new CardLayout();
	private final JPanel viewportContent = new JPanel(viewportLayout)
	{
		@Override
		public Dimension getPreferredSize()
		{
			for (Component component : getComponents())
			{
				if (component.isVisible())
				{
					return component.getPreferredSize();
				}
			}
			return super.getPreferredSize();
		}
	};
	public static final int DROPDOWN_HEIGHT = 26;
	private static final int DEBUG_CONDITION_ROW_HEIGHT = 22;
	private static final int MAX_VISIBLE_DEBUG_CONDITIONS = 8;
	public boolean questActive = false;
	private String activeView = VIEW_QUEST_LIST;

	private final ArrayList<QuestSelectPanel> questSelectPanels = new ArrayList<>();

	QuestHelperPlugin questHelperPlugin;

	QuestManager questManager;

	private static final ImageIcon DISCORD_ICON;
	private static final ImageIcon GITHUB_ICON;
	private static final ImageIcon PATREON_ICON;
	private static final ImageIcon SETTINGS_ICON;
	private static final ImageIcon COLLAPSED_ICON;
	private static final ImageIcon EXPANDED_ICON;
	private static final String VIEW_QUEST_LIST = "quest_list";
	private static final String VIEW_QUEST_OVERVIEW = "quest_overview";
	private static final String VIEW_SETTINGS = "settings";

	private int nextDesiredScrollValue = 0;

	static
	{
		DISCORD_ICON = Icon.DISCORD.getIcon(img -> ImageUtil.resizeImage(img, 16, 16));
		GITHUB_ICON = Icon.GITHUB.getIcon(img -> ImageUtil.resizeImage(img, 16, 16));
		PATREON_ICON = Icon.PATREON.getIcon(img -> ImageUtil.resizeImage(img, 16, 16));
		SETTINGS_ICON = Icon.SETTINGS.getIcon(img -> ImageUtil.resizeImage(img, 16, 16));
		COLLAPSED_ICON = Icon.COLLAPSED.getIcon();
		EXPANDED_ICON = Icon.EXPANDED.getIcon();
	}

	public QuestHelperPanel(QuestHelperPlugin questHelperPlugin, QuestManager questManager, ConfigManager configManager)
	{
		super(false);

		this.questHelperPlugin = questHelperPlugin;
		this.questManager = questManager;
		this.configManager = configManager;

		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setLayout(new BorderLayout());

		/* Setup overview panel */
		JPanel titlePanel = new JPanel();
		titlePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
		titlePanel.setLayout(new BorderLayout());

		JTextArea title = JGenerator.makeJTextArea();
		title.setText("Quest Helper");
		title.setForeground(Color.WHITE);
		titlePanel.add(title, BorderLayout.WEST);

		// Options
		final JPanel viewControls = new JPanel(new GridLayout(1, 3, 10, 0));
		viewControls.setBackground(ColorScheme.DARK_GRAY_COLOR);

		// Settings
		// TODO: Removed until the Runelite API allows for a link to the actual config panel
		JButton settingsBtn = new JButton();
		SwingUtil.removeButtonDecorations(settingsBtn);
		settingsBtn.setIcon(SETTINGS_ICON);
		settingsBtn.setToolTipText("Change your settings");
		settingsBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
		settingsBtn.setUI(new BasicButtonUI());
		settingsBtn.addActionListener((ev) -> {
			assistLevelPanel.rebuild(null, configManager, this);

			if (settingsPanelActive())
			{
				settingsBtn.setBackground(ColorScheme.LIGHT_GRAY_COLOR);
				deactivateSettings();
			}
			else
			{
				settingsBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
				activateSettings();
			}

			onSearchBarChanged();
		});
		settingsBtn.addMouseListener(new java.awt.event.MouseAdapter()
		{
			public void mouseEntered(java.awt.event.MouseEvent evt)
			{
				settingsBtn.setBackground(ColorScheme.DARK_GRAY_HOVER_COLOR);
			}

			public void mouseExited(java.awt.event.MouseEvent evt)
			{
				if (settingsPanelActive())
				{
					settingsBtn.setBackground(ColorScheme.LIGHT_GRAY_COLOR);
				}
				else
				{
					settingsBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
				}
			}
		});
		viewControls.add(settingsBtn);

		// Discord button
		JButton discordBtn = new JButton();
		SwingUtil.removeButtonDecorations(discordBtn);
		discordBtn.setIcon(DISCORD_ICON);
		discordBtn.setToolTipText("Get help with the Quest Helper or make suggestions on Discord");
		discordBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
		discordBtn.setUI(new BasicButtonUI());
		discordBtn.addActionListener((ev) -> LinkBrowser.browse("https://discord.gg/XCfwNnz6RB"));
		discordBtn.addMouseListener(new java.awt.event.MouseAdapter()
		{
			public void mouseEntered(java.awt.event.MouseEvent evt)
			{
				discordBtn.setBackground(ColorScheme.DARK_GRAY_HOVER_COLOR);
			}

			public void mouseExited(java.awt.event.MouseEvent evt)
			{
				discordBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
			}
		});
		viewControls.add(discordBtn);

		// GitHub button
		JButton githubBtn = new JButton();
		SwingUtil.removeButtonDecorations(githubBtn);
		githubBtn.setIcon(GITHUB_ICON);
		githubBtn.setToolTipText("Report issues or contribute on GitHub");
		githubBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
		githubBtn.setUI(new BasicButtonUI());
		githubBtn.addActionListener((ev) -> LinkBrowser.browse("https://github.com/Zoinkwiz/quest-helper"));
		githubBtn.addMouseListener(new java.awt.event.MouseAdapter()
		{
			public void mouseEntered(java.awt.event.MouseEvent evt)
			{
				githubBtn.setBackground(ColorScheme.DARK_GRAY_HOVER_COLOR);
			}

			public void mouseExited(java.awt.event.MouseEvent evt)
			{
				githubBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
			}
		});
		viewControls.add(githubBtn);

		// Patreon button
		JButton patreonBtn = new JButton();
		SwingUtil.removeButtonDecorations(patreonBtn);
		patreonBtn.setIcon(PATREON_ICON);
		patreonBtn.setToolTipText("Support development on Patreon");
		patreonBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
		patreonBtn.setUI(new BasicButtonUI());
		patreonBtn.addActionListener((ev) -> LinkBrowser.browse("https://www.patreon.com/zoinkwiz"));
		patreonBtn.addMouseListener(new java.awt.event.MouseAdapter()
		{
			public void mouseEntered(java.awt.event.MouseEvent evt)
			{
				patreonBtn.setBackground(ColorScheme.DARK_GRAY_HOVER_COLOR);
			}

			public void mouseExited(java.awt.event.MouseEvent evt)
			{
				patreonBtn.setBackground(ColorScheme.DARK_GRAY_COLOR);
			}
		});
		viewControls.add(patreonBtn);


		titlePanel.add(viewControls, BorderLayout.EAST);

		JTextArea questsCompletedLabel = JGenerator.makeJTextArea();
		questsCompletedLabel.setForeground(Color.GRAY);
		questsCompletedLabel.setText("Please log in to see available quests");

		questListMessage = JGenerator.makeJTextArea("Please log in to see available quests");
		questListMessage.setForeground(Color.GRAY);

		/* Search bar */
		searchBar.setIcon(IconTextField.Icon.SEARCH);
		searchBar.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 20, 30));
		searchBar.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		searchBar.setHoverBackgroundColor(ColorScheme.DARK_GRAY_HOVER_COLOR);
		searchBar.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				onSearchBarChanged();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				onSearchBarChanged();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				onSearchBarChanged();
			}
		});

		searchQuestsPanel = new JPanel();
		searchQuestsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
		searchQuestsPanel.setLayout(new BorderLayout(0, BORDER_OFFSET));
		searchQuestsPanel.add(searchBar, BorderLayout.CENTER);
		searchQuestsPanel.add(questListMessage, BorderLayout.SOUTH);

		questListPanel.setBorder(new EmptyBorder(8, 10, 0, 10));
		questListPanel.setLayout(new DynamicPaddedGridLayout(0, 1, 0, 5));
		questListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		showMatchingQuests("");

		// Filters
		filterDropdown = makeNewDropdown(QuestHelperConfig.QuestFilter.displayFilters(), "filterListBy");
		JPanel filtersPanel = makeDropdownPanel(filterDropdown, "Filters");
		filtersPanel.setPreferredSize(new Dimension(PANEL_WIDTH, DROPDOWN_HEIGHT));

		difficultyDropdown = makeNewDropdown(QuestDetails.Difficulty.values(), "questDifficulty");
		JPanel difficultyPanel = makeDropdownPanel(difficultyDropdown, "Difficulty");
		difficultyPanel.setPreferredSize(new Dimension(PANEL_WIDTH, DROPDOWN_HEIGHT));

		orderDropdown = makeNewDropdown(QuestHelperConfig.QuestOrdering.values(), "orderListBy");
		JPanel orderPanel = makeDropdownPanel(orderDropdown, "Ordering");
		orderPanel.setPreferredSize(new Dimension(PANEL_WIDTH, DROPDOWN_HEIGHT));

		// Skill filtering
		SkillFilterPanel skillFilterPanel = new SkillFilterPanel(questHelperPlugin.skillIconManager, questHelperPlugin.getConfigManager());
		skillFilterPanel.setVisible(false);

		JLabel filterName = JGenerator.makeJLabel("Skill filtering");
		filterName.setForeground(Color.WHITE);
		skillExpandButton.setForeground(Color.GRAY);
		skillExpandButton.setIcon(COLLAPSED_ICON);
		skillExpandButton.setHorizontalTextPosition(SwingConstants.LEFT);
		skillExpandButton.setIconTextGap(10);
		skillExpandButton.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent mouseEvent)
			{
				skillFilterPanel.setVisible(!skillFilterPanel.isVisible());
				if (skillFilterPanel.isVisible())
				{
					skillExpandButton.setIcon(EXPANDED_ICON);
				}
				else
				{
					skillExpandButton.setIcon(COLLAPSED_ICON);
				}
			}
		});

		JPanel skillExpandBar = new JPanel();
		skillExpandBar.setLayout(new BorderLayout());
		skillExpandBar.setToolTipText("Choose skills to hide quests which would require them or reward experience in them");
		skillExpandBar.add(filterName, BorderLayout.CENTER);
		skillExpandBar.add(skillExpandButton, BorderLayout.EAST);

		JPanel skillsFilterPanel = new JPanel();
		skillsFilterPanel.setLayout(new BorderLayout());
		skillsFilterPanel.setMinimumSize(new Dimension(PANEL_WIDTH, 0));
		skillsFilterPanel.add(skillExpandBar, BorderLayout.CENTER);
		skillsFilterPanel.add(skillFilterPanel, BorderLayout.SOUTH);
		skillExpandBar.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent mouseEvent)
			{
				skillFilterPanel.setVisible(!skillFilterPanel.isVisible());
				if (skillFilterPanel.isVisible())
				{
					skillExpandButton.setIcon(EXPANDED_ICON);
				}
				else
				{
					skillExpandButton.setIcon(COLLAPSED_ICON);
				}
			}
		});

		// Region filtering
		JButton regionExpandButton = new JButton();
		regionExpandButton.setForeground(Color.GRAY);
		regionExpandButton.setIcon(COLLAPSED_ICON);
		regionExpandButton.setHorizontalTextPosition(SwingConstants.LEFT);
		regionExpandButton.setIconTextGap(10);

		regionFilterPanel = new RegionFilterPanel(questHelperPlugin.spriteManager, () -> {
			questHelperPlugin.getClientThread().invokeLater(questManager::updateQuestList);
			int count = regionFilterPanel.getSelectedCount();
			regionExpandButton.setText(count > 0 ? String.format("%d active", count) : "");
		});
		regionFilterPanel.setVisible(false);

		JLabel regionFilterName = JGenerator.makeJLabel("Region filtering");
		regionFilterName.setForeground(Color.WHITE);
		questHelperPlugin.spriteManager.getSpriteAsync(2214, 0, sprite -> {
			if (sprite != null)
			{
				SwingUtilities.invokeLater(() -> regionFilterName.setIcon(new ImageIcon(sprite)));
			}
		});

		JPanel regionExpandBar = new JPanel();
		regionExpandBar.setLayout(new BorderLayout());
		regionExpandBar.setToolTipText("Choose league regions to filter quests by");
		regionExpandBar.add(regionFilterName, BorderLayout.CENTER);
		regionExpandBar.add(regionExpandButton, BorderLayout.EAST);

		MouseAdapter regionExpandListener = new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent mouseEvent)
			{
				regionFilterPanel.setVisible(!regionFilterPanel.isVisible());
				regionExpandButton.setIcon(regionFilterPanel.isVisible() ? EXPANDED_ICON : COLLAPSED_ICON);
			}
		};
		regionExpandButton.addMouseListener(regionExpandListener);
		regionExpandBar.addMouseListener(regionExpandListener);

		regionsFilterSection = new JPanel();
		regionsFilterSection.setLayout(new BorderLayout());
		regionsFilterSection.setMinimumSize(new Dimension(PANEL_WIDTH, 0));
		regionsFilterSection.add(regionExpandBar, BorderLayout.CENTER);
		regionsFilterSection.add(regionFilterPanel, BorderLayout.SOUTH);

		// Filter dropdown + search
		allDropdownSections.setLayout(new BoxLayout(allDropdownSections, BoxLayout.Y_AXIS));
		allDropdownSections.setBorder(new EmptyBorder(0, 0, 10, 0));
		allDropdownSections.add(filtersPanel);
		allDropdownSections.add(difficultyPanel);
		allDropdownSections.add(orderPanel);
		allDropdownSections.add(skillsFilterPanel);
		allDropdownSections.add(regionsFilterSection);

		// Set initial visibility based on config and current world type
		updateRegionFilterVisibility(questHelperPlugin.getClient().getWorldType().contains(WorldType.SEASONAL));

		filterStackPanel.setLayout(new BoxLayout(filterStackPanel, BoxLayout.Y_AXIS));
		filterStackPanel.setOpaque(false);
		filterStackPanel.add(Box.createVerticalStrut(8));
		filterStackPanel.add(allDropdownSections);

		searchQuestsPanel.add(filterStackPanel, BorderLayout.NORTH);

		// Wrapper
		questListWrapper.setLayout(new BorderLayout());
		questListWrapper.add(questListPanel, BorderLayout.NORTH);

		scrollableContainer = new JScrollPane(viewportContent);
		scrollableContainer.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);


		// Finishing off head panel
		JPanel introDetailsPanel = new JPanel();
		introDetailsPanel.setLayout(new BorderLayout());
		introDetailsPanel.add(titlePanel, BorderLayout.NORTH);
		introDetailsPanel.add(searchQuestsPanel, BorderLayout.SOUTH);

		add(introDetailsPanel, BorderLayout.NORTH);
		add(scrollableContainer, BorderLayout.CENTER);

		/* Layout */
		questOverviewPanel = new QuestOverviewPanel(questHelperPlugin, questManager);

		questOverviewWrapper.setLayout(new BorderLayout());
		questOverviewWrapper.add(questOverviewPanel, BorderLayout.NORTH);
		viewportContent.add(questListWrapper, VIEW_QUEST_LIST);
		viewportContent.add(questOverviewWrapper, VIEW_QUEST_OVERVIEW);
		viewportContent.add(assistLevelPanel, VIEW_SETTINGS);

		if (questHelperPlugin.isDeveloperMode())
		{
			// If in developer mode, add this "reload quest" button.
			// It's always visible under the search bar, and reloads the currently
			// active quest, and ensures you're scrolled back to where you were.

			var devModePanel = new JPanel();
			devModePanel.setLayout(new BorderLayout());

			var togglePuzzleHelper = new JMenuItem(new AbstractAction("toggle puzzle helper")
			{
				@Override
				public void actionPerformed(ActionEvent actionEvent)
				{
					var v = questHelperPlugin.getConfig().solvePuzzles();
					configManager.setConfiguration(QuestHelperConfig.QUEST_HELPER_GROUP, "solvePuzzles", !v);
				}
			});

			var toggleCutsceneStatus = new JMenuItem(new AbstractAction("toggle cutscene status")
			{
				@Override
				public void actionPerformed(ActionEvent actionEvent)
				{
					questHelperPlugin.getClientThread().invoke(() -> {
						// from RuneLite core's devtools ::setvarb
						var varbit = VarbitID.CUTSCENE_STATUS;
						var client = questHelperPlugin.getClient();

						var currentStatus = client.getVarbitValue(VarbitID.CUTSCENE_STATUS);
						var varbitComposition = client.getVarbit(varbit);
						var value = currentStatus == 0 ? 1 : 0;

						client.setVarbitValue(client.getVarps(), varbit, value);
						client.queueChangedVarp(varbitComposition.getIndex());
						var varbitChanged = new VarbitChanged();
						varbitChanged.setVarbitId(varbit);
						varbitChanged.setValue(value);
						questHelperPlugin.getEventBus().post(varbitChanged); // fake event
					});
				}
			});

			var debugRenameRequirements = new JMenuItem(new AbstractAction("rename requirements")
			{
				@Override
				public void actionPerformed(ActionEvent actionEvent)
				{
					var rebuilder = QuestHelperPlugin.debugRenameRequirements;
					if (rebuilder != null)
					{
						rebuilder.accept(questHelperPlugin);
					}
					else
					{
						JOptionPane.showMessageDialog(null, "No 'debugRenameRequirements' consumer set in plugin. Ensure you're running the plugin from the Zoinkwiz/QuestHelper repository.");
					}
				}
			});

			var menu = new JPopupMenu("Menu");
			menu.add(togglePuzzleHelper);
			menu.add(toggleCutsceneStatus);
			menu.add(debugRenameRequirements);

			var reloadQuest = new JButton("reload quest");
			reloadQuest.addMouseListener(new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent e)
				{
					if (SwingUtilities.isRightMouseButton(e) && e.getClickCount() == 1)
					{
						menu.show(reloadQuest, e.getX(), e.getY());
					}
				}
			});
			reloadQuest.addActionListener((ev) -> {
				nextDesiredScrollValue = scrollableContainer.getVerticalScrollBar().getValue();
				var currentQuest = questHelperPlugin.getSelectedQuest();
				if (currentQuest != null)
				{
					currentQuest.uninitializeRequirements();
				}
				setSelectedQuest(questHelperPlugin.getSelectedQuest());
			});
			debuggableRequirementsPanel = new JPanel();
			debuggableRequirementsPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
			debuggableRequirementsPanel.setLayout(new BoxLayout(debuggableRequirementsPanel, BoxLayout.Y_AXIS));
			debuggableRequirementsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
			debuggableRequirementsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
			debuggableRequirementsPanel.setVisible(false);

			debuggableRequirementsToggle = new JButton("Debug conditions:");
			debuggableRequirementsToggle.setBackground(ColorScheme.DARK_GRAY_COLOR);
			debuggableRequirementsToggle.setForeground(Color.WHITE);
			debuggableRequirementsToggle.setFocusable(false);
			debuggableRequirementsToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
			debuggableRequirementsToggle.setHorizontalAlignment(SwingConstants.LEFT);
			debuggableRequirementsToggle.setIcon(EXPANDED_ICON);
			debuggableRequirementsToggle.setIconTextGap(10);
			debuggableRequirementsToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE,
				debuggableRequirementsToggle.getPreferredSize().height));
			debuggableRequirementsToggle.addActionListener(event -> {
				debuggableRequirementsExpanded = !debuggableRequirementsExpanded;
				updateDebuggableRequirementsExpansion();
			});
			JPopupMenu debugConditionsMenu = new JPopupMenu();
			debugConditionsMenu.add(new JMenuItem(new AbstractAction("Set all to as-is")
			{
				@Override
				public void actionPerformed(ActionEvent event)
				{
					setAllDebugRequirementOverrides(null);
				}
			}));
			debugConditionsMenu.add(new JMenuItem(new AbstractAction("Set all to pass")
			{
				@Override
				public void actionPerformed(ActionEvent event)
				{
					setAllDebugRequirementOverrides(true);
				}
			}));
			debugConditionsMenu.add(new JMenuItem(new AbstractAction("Set all to not pass")
			{
				@Override
				public void actionPerformed(ActionEvent event)
				{
					setAllDebugRequirementOverrides(false);
				}
			}));
			debuggableRequirementsToggle.addMouseListener(new MouseAdapter()
			{
				@Override
				public void mousePressed(MouseEvent event)
				{
					showDebugConditionsMenu(event);
				}

				@Override
				public void mouseReleased(MouseEvent event)
				{
					showDebugConditionsMenu(event);
				}

				private void showDebugConditionsMenu(MouseEvent event)
				{
					if (event.isPopupTrigger())
					{
						debugConditionsMenu.show(debuggableRequirementsToggle, event.getX(), event.getY());
					}
				}
			});

			debuggableRequirementsListPanel = new JPanel();
			debuggableRequirementsListPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
			debuggableRequirementsListPanel.setLayout(new BoxLayout(debuggableRequirementsListPanel, BoxLayout.Y_AXIS));
			debuggableRequirementsListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

			debuggableRequirementsScrollPane = new JScrollPane(debuggableRequirementsListPanel);
			debuggableRequirementsScrollPane.setBorder(new EmptyBorder(0, 0, 0, 0));
			debuggableRequirementsScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
			debuggableRequirementsScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
			debuggableRequirementsScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
			debuggableRequirementsScrollPane.getViewport().setBackground(ColorScheme.DARK_GRAY_COLOR);
			debuggableRequirementsScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 0));
			debuggableRequirementsScrollPane.setPreferredSize(new Dimension(PANEL_WIDTH, 0));

			debuggableRequirementsPanel.add(debuggableRequirementsToggle);
			debuggableRequirementsPanel.add(debuggableRequirementsScrollPane);

			JPanel devControlsPanel = new JPanel();
			devControlsPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
			devControlsPanel.setLayout(new BoxLayout(devControlsPanel, BoxLayout.Y_AXIS));
			devControlsPanel.add(reloadQuest);
			devControlsPanel.add(debuggableRequirementsPanel);
			devModePanel.add(devControlsPanel, BorderLayout.SOUTH);

			JPanel previewNavPanel = new JPanel(new GridLayout(2, 1, 0, 4));
			previewNavPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
			devModePanel.add(previewNavPanel, BorderLayout.CENTER);

			// State dropdown for BasicQuestHelper
			stateDropdown.setFocusable(false);
			stateDropdown.addItemListener((ev) -> {
				if (ev.getStateChange() == ItemEvent.SELECTED)
				{
					var currentQuest = questHelperPlugin.getSelectedQuest();
					if (currentQuest instanceof BasicQuestHelper)
					{
						BasicQuestHelper basicQuest = (BasicQuestHelper) currentQuest;
						String selectedItem = (String) stateDropdown.getSelectedItem();
						if ("none".equals(selectedItem))
						{
							basicQuest.setSelectedStateOverride(null);
						}
						else if (selectedItem != null)
						{
							try
							{
								Integer stateValue = Integer.parseInt(selectedItem);
								basicQuest.setSelectedStateOverride(stateValue);
							}
							catch (NumberFormatException ignored) {}
						}
					}
				}
			});

			// Create a panel with label for the state dropdown
			statePanel = makeDropdownPanel(stateDropdown, "Quest State");
			statePanel.setPreferredSize(new Dimension(PANEL_WIDTH, DROPDOWN_HEIGHT));
			statePanel.setVisible(false);
			devModePanel.add(statePanel, BorderLayout.NORTH);

			searchQuestsPanel.add(devModePanel, BorderLayout.SOUTH);
		}

		refreshSkillFiltering();
	}

	private void onSearchBarChanged()
	{
		final String text = searchBar.getText();

		if (settingsPanelActive())
		{
			return;
		}

		if ((questOverviewPanel.currentQuest == null || !text.isEmpty()))
		{
			activateQuestList();
			showMatchingQuests(text);
		}
		else
		{
			showView(VIEW_QUEST_OVERVIEW);
		}
		revalidate();
	}

	private JComboBox<Enum> makeNewDropdown(Enum[] values, String key)
	{
		JComboBox<Enum> dropdown = new JComboBox<>(values);
		dropdown.setFocusable(false);
		dropdown.setForeground(Color.WHITE);
		dropdown.setRenderer(new DropdownRenderer());
		dropdown.addItemListener(e ->
		{
			if (e.getStateChange() == ItemEvent.SELECTED)
			{
				Enum source = (Enum) e.getItem();
				questHelperPlugin.getConfigManager().setConfiguration(QuestHelperConfig.QUEST_HELPER_GROUP, key,
					source);
			}
		});

		return dropdown;
	}

	private JPanel makeDropdownPanel(JComboBox<?> dropdown, String name)
	{
		// Filters
		JTextArea filterName = JGenerator.makeJTextArea(name);
		filterName.setForeground(Color.WHITE);

		JPanel filtersPanel = new JPanel();
		filtersPanel.setLayout(new BorderLayout());
		filtersPanel.setBorder(new EmptyBorder(0, 0, BORDER_OFFSET, 0));
		filtersPanel.setMinimumSize(new Dimension(PANEL_WIDTH, BORDER_OFFSET));
		filtersPanel.add(filterName, BorderLayout.CENTER);
		filtersPanel.add(dropdown, BorderLayout.EAST);

		return filtersPanel;
	}

	private void showMatchingQuests(String text)
	{
		questSelectPanels.forEach(questListPanel::remove);

		if (text == null || text.isEmpty())
		{
			questSelectPanels.forEach(questListPanel::add);
		}
		else
		{
			final String[] searchTerms = text.toLowerCase().split(" ");
			questSelectPanels.forEach(listItem ->
			{
				if (Text.matchesSearchTerms(Arrays.asList(searchTerms), listItem.getKeywords()))
				{
					questListPanel.add(listItem);
				}
			});
		}
		revalidate();
		repaint();
	}

	public void refresh(List<QuestHelper> questHelpers, boolean loggedOut,
						Map<QuestHelperQuest, QuestState> completedQuests, QuestHelperConfig.QuestFilter... questFilters)
	{
		questSelectPanels.forEach(questListPanel::remove);
		questSelectPanels.clear();

		filterDropdown.setSelectedItem(questHelperPlugin.getConfig().filterListBy());
		difficultyDropdown.setSelectedItem(questHelperPlugin.getConfig().difficulty());
		orderDropdown.setSelectedItem(questHelperPlugin.getConfig().orderListBy());

		if (questFilters.length > 0)
		{
			for (QuestHelperConfig.QuestFilter questFilter : questFilters)
			{
				List<QuestHelper> filterList = questHelpers.stream()
					.filter(questFilter)
					.collect(Collectors.toList());

				if (!filterList.isEmpty())
				{
					questSelectPanels.add(new QuestSelectPanel(questFilter.getDisplayName()));
				}
				for (QuestHelper questHelper : filterList)
				{
					QuestState questState = completedQuests.getOrDefault(questHelper.getQuest(), QuestState.NOT_STARTED);
					questSelectPanels.add(new QuestSelectPanel(questHelperPlugin, this, questHelper, questState, questFilter != QuestHelperConfig.QuestFilter.MINIQUEST));
				}
			}
		}
		else
		{
			for (QuestHelper questHelper : questHelpers)
			{
				QuestState questState = completedQuests.getOrDefault(questHelper.getQuest(), QuestState.NOT_STARTED);
				questSelectPanels.add(new QuestSelectPanel(questHelperPlugin, this, questHelper, questState, true));
			}
		}

		Set<QuestHelperQuest> quests = completedQuests.keySet();
		boolean hasMoreQuests = quests.stream().anyMatch(q -> completedQuests.get(q) != QuestState.FINISHED);
		if (questSelectPanels.isEmpty() || !hasMoreQuests)
		{
			if (loggedOut)
			{
				questListMessage.setText("Please log in to see available quests");
			}
			else
			{
				questListMessage.setText("There are no quests available that match your current filters");
			}
		}
		questListMessage.setVisible(questSelectPanels.isEmpty());

		revalidate();
		repaint();
		showMatchingQuests(searchBar.getText() != null ? searchBar.getText() : "");
	}


	public void addQuest(QuestHelper quest, boolean isActive)
	{
		allDropdownSections.setVisible(false);
		showView(VIEW_QUEST_OVERVIEW);

		questOverviewPanel.addQuest(quest, isActive);
		updateStateDropdown(quest);
		updateDebuggableRequirements(quest);
		questActive = true;

		SwingUtilities.invokeLater(() -> {
			scrollableContainer.getVerticalScrollBar().setValue(nextDesiredScrollValue);
			nextDesiredScrollValue = 0;
		});

		repaint();
		revalidate();
	}

	public void updateStepsTexts()
	{
		questOverviewPanel.updateStepsTexts();
	}

	public void updateHighlight(Client client, QuestStep newStep)
	{
		questOverviewPanel.updateHighlight(client, newStep);

		repaint();
		revalidate();
	}

	public void updateLocks()
	{
		questOverviewPanel.updateLocks();
	}

	public void removeQuest()
	{
		questActive = false;
		questOverviewPanel.removeQuest();
		activateQuestList();
		showMatchingQuests(searchBar.getText() != null ? searchBar.getText() : "");
		updateStateDropdown(null);
		updateDebuggableRequirements(null);
		scrollableContainer.getVerticalScrollBar().setValue(0);

		repaint();
		revalidate();
	}

	private boolean settingsPanelActive()
	{
		return VIEW_SETTINGS.equals(activeView);
	}

	private void activateSettings()
	{
		showView(VIEW_SETTINGS);
		searchQuestsPanel.setVisible(false);

		repaint();
		revalidate();
	}

	private void deactivateSettings()
	{
		if (questActive && searchBar.getText().isEmpty())
		{
			showView(VIEW_QUEST_OVERVIEW);
		}
		else
		{
			activateQuestList();
		}
		searchQuestsPanel.setVisible(true);

		repaint();
		revalidate();
	}

	private void activateQuestList()
	{
		showView(VIEW_QUEST_LIST);
		searchQuestsPanel.setVisible(true);
		allDropdownSections.setVisible(true);

		repaint();
		revalidate();
	}

	private void showView(String viewName)
	{
		if (viewName.equals(activeView))
		{
			return;
		}

		viewportLayout.show(viewportContent, viewName);
		activeView = viewName;
	}

	private void updateStateDropdown(QuestHelper questHelper)
	{
		if (!questHelperPlugin.isDeveloperMode()) return;

		ItemListener[] listeners = stateDropdown.getItemListeners();
		for (ItemListener listener : listeners)
		{
			stateDropdown.removeItemListener(listener);
		}

		stateDropdown.removeAllItems();

		if (questHelper instanceof BasicQuestHelper)
		{
			BasicQuestHelper basicQuest = (BasicQuestHelper) questHelper;
			Map<Integer, QuestStep> steps = basicQuest.getStepList();

			if (steps != null && !steps.isEmpty())
			{
				stateDropdown.addItem("none");

				steps.keySet().stream()
					.sorted()
					.forEach(state -> stateDropdown.addItem(state.toString()));

				Integer currentOverride = basicQuest.getSelectedStateOverride();
				if (currentOverride != null)
				{
					stateDropdown.setSelectedItem(currentOverride.toString());
				}
				else
				{
					stateDropdown.setSelectedItem("none");
				}

				statePanel.setVisible(true);
			}
			else
			{
				statePanel.setVisible(false);
			}
		}
		else
		{
			statePanel.setVisible(false);
		}

		for (ItemListener listener : listeners)
		{
			stateDropdown.addItemListener(listener);
		}
	}

	public void updateDebuggableRequirements(QuestHelper questHelper)
	{
		if (!questHelperPlugin.isDeveloperMode() || debuggableRequirementsPanel == null)
		{
			return;
		}

		debuggableRequirementsListPanel.removeAll();
		var requirements = questHelper == null ? null : questHelper.getAllRequirements();
		if (requirements == null || requirements.isEmpty())
		{
			debuggableRequirementsPanel.setVisible(false);
			return;
		}

		for (int index = 0; index < requirements.size(); index++)
		{
			Requirement requirement = requirements.get(index);
			if (requirement == null)
			{
				continue;
			}
			var displayText = requirement.getDisplayTextOrInternalName();
			if (displayText == null || displayText.isBlank())
			{
				displayText = "Condition " + (index + 1);
			}
			debuggableRequirementsListPanel.add(new DebugRequirementCheckBox(requirement, displayText));
		}

		debuggableRequirementsPanel.setVisible(debuggableRequirementsListPanel.getComponentCount() > 0);
		int visibleConditionCount = Math.min(debuggableRequirementsListPanel.getComponentCount(), MAX_VISIBLE_DEBUG_CONDITIONS);
		int debugConditionsHeight = DEBUG_CONDITION_ROW_HEIGHT * visibleConditionCount;
		debuggableRequirementsScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, debugConditionsHeight));
		debuggableRequirementsScrollPane.setPreferredSize(new Dimension(PANEL_WIDTH, debugConditionsHeight));
		updateDebuggableRequirementsExpansion();
		debuggableRequirementsListPanel.revalidate();
		debuggableRequirementsListPanel.repaint();
		debuggableRequirementsPanel.revalidate();
		debuggableRequirementsPanel.repaint();
	}

	private void updateDebuggableRequirementsExpansion()
	{
		debuggableRequirementsToggle.setIcon(debuggableRequirementsExpanded ? EXPANDED_ICON : COLLAPSED_ICON);
		debuggableRequirementsScrollPane.setVisible(debuggableRequirementsExpanded);
		debuggableRequirementsPanel.revalidate();
		debuggableRequirementsPanel.repaint();
	}

	private void setAllDebugRequirementOverrides(Boolean override)
	{
		for (Component component : debuggableRequirementsListPanel.getComponents())
		{
			if (component instanceof DebugRequirementCheckBox)
			{
				((DebugRequirementCheckBox) component).setOverride(override);
			}
		}
	}

	private class DebugRequirementCheckBox extends JCheckBox
	{
		private final Requirement requirement;
		private final String displayText;
		private Boolean override;

		private DebugRequirementCheckBox(Requirement requirement, String displayText)
		{
			this.requirement = requirement;
			this.displayText = displayText;
			this.override = requirement.getDebugOverride();
			setBackground(ColorScheme.DARK_GRAY_COLOR);
			setFocusable(false);
			setHorizontalAlignment(SwingConstants.LEFT);
			updateDisplay();
			setToolTipText("Click to cycle: leave as-is, should pass, should not pass");
			setText(displayText);
			addActionListener(event -> {
				setOverride(override == null ? Boolean.TRUE : (override ? Boolean.FALSE : null));
			});
		}

		private void setOverride(Boolean override)
		{
			this.override = override;
			updateDisplay();
			questHelperPlugin.getClientThread().invokeLater(() -> requirement.setDebugOverride(override));
		}

		private void updateDisplay()
		{
			if (override == null)
			{
				setSelected(false);
				setForeground(Color.LIGHT_GRAY);
			}
			else if (override)
			{
				setSelected(true);
				setForeground(questHelperPlugin.getConfig().passColour());
				// setText("[should pass] " + displayText);
			}
			else
			{
				setSelected(false);
				setForeground(questHelperPlugin.getConfig().failColour());
				// setText("[should not pass] " + displayText);
			}
		}
	}

	public void setSelectedQuest(QuestHelper questHelper)
	{
		if (questHelperPlugin.getClient().getGameState() != GameState.LOGGED_IN || questHelper == null)
		{
			deactivateSettings();
			return;
		}

		if ("true".equals(configManager.getConfiguration(QuestHelperConfig.QUEST_BACKGROUND_GROUP, "selected-assist-level")))
		{
			searchQuestsPanel.setVisible(true);
			questManager.startUpQuest(questHelper, true);
		}
		else
		{
			assistLevelPanel.rebuild(questHelper, configManager, this);
			showView(VIEW_SETTINGS);
			searchQuestsPanel.setVisible(false);
		}
	}

	public void emptyBar()
	{
		searchBar.setText("");
	}

	public void updateItemRequirements(Client client)
	{
		questOverviewPanel.updateRequirements(client);
	}

	/**
	 * Refreshes the label showing the active skill filters
	 */
	public void refreshSkillFiltering()
	{
		var numFilteredSkills = 0;
		for (var skill : Skill.values())
		{
			var isFiltered = "true".equals(configManager.getConfiguration(QuestHelperConfig.QUEST_BACKGROUND_GROUP, "skillfilter" + skill.getName()));
			if (isFiltered)
			{
				numFilteredSkills += 1;
			}
		}

		if (numFilteredSkills == 0)
		{
			skillExpandButton.setText("");
		}
		else
		{
			skillExpandButton.setText(String.format("%d active", numFilteredSkills));
		}
	}

	/**
	 * Updates visibility of the region filter section based on config and world type.
	 */
	public void updateRegionFilterVisibility(boolean isLeagueWorld)
	{
		QuestHelperConfig.RegionFilterVisibility visibility = questHelperPlugin.getConfig().regionFilterVisibility();
		boolean shouldShow;
		switch (visibility)
		{
			case SHOW:
				shouldShow = true;
				break;
			case HIDE:
				shouldShow = false;
				break;
			case AUTO:
			default:
				shouldShow = isLeagueWorld;
				break;
		}
		regionsFilterSection.setVisible(shouldShow);
		if (!shouldShow)
		{
			regionFilterPanel.clearSelection();
		}
	}

	public void updateHardcoreWorldState(boolean onHardcoreWorld)
	{
		questOverviewPanel.updateHardcoreWorldState(onHardcoreWorld);
	}
}
