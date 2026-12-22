package com.vance.xin.my.chevrolet.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import androidx.recyclerview.widget.RecyclerView
import com.vance.xin.my.chevrolet.R
import com.vance.xin.my.chevrolet.databinding.ItemAppBinding
import com.vance.xin.my.chevrolet.databinding.ItemAppPageBinding
import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import com.vance.xin.my.chevrolet.ext.onThrottledClick
import com.vance.xin.my.chevrolet.utils.AppIconCache

/**
 * CarPlay 风格横向分页应用网格适配器
 *
 * 每页为固定 2 行 × columns 列的 GridLayout（行列等权填充），
 * 在 10.25 寸宽矮双联屏的不同分辨率/DPI 下都能自适应比例，且无嵌套 RecyclerView 滑动冲突与内存开销。
 */
class AppPageAdapter(
    private val onAppClick: (AppInfoEntity) -> Unit,
    private val onAppLongClick: (AppInfoEntity) -> Unit
) : RecyclerView.Adapter<AppPageAdapter.PageViewHolder>() {

    private var pages: List<List<AppInfoEntity>> = emptyList()
    private var columns: Int = 4
    private var rows: Int = 2

    fun submitPages(newPages: List<List<AppInfoEntity>>, columnCount: Int, rowCount: Int = 2) {
        pages = newPages
        columns = columnCount.coerceIn(4, 5)
        rows = rowCount.coerceIn(2, 3)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val binding = ItemAppPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PageViewHolder(binding)
    }

    override fun getItemCount(): Int = pages.size

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.bind(pages[position], columns, rows)
    }

    inner class PageViewHolder(
        private val binding: ItemAppPageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pageApps: List<AppInfoEntity>, columnCount: Int, rowCount: Int) {
            val grid = binding.pageGridLayout
            val totalSlots = columnCount * rowCount
            grid.removeAllViews()
            grid.columnCount = columnCount
            grid.rowCount = rowCount

            val inflater = LayoutInflater.from(grid.context)
            val pm = grid.context.packageManager

            for (index in 0 until totalSlots) {
                val row = index / columnCount
                val col = index % columnCount
                val params = GridLayout.LayoutParams(
                    GridLayout.spec(row, 1f),
                    GridLayout.spec(col, 1f)
                ).apply {
                    width = 0
                    height = 0
                }

                val app = pageApps.getOrNull(index)
                if (app == null) {
                    val placeholder = View(grid.context)
                    grid.addView(placeholder, params)
                    continue
                }

                val itemBinding = ItemAppBinding.inflate(inflater, grid, false)
                itemBinding.tvName.text = app.name
                itemBinding.pinDot.visibility = View.GONE

                val bitmap = AppIconCache.get(app.componentKey)
                    ?: AppIconCache.loadOrGet(pm, app.packageName, app.activityName, app.componentKey)
                if (bitmap != null) {
                    itemBinding.ivIcon.setImageBitmap(bitmap)
                } else {
                    itemBinding.ivIcon.setImageResource(R.mipmap.ic_launcher)
                }

                itemBinding.root.onThrottledClick(400L) {
                    onAppClick(app)
                }
                itemBinding.root.setOnLongClickListener {
                    onAppLongClick(app)
                    true
                }
                grid.addView(itemBinding.root, params)
            }
        }
    }
}
