package com.habitrpg.wearos.emberkeep.ui.adapters

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.databinding.RowHubBinding
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.wearos.emberkeep.models.user.MenuItem
import com.habitrpg.wearos.emberkeep.ui.viewHolders.HubViewHolder

class HubAdapter : BaseAdapter<MenuItem>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): RecyclerView.ViewHolder {
        val inflater = parent.context.layoutInflater
        return if (viewType == 1) {
            HubViewHolder(RowHubBinding.inflate(inflater, parent, false).root)
        } else {
            super.onCreateViewHolder(parent, viewType)
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
    ) {
        if (holder is HubViewHolder) {
            holder.bind(getItemAt(position))
        } else {
            super.onBindViewHolder(holder, position)
        }
    }

    override fun getItemViewType(position: Int) = if (position == 0) TYPE_HEADER else 1
}
