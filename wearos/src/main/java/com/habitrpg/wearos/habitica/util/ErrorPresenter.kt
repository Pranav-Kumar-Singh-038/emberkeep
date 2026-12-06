package com.habitrpg.wearos.emberkeep.util

import androidx.lifecycle.MutableLiveData
import com.habitrpg.wearos.emberkeep.models.DisplayedError

interface ErrorPresenter {
    val errorValues: MutableLiveData<DisplayedError>
}
