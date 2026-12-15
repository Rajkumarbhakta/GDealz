package com.rkbapps.gdealz.ui.tab.deals.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rkbapps.gdealz.R
import com.rkbapps.gdealz.models.IsThereAnyDealFilters
import com.rkbapps.gdealz.ui.theme.GDealzTheme
import com.rkbapps.gdealz.util.IsThereAnyDealSortingOptions
import com.rkbapps.gdealz.util.StoreUtil


val filterOptionsMap = mapOf(
    "Store" to R.string.filter_store,
    "Price" to R.string.filter_price,
    "Sorting" to R.string.filter_sorting,
    "Discount" to R.string.filter_discount,
)


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun FilterBottomSheet(
    modifier: Modifier = Modifier,
    appliedFilters: IsThereAnyDealFilters = IsThereAnyDealFilters(),
    favStoreIds: List<Int>?=null,
    onApplyFilters: (IsThereAnyDealFilters) -> Unit
) {

    val defaultFilter = remember { IsThereAnyDealFilters() }
    var updatedFilters by remember { mutableStateOf(appliedFilters) }
    var selectFilterOption by remember { mutableStateOf("Store") }
    val favStores by remember (favStoreIds){ mutableStateOf(StoreUtil.filterFavStores(favStoreIds?:emptyList())) }
    val remainingStores =  StoreUtil.getStores().filter { !favStores.contains(it) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(37.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(R.string.filters),
                style = MaterialTheme.typography.titleLarge,
            )
            AnimatedVisibility(defaultFilter != updatedFilters) {
                Button(
                    onClick = {
                        onApplyFilters(updatedFilters)
                    }
                ) {
                    Text(stringResource(R.string.apply_filters))
                }
            }
        }
        HorizontalDivider()
        Row(modifier = Modifier.fillMaxWidth()) {

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .weight(1f),
            ) {
                filterOptionsMap.forEach { (key, resId) ->
                    val label = stringResource(resId)
                    if (selectFilterOption == key) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                selectFilterOption = key
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(label)
                        }
                    } else {
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                selectFilterOption = key
                            }) {
                            Text(label)
                        }
                    }
                }
            }
            VerticalDivider()
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .weight(1.5f),
            ) {
                when (selectFilterOption) {
                    "Store" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = stringResource(R.string.select_stores))
                            LazyColumn(
                                contentPadding = ScaffoldDefaults.contentWindowInsets.asPaddingValues(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (favStores.isNotEmpty()){
                                    items(favStores, key = {it.id}) { store ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = updatedFilters.stores.contains(store.id),
                                                onCheckedChange = {
                                                    updatedFilters = if (it) {
                                                        updatedFilters.copy(stores = updatedFilters.stores + store.id)
                                                    } else {
                                                        updatedFilters.copy(stores = updatedFilters.stores - store.id)
                                                    }
                                                }
                                            )
                                            Text(store.name)
                                        }
                                    }
                                    item {
                                        HorizontalDivider()
                                    }
                                }
                                items(remainingStores, key = {it.id}) { store ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = updatedFilters.stores.contains(store.id),
                                            onCheckedChange = {
                                                updatedFilters = if (it) {
                                                    updatedFilters.copy(stores = updatedFilters.stores + store.id)
                                                } else {
                                                    updatedFilters.copy(stores = updatedFilters.stores - store.id)
                                                }
                                            }
                                        )
                                        Text(store.name)
                                    }
                                }
                            }

                        }
                    }

                    "Price" -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                Text(text = stringResource(R.string.choose_price_range))
                            }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = updatedFilters.lowerPrice == null && updatedFilters.upperPrice == null,
                                        onClick = {
                                            updatedFilters = updatedFilters.copy(upperPrice = null, lowerPrice = null)
                                        }
                                    )
                                    Text(stringResource(R.string.any))
                                }
                            }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = updatedFilters.lowerPrice != null,
                                        onClick = {
                                            if (updatedFilters.lowerPrice == null) {
                                                updatedFilters = updatedFilters.copy(lowerPrice = 0)
                                            }
                                        }
                                    )
                                    Text(stringResource(R.string.range))
                                }
                            }
                            item {
                                if (updatedFilters.lowerPrice != null) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        TextField(
                                            value = updatedFilters.upperPrice?.toString() ?: "",
                                            onValueChange = {
                                                val price = it.toIntOrNull()
                                                price?.let {
                                                    updatedFilters =
                                                        updatedFilters.copy(upperPrice = price)
                                                }
                                            },
                                            placeholder = {
                                                Text(stringResource(R.string.enter_max_price))
                                            },
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Number
                                            ),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = TextFieldDefaults.colors(
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent,
                                            ),
                                            shape = RoundedCornerShape(100.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "Sorting" -> {
                        LazyColumn {
                            items(IsThereAnyDealSortingOptions.entries) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = it == updatedFilters.sort,
                                        onClick = {
                                            updatedFilters = updatedFilters.copy(sort = it)
                                        }
                                    )
                                    Text(stringResource(it.labelRes))
                                }
                            }
                        }
                    }

                    "Discount" -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        ) {
                            Text(text = stringResource(R.string.choose_price_range))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = updatedFilters.discount == null,
                                    onClick = {
                                        updatedFilters = updatedFilters.copy(discount = null)
                                    }
                                )
                                Text(stringResource(R.string.any))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = updatedFilters.discount != null,
                                    onClick = {
                                        if (updatedFilters.discount == null) {
                                            updatedFilters = updatedFilters.copy(discount = 20)
                                        }
                                    }
                                )
                                Text(stringResource(R.string.range))
                            }

                            AnimatedVisibility(updatedFilters.discount != null) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(stringResource(R.string.discount_selected, updatedFilters.discount ?: "20"))
                                    Slider(
                                        modifier = Modifier.fillMaxWidth(),
                                        value = (updatedFilters.discount?.toFloat() ?: 20f) / 100f,
                                        valueRange = 0f..0.99f,
                                        onValueChange = {
                                            updatedFilters = updatedFilters.copy(discount = (it * 100).toInt())
                                        }
                                    )
                                }
                            }


                        }

                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun FilterBottomSheetPreview(modifier: Modifier = Modifier) {
    GDealzTheme {
        FilterBottomSheet(modifier, IsThereAnyDealFilters()) {}
    }
}