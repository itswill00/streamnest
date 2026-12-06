package com.lagradost.cloudstream3.ui.settings

import androidx.compose.runtime.Composable
import com.lagradost.cloudstream3.utils.BaseComposeFragment
import com.lagradost.cloudstream4.compose.Screen

class StatsFragment : BaseComposeFragment(), Screen {
    @Composable
    override fun Content() {
        StatsScreen()
    }
}
