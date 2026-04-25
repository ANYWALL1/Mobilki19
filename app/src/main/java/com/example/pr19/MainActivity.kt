package com.example.pr19

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var previewImage: ImageView

    private val REQUEST_CODE_CAMERA = 100
    private val REQUEST_CODE_TAKE_PHOTO = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewImage = findViewById(R.id.previewImage)

        findViewById<Button>(R.id.btnTakePhoto).setOnClickListener {
            checkCameraPermissionAndOpenCamera()
        }

        findViewById<Button>(R.id.btnOpenGallery).setOnClickListener {
            openSystemGallery()
        }

        findViewById<Button>(R.id.btnOpenCameraApp).setOnClickListener {
            openSystemCameraApp()
        }

        findViewById<Button>(R.id.btnOpenBrowser).setOnClickListener {
            openBrowser()
        }

        findViewById<Button>(R.id.btnOpenInfo).setOnClickListener {
            openInfoScreenWithIntentFilter()
        }
    }

    private fun checkCameraPermissionAndOpenCamera() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val hasCameraPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasCameraPermission) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    REQUEST_CODE_CAMERA
                )
                return
            }
        }
        openCameraForResult()
    }

    private fun openCameraForResult() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            startActivityForResult(intent, REQUEST_CODE_TAKE_PHOTO)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Не найдено приложение камеры", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSystemGallery() {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            type = "image/*"
            data = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Не найдено приложение галереи", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSystemCameraApp() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Не найдено приложение камеры", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openBrowser() {
        val uri = Uri.parse("https://developer.alexanderklimov.ru/android/")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Не найдено приложение браузера", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openInfoScreenWithIntentFilter() {
        val intent = Intent("com.example.pr19.INFO")
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Экран информации не найден", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_CAMERA &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openCameraForResult()
        } else if (requestCode == REQUEST_CODE_CAMERA) {
            Toast.makeText(this, "Разрешение на камеру не выдано", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_TAKE_PHOTO && resultCode == Activity.RESULT_OK) {
            val extras = data?.extras
            val bitmap = extras?.get("data")
            if (bitmap is Bitmap) {
                previewImage.setImageBitmap(bitmap)
            }
        }
    }
}
