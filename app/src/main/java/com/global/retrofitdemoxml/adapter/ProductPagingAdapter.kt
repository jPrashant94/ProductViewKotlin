package com.global.retrofitdemoxml.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.global.retrofitdemoxml.R
import com.global.retrofitdemoxml.model.Product

class ProductPagingAdapter(private val onProductClick: (Product) -> Unit) :
    PagingDataAdapter<Product, ProductPagingAdapter.ViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.product_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        if (item != null) {
            Glide.with(holder.itemView.context)
                .load(item.thumbnail)
                .placeholder(R.drawable.ic_launcher_foreground) // Good practice!
                .into(holder.imgView)
            holder.txtTitle.text = item.title
            holder.txtDesc.text = item.description
            holder.txtPrice.text = item.price.toString()
            holder.txtRating.text = item.rating.toString()

            holder.itemView.setOnClickListener {
                onProductClick(item)
            }
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgView: ImageView = view.findViewById(R.id.imgView)
        val txtTitle: AppCompatTextView = view.findViewById(R.id.txtTitle)
        val txtDesc: AppCompatTextView = view.findViewById(R.id.txtDesc)
        val txtPrice: AppCompatTextView = view.findViewById(R.id.txtPrice)
        val txtRating: AppCompatTextView = view.findViewById(R.id.txtRating)
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Product, newItem: Product) = oldItem == newItem
    }
}