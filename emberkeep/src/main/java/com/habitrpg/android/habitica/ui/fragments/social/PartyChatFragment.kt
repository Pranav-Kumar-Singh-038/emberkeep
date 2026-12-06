package com.habitrpg.android.emberkeep.ui.fragments.social

import androidx.fragment.app.viewModels
import com.habitrpg.android.emberkeep.ui.viewmodels.PartyViewModel

class PartyChatFragment : ChatFragment() {
    override val viewModel: PartyViewModel by viewModels(
        ownerProducer = { requireParentFragment() },
    )
}
