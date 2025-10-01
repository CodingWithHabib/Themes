package com.example.themes.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.themes.R
import com.example.themes.WallpaperDetailActivity
import com.example.themes.model.Photo

class WallpaperAdapter(
    private val context: Context
) : RecyclerView.Adapter<WallpaperAdapter.WallpaperViewHolder>() {

    private val photos = mutableListOf<Photo>()

    inner class WallpaperViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val wallpaperImage: ImageView = itemView.findViewById(R.id.wallpaperImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WallpaperViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_wallpaper, parent, false)
        return WallpaperViewHolder(view)
    }

    override fun onBindViewHolder(holder: WallpaperViewHolder, position: Int) {
        val photo = photos[position]

        // Load image
        Glide.with(context)
            .load(photo.src.portrait)
            .into(holder.wallpaperImage)

        // 🔹 Open detail screen when tapped
        holder.itemView.setOnClickListener {
            val intent = Intent(context, WallpaperDetailActivity::class.java)
            intent.putExtra("image_url", photo.src.portrait)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = photos.size

    // Replace wallpapers
    fun setWallpapers(newPhotos: List<Photo>) {
        photos.clear()
        photos.addAll(newPhotos)
        notifyDataSetChanged()
    }

    // Clear wallpapers
    fun clearWallpapers() {
        photos.clear()
        notifyDataSetChanged()
    }

    // Add wallpapers (pagination / search)
    fun addWallpapers(newPhotos: List<Photo>) {
        val startPos = photos.size
        photos.addAll(newPhotos)
        notifyItemRangeInserted(startPos, newPhotos.size)
    }
}
