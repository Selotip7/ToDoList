package com.example.prak8_310

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.prak8_310.databinding.ItemBookBinding

class BookAdapter(
    private var list: MutableList<Book>,
    private val onDelete: (Book) -> Unit,
    private val onClick: (Book) -> Unit,
    private val onCheckToggle: (Book, Boolean) -> Unit
) : RecyclerView.Adapter<BookAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val b = holder.binding

        b.tvTitle.text = item.title
        b.tvDesc.text = item.desc
        b.tvDate.text = item.releaseDate

        if (item.isChecked) {
            b.imgCheck.setImageResource(R.drawable.baseline_checkbox)
        } else {
            b.imgCheck.setImageResource(R.drawable.baseline_checkbox_outline)
        }

        applyStrikeThrough(b, item.isChecked)

        b.imgCheck.setOnClickListener {
            val newState = !item.isChecked
            item.isChecked = newState
            onCheckToggle(item, newState)

            applyStrikeThrough(b, newState)

            list.sortWith(compareBy { it.isChecked })
            notifyDataSetChanged()
        }

        b.btnDelete.setOnClickListener { onDelete(item) }
        b.root.setOnClickListener { onClick(item) }
    }

    private fun applyStrikeThrough(b: ItemBookBinding, isChecked: Boolean) {
        if (isChecked) {
            b.tvTitle.paintFlags = b.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            b.tvDesc.paintFlags = b.tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            b.tvDate.paintFlags = b.tvDate.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            b.tvTitle.setTextColor(Color.parseColor("#9E9E9E"))
            b.tvDesc.setTextColor(Color.parseColor("#9E9E9E"))
            b.tvDate.setTextColor(Color.parseColor("#9E9E9E"))

            b.root.alpha = 0.5f
        } else {
            b.tvTitle.paintFlags = b.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            b.tvDesc.paintFlags = b.tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            b.tvDate.paintFlags = b.tvDate.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

            b.tvTitle.setTextColor(Color.BLACK)
            b.tvDesc.setTextColor(Color.DKGRAY)
            b.tvDate.setTextColor(Color.DKGRAY)

            b.root.alpha = 1f
        }
    }

}