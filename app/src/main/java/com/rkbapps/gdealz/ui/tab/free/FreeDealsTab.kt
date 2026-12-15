package com.rkbapps.gdealz.ui.tab.free


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.SubcomposeAsyncImage
import com.rkbapps.gdealz.R
import com.rkbapps.gdealz.models.FreeDealsFilter
import com.rkbapps.gdealz.models.Giveaway
import com.rkbapps.gdealz.navigation.Routes
import com.rkbapps.gdealz.ui.composables.CommonButton
import com.rkbapps.gdealz.ui.composables.CommonFilledIconButton
import com.rkbapps.gdealz.ui.composables.CommonTabs
import com.rkbapps.gdealz.ui.composables.CommonTopBar
import com.rkbapps.gdealz.ui.composables.ErrorScreen
import com.rkbapps.gdealz.ui.tab.deals.composables.filterOptionsMap
import com.rkbapps.gdealz.ui.tab.free.composables.FilterBottomSheet
import com.rkbapps.gdealz.util.getStatusFromEndDate
import com.rkbapps.gdealz.util.shimmerBrush
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeDealsTab(
    navController: NavHostController,
    viewModel: FreeDealsViewModel = hiltViewModel()
) {

    val options = listOf(
        stringResource(R.string.un_claimed),
        stringResource(R.string.claimed)
    )

    val stores by viewModel.stores.collectAsStateWithLifecycle()
    val types by viewModel.types.collectAsStateWithLifecycle()
    val giveaways = viewModel.giveaways.collectAsStateWithLifecycle()
    val unClaimedGiveaway = viewModel.unClaimedGiveaway.collectAsStateWithLifecycle()
    val claimedGiveaway = viewModel.claimedGiveaway.collectAsStateWithLifecycle()
    val giveawayState = viewModel.giveawayState.collectAsStateWithLifecycle()

    val appliedFilter by viewModel.filter.collectAsStateWithLifecycle()

    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val showBottomSheet = remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(
        initialPage = 0
    ) { options.count() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CommonTopBar(title = stringResource(R.string.free_title), actions = {
            AnimatedVisibility(
                visible = pagerState.currentPage == 0
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (appliedFilter!= FreeDealsFilter()){
                        CommonButton(
                            onClick = {
                                viewModel.clearFilter()
                            }
                        ) {
                            Text(text = stringResource(R.string.clear_filter))
                        }
                    }
                    CommonFilledIconButton(
                        icon = ImageVector.vectorResource(R.drawable.filter)
                    ) {
                        showBottomSheet.value = true
                    }
                }
            }
        }) },
    ) { paddingValue ->


        // open filter bottom-sheet
        if (showBottomSheet.value) {
            ModalBottomSheet(
                modifier = Modifier.fillMaxWidth().padding(top = paddingValue.calculateTopPadding()),
                onDismissRequest = { showBottomSheet.value = false },
                sheetState = sheetState,
                contentWindowInsets = { WindowInsets(top = 0.dp) }
            ) {
                FilterBottomSheet(
                    stores = stores.toList(),
                    types = types,
                    appliedFilters = appliedFilter,
                    onClearFilters = {
                        viewModel.clearFilter()
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                showBottomSheet.value = false
                            }
                        }
                    }
                ) {
                    viewModel.updateFilter(it)
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showBottomSheet.value = false
                        }
                    }
                }
            }
        }




        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValue.calculateTopPadding(),
                    start = paddingValue.calculateStartPadding(LocalLayoutDirection.current),
                    end = paddingValue.calculateEndPadding(LocalLayoutDirection.current)
                )
        ) {

            if (!giveawayState.value.isLoading && giveawayState.value.error==null){
                Row (
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ){
                    options.forEachIndexed { index, name ->
                        CommonTabs(title = name, isSelected = pagerState.currentPage == index) {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                                if (pagerState.currentPage == 1 && showBottomSheet.value){
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            showBottomSheet.value = false
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                when {
                    giveawayState.value.isLoading -> {
                        LazyColumn {
                            items(count = 5, key = { key ->
                                key.hashCode()
                            }) {
                                FreeGameItemsShimmer()
                            }
                        }
                    }

                    giveawayState.value.error != null -> {
                        ErrorScreen(giveawayState.value.error ?: stringResource(R.string.unknown))
                    }

                    giveaways.value.isNotEmpty() -> {

                        HorizontalPager(
                            state = pagerState
                        ) {currentPage->
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                when(currentPage){
                                    0->{
                                        if (unClaimedGiveaway.value.isEmpty()) {
                                            item { ErrorScreen(stringResource(R.string.no_active_giveaways)) }
                                        }
                                        items(
                                            unClaimedGiveaway.value,
                                            key = { it.id }
                                        ) {
                                            FreeGameItems(it) {
                                                //val giveaway = viewModel.getGiveawayJson(it)
                                                navController.navigate(Routes.FreeGameDetails(it.id))
                                            }
                                        }
                                    }
                                    1->{
                                        if (claimedGiveaway.value.isEmpty()) {
                                            item { ErrorScreen(stringResource(R.string.nothing_claimed_yet)) }
                                        }
                                        items(
                                            claimedGiveaway.value,
                                            key = { it.id }
                                        ) {
                                            FreeGameItems(it) {
//                                                val giveaway = viewModel.getGiveawayJson(it)
                                                navController.navigate(Routes.FreeGameDetails(it.id))
                                            }
                                        }
                                    }
                                }


                                item {
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        }


                    }

                    else -> {
                        ErrorScreen(stringResource(R.string.no_active_giveaways))
                    }
                }
            }
        }
    }
}








@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeGameItems(item: Giveaway, onClick: () -> Unit) {

    val status = remember(item.endDate) { getStatusFromEndDate(item.endDate) }

    Card(
        onClick = {
            onClick.invoke()
        },
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        Box {
            Column(Modifier.fillMaxWidth()) {
                SubcomposeAsyncImage(
                    model = item.image,
                    contentDescription = "giveaway poster",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    error = {
                        Image(
                            painter = painterResource(R.drawable.console),
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    loading = {
                        Image(
                            painter = painterResource(R.drawable.console),
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                )
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp), verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )


                }
            }

            Box(
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(vertical = 5.dp, horizontal = 10.dp),
                        text = item.type,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    status?.let {
                        Text(
                            modifier = Modifier
                                .background(
                                    color = if (it) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(vertical = 5.dp, horizontal = 10.dp),
                            text = if (it) stringResource(R.string.active) else stringResource(R.string.expired),
                            color = if (it) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

        }

    }


}

@Composable
fun FreeGameItemsShimmer() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .background(brush = shimmerBrush())
                    .fillMaxWidth()
                    .height(150.dp)
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp), verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(brush = shimmerBrush(), shape = RoundedCornerShape(8.dp))
                        .fillMaxWidth()
                        .height(50.dp)
                )
            }
        }
    }
}

object FreeGameItemsPosition {
    const val PC = 0
    const val XBOX = 1
    const val PS4 = 2
    const val ANDROID = 3
    const val IOS = 4
}