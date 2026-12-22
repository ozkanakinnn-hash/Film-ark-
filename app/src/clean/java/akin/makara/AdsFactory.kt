package akin.makara

import akin.makara.ads.AdProvider
import akin.makara.ads.NoAds
import android.content.Context

@Suppress("UNUSED_PARAMETER")
fun createAds(context: Context): AdProvider = NoAds
