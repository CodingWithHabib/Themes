package com.example.themes

import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import java.io.File
import java.io.FileOutputStream

class WallpaperDetailActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var btnSet: Button
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallpaper_detail)

        imageView = findViewById(R.id.detailImageView)
        btnSet = findViewById(R.id.btnSet)
        btnSave = findViewById(R.id.btnSave)

        val imageUrl = intent.getStringExtra("image_url")

        Glide.with(this)
            .load(imageUrl)
            .into(imageView)

        // Set wallpaper
        btnSet.setOnClickListener {
            val drawable = imageView.drawable
            if (drawable is BitmapDrawable) {
                val bitmap: Bitmap = drawable.bitmap
                val wm = WallpaperManager.getInstance(this)
                wm.setBitmap(bitmap)
                Toast.makeText(this, "Wallpaper Set!", Toast.LENGTH_SHORT).show()
            }
        }

        // Save wallpaper
        btnSave.setOnClickListener {
            val drawable = imageView.drawable
            if (drawable is BitmapDrawable) {
                val bitmap: Bitmap = drawable.bitmap
                saveImage(bitmap)
            }
        }
    }

    private fun saveImage(bitmap: Bitmap) {
        val folder = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            "MyWallpapers"
        )
        if (!folder.exists()) folder.mkdirs()

        val file = File(folder, "wallpaper_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        out.flush()
        out.close()

        Toast.makeText(this, "Saved to Gallery: ${file.absolutePath}", Toast.LENGTH_LONG).show()
    }
}
