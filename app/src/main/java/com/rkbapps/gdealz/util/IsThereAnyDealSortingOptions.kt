package com.rkbapps.gdealz.util

import androidx.annotation.StringRes
import com.rkbapps.gdealz.R

/*

  SortDealsBy.time: '-time',
  SortDealsBy.cut: '-cut',
  SortDealsBy.price: 'price',
  SortDealsBy.releasedate: '-release-date',
  SortDealsBy.rank: 'rank',
  SortDealsBy.steamplayers: '-steam-players',
  SortDealsBy.steamreviews: '-steam-reviews',
  SortDealsBy.metacritic: '-metacritic',
  SortDealsBy.metacriticuser: '-metacritic-user',
 */
enum class IsThereAnyDealSortingOptions(
    val value:String,
    val key:String,
    /** Translated name to show in the UI; [value] is the English name. */
    @StringRes val labelRes: Int,
) {
    TRENDING(value = "Trending", key="-trending", labelRes = R.string.sort_trending),
    NEWEST(value="Newest", key = "-time", labelRes = R.string.sort_newest),
    HIGHEST_PRICE_CUT(value = "Highest Price Cut", key = "-cut", labelRes = R.string.sort_highest_price_cut),
    LOWEST_PRICE(value = "Lowest Price",key="price", labelRes = R.string.sort_lowest_price),
    RELEASE_DATE(value = "Release Date", key = "-release-date", labelRes = R.string.sort_release_date),
    MOST_POPULAR(value = "Most Popular", key = "rank", labelRes = R.string.sort_most_popular),
    METACRITIC_SCORE("Metacritic Score","-metacritic", R.string.sort_metacritic_score),
    METACRITIC_USER_SCORE("Metacritic User Score","-metacritic-user", R.string.sort_metacritic_user_score)


}