package io.davidosemwota.supes.features.search

import android.view.KeyEvent
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.icerock.moko.resources.compose.stringResource
import io.davidosemwota.supes.MokoRes
import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.ui.designsystem.components.GeneralPreview
import io.davidosemwota.supes.ui.designsystem.components.PreviewComposable
import io.davidosemwota.supes.ui.designsystem.components.SupesLoading
import io.davidosemwota.supes.ui.designsystem.components.icons.Search
import io.davidosemwota.supes.util.I18nUtil
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun SearchRoute(
    onNavigateToSuperHeroRoute: (id: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel<SearchViewModel>()
) {
    val state: SearchState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SearchEffect.NavigateToHero -> onNavigateToSuperHeroRoute(effect.id)

                is SearchEffect.ShowError -> {
                    val message = I18nUtil.getErrorMessage(effect.error).toString(context)
                    launch { snackbarHostState.showSnackbar(message) }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = { },
    ) { innerPadding ->
        SearchScreen(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(innerPadding),
        )
    }

}

@Composable
internal fun SearchScreen(
    state: SearchState,
    onIntent: (SearchIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .windowInsetsPadding(WindowInsets.ime),
    ) {
        Text(
            text = stringResource(MokoRes.strings.welcome_msg),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(
            value = state.query,
            onValueChange = { onIntent(SearchIntent.QueryChanged(it)) },
            label = { Text(stringResource(MokoRes.strings.search_hint)) },
            trailingIcon = {
                IconButton(
                    onClick = { onIntent(SearchIntent.SearchSubmitted) }
                ) {
                    Icon(
                        imageVector = Search,
                        contentDescription = stringResource(MokoRes.strings.search_button_desc),
                    )
                }

            },
            maxLines = 1,
            enabled = !state.isLoading,
            isError = state.queryError,
            keyboardActions = KeyboardActions(
                onSearch = { onIntent(SearchIntent.SearchSubmitted) },
                onDone = { onIntent(SearchIntent.SearchSubmitted) }
            ),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
            modifier = Modifier
                .fillMaxWidth()
                .onKeyEvent { event ->
                    if (event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ENTER) {
                        onIntent(SearchIntent.SearchSubmitted)
                        true
                    } else false
                },
        )
        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            modifier = Modifier.fillMaxWidth(),
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            visible = state.isLoading
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                SupesLoading(modifier = Modifier.fillMaxWidth())
            }
        }

        AnimatedVisibility(
            modifier = Modifier.fillMaxWidth(),
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            visible = !state.isLoading && state.heroes.isNotEmpty(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.secondary,
                            thickness = 1.dp,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = stringResource(MokoRes.strings.heroes_title),
                            style = MaterialTheme.typography.titleSmall,
                        )

                        Spacer(Modifier.width(8.dp))

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.secondary,
                            thickness = 1.dp,
                            modifier = Modifier.weight(1f)
                        )

                    }

                }

                item { Spacer(modifier = Modifier.height(4.dp)) }
                items(
                    count = state.heroes.size,
                    key = { index -> state.heroes[index].id }
                ) { index ->
                    val superHero = state.heroes[index]

                    HeroItem(
                        hero = superHero,
                        onClick = { onIntent(SearchIntent.HeroSelected(superHero.id)) },
                        modifier = Modifier
                            .padding(vertical = 8.dp),
                    )
                }
            }


        }


    }

}

@Composable
internal fun HeroItem(
    hero: SuperHero,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.elevatedCardColors(),
        modifier = modifier
            .fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .clickable(onClick = onClick),
        ) {
            Text(
                text = hero.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = hero.connections?.groupAffiliation ?: "Unknown",
                maxLines = 2,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }

}

@GeneralPreview
@Composable
private fun PreviewSearchScreen(
    modifier: Modifier = Modifier,
) {
    PreviewComposable {
        SearchScreen(
            state = SearchState(),
            onIntent = {},
            modifier = modifier
        )
    }
}
