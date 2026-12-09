package com.example.promptlab.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.promptlab.R
import com.example.promptlab.chat.ui.ChatScreen
import com.example.promptlab.chat.ui.ChatViewModel
import com.example.promptlab.sampling.ui.SamplerScreen
import com.example.promptlab.sampling.ui.SamplerViewModel
import com.example.promptlab.ui.theme.AccentGradient
import com.example.promptlab.ui.theme.FlameIcon
import com.example.promptlab.ui.theme.MicIcon
import com.example.promptlab.ui.theme.PlusIcon
import com.example.promptlab.ui.theme.QuizDrawerIcon
import com.example.promptlab.ui.theme.SparkIcon
import com.example.promptlab.ui.theme.TokenTextStyle
import com.example.promptlab.ui.theme.TuneIcon
import com.example.promptlab.quiz.ui.QuizRoute
import kotlinx.coroutines.launch

/** The one place that knows every screen. Features do not know each other. */
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(AppRoute.Chat)
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val currentRoute = backStack.lastOrNull()
    val chatViewModel: ChatViewModel = viewModel { ChatViewModel() }

    fun closeDrawerAndNavigate(route: AppRoute) {
        coroutineScope.launch {
            keyboardController?.hide()
            focusManager.clearFocus()
            drawerState.close()
            if (backStack.lastOrNull() != route) {
                if (route == AppRoute.Chat) {
                    while (backStack.size > 1) backStack.removeLastOrNull()
                } else {
                    backStack.add(route)
                }
            }
        }
    }

    fun openDrawer() {
        coroutineScope.launch {
            keyboardController?.hide()
            focusManager.clearFocus()
            drawerState.open()
        }
    }

    fun navigateUp() {
        backStack.removeLastOrNull()
    }

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Black.copy(alpha = 0.72f),
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(288.dp)
                    .fillMaxHeight(),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                drawerContentColor = MaterialTheme.colorScheme.onSurface,
                drawerShape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Top: Logo tile + PromptLab
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = SparkIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "PromptLab",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // New Chat Button
                        val newChatInteraction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .background(AccentGradient)
                                .clickable(
                                    interactionSource = newChatInteraction,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = {
                                        coroutineScope.launch {
                                            keyboardController?.hide()
                                            focusManager.clearFocus()
                                            drawerState.close()
                                            chatViewModel.newChat()
                                            while (backStack.size > 1) backStack.removeLastOrNull()
                                        }
                                    }
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = PlusIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.drawer_new_chat),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Tools Section
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.drawer_tools).uppercase(),
                                style = TokenTextStyle.copy(letterSpacing = 1.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            DrawerToolRow(
                                icon = TuneIcon,
                                label = stringResource(R.string.sampler_title),
                                isSelected = currentRoute == AppRoute.Sampler,
                                onClick = { closeDrawerAndNavigate(AppRoute.Sampler) }
                            )
                            DrawerToolRow(
                                icon = FlameIcon,
                                label = stringResource(R.string.roast_title),
                                isSelected = currentRoute == AppRoute.Roast,
                                onClick = { closeDrawerAndNavigate(AppRoute.Roast) }
                            )
                            DrawerToolRow(
                                icon = MicIcon,
                                label = stringResource(R.string.interview_title),
                                isSelected = currentRoute == AppRoute.Interview,
                                onClick = { closeDrawerAndNavigate(AppRoute.Interview) }
                            )
                            DrawerToolRow(
                                icon = QuizDrawerIcon,
                                label = stringResource(R.string.quiz_title),
                                isSelected = currentRoute is AppRoute.Quiz,
                                onClick = { closeDrawerAndNavigate(AppRoute.Quiz()) }
                            )
                        }
                    }

                    // Footer
                    Text(
                        text = stringResource(R.string.drawer_footer),
                        style = TokenTextStyle.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    ) {
        NavDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = ::navigateUp,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<AppRoute.Chat> {
                    ChatEntry(
                        viewModel = chatViewModel,
                        onMenuClick = ::openDrawer
                    )
                }
                entry<AppRoute.Sampler> {
                    SamplerEntry(onBack = ::navigateUp)
                }
                entry<AppRoute.Roast> {
                    RoastEntry(onBack = ::navigateUp)
                }
                entry<AppRoute.Interview> {
                    InterviewEntry(
                        onBack = ::navigateUp,
                        onNavigateToQuiz = { topic ->
                            if (backStack.lastOrNull() !is AppRoute.Quiz) {
                                backStack.add(AppRoute.Quiz(topic))
                            }
                        },
                    )
                }
                entry<AppRoute.Quiz> { route ->
                    QuizEntry(
                        route = route,
                        onBack = ::navigateUp,
                    )
                }
            },
        )
    }
}

@Composable
private fun DrawerToolRow(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val primary = MaterialTheme.colorScheme.primary
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
    } else {
        Color.Transparent
    }
    val contentColor = if (isSelected) primary else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor
        )
    }
}

@Composable
private fun ChatEntry(
    viewModel: ChatViewModel,
    onMenuClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ChatScreen(
        state = state,
        onPromptChange = viewModel::onPromptChange,
        onSend = viewModel::send,
        onRetry = viewModel::retry,
        onNewChat = viewModel::newChat,
        onStop = viewModel::cancel,
        onSuggestionClick = viewModel::onSuggestionClick,
        onMenuClick = onMenuClick
    )
}

@Composable
private fun SamplerEntry(onBack: () -> Unit) {
    val viewModel: SamplerViewModel = viewModel { SamplerViewModel() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SamplerScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
    )
}

@Composable
private fun QuizEntry(
    route: AppRoute.Quiz,
    onBack: () -> Unit,
) {
    QuizRoute(
        initialTopic = route.topic,
        onBack = onBack,
    )
}

