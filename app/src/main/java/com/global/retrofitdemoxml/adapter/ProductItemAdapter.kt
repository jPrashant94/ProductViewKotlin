package com.global.retrofitdemoxml.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.global.retrofitdemoxml.R
import com.global.retrofitdemoxml.model.Product

class ProductItemAdapter(private val onProductClick: (Product) -> Unit) :
    ListAdapter<Product, ProductItemAdapter.ViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Use ViewBinding here if possible, but keeping it standard for now
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.product_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = getItem(position) // ListAdapter provides this helper

        // Use holder.itemView.context instead of passing context in constructor
        Glide.with(holder.itemView.context)
            .load(product.thumbnail)
            .placeholder(R.drawable.ic_launcher_foreground) // Good practice!
            .into(holder.imgView)
        holder.txtTitle.text = product.title
        holder.txtDesc.text = product.description
        holder.txtPrice.text = product.price.toString()
        holder.txtRating.text = product.rating.toString()

        holder.itemView.setOnClickListener {
            onProductClick(product)
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgView: ImageView = view.findViewById(R.id.imgView)
        val txtTitle: AppCompatTextView = view.findViewById(R.id.txtTitle)
        val txtDesc: AppCompatTextView = view.findViewById(R.id.txtDesc)
        val txtPrice: AppCompatTextView = view.findViewById(R.id.txtPrice)
        val txtRating: AppCompatTextView = view.findViewById(R.id.txtRating)
    }

    // This class tells the Adapter how to compare items for changes
    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id // Use a unique ID
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem // Checks if data inside is the same
        }
    }
}